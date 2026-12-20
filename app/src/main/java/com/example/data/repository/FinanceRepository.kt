package com.example.data.repository

import android.util.Log
import androidx.annotation.Keep
import com.example.data.local.CategoryEntity
import com.example.data.local.LoanEntryEntity
import com.example.data.local.LoanPersonEntity
import com.example.data.local.LoanPersonSummary
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionWithCategory
import com.example.data.model.LoanEntryType
import com.example.data.model.TransactionType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.FirestoreProvider
import com.example.util.DateUtils
import com.example.util.awaitResult
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.abs

enum class SyncResult {
    INITIAL_SYNC,
    UP_TO_DATE,
    SYNCED_UPDATES,
    THROTTLED,
    OFFLINE
}

private data class LoanRecord(
    val person: LoanPersonEntity,
    val entries: List<LoanEntryEntity>
)

/**
 * Cache-First + 1-Read Delta Sync Repository.
 *
 * - Zero permanent collection snapshot listeners (eliminates full-collection re-reads on cold start).
 * - All UI reads load directly from Firestore's local PersistentCacheSettings (Source.CACHE = 0 server reads).
 * - Deletes are soft-deleted (`isDeleted = true`, `updatedAt = now`) so other devices receive tombstones via delta query.
 * - Full hard-delete is preserved exclusively in [deleteAllUserDataForUid] for permanent account deletion.
 * - Startup & manual sync check a single tiny doc (`users/{uid}/meta/sync` = 1 read) before querying only changed items.
 */
class FinanceRepository(
    private val uid: String,
    private val preferencesRepository: UserPreferencesRepository,
    private val firestore: FirebaseFirestore = FirestoreProvider.getInstance()
) {
    init {
        require(uid.isNotBlank()) { "Authenticated UID is required for FinanceRepository." }
    }

    private val userDoc = firestore.collection("users").document(uid)
    private val categoriesCol = userDoc.collection("categories")
    private val transactionsCol = userDoc.collection("transactions")
    private val loansCol = userDoc.collection("loans")
    private val syncMetaDoc = userDoc.collection("meta").document("sync")

    private val syncMutex = Mutex()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    private val _loanRecords = MutableStateFlow<List<LoanRecord>>(emptyList())

    private val _isCloudSynced = MutableStateFlow(false)
    val isCloudSynced: StateFlow<Boolean> = _isCloudSynced.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    val allCategories: StateFlow<List<CategoryEntity>> = _categories.asStateFlow()
    val allTransactions: StateFlow<List<TransactionEntity>> = _transactions.asStateFlow()

    val allLoanPersons: Flow<List<LoanPersonEntity>> = _loanRecords.map { records ->
        records.map { it.person }
    }

    val allLoanEntries: Flow<List<LoanEntryEntity>> = _loanRecords.map { records ->
        records.flatMap { it.entries }
            .sortedWith(
                compareByDescending<LoanEntryEntity> { it.dateIso }
                    .thenByDescending { it.createdAt }
            )
    }

    private val idCounter = AtomicLong(System.currentTimeMillis() * 100L)

    private fun nextId(): Long {
        val candidate = System.currentTimeMillis() * 100L
        return idCounter.updateAndGet { prev -> if (candidate > prev) candidate else prev + 1L }
    }

    /**
     * Loads all UI StateFlows instantaneously from local Firestore persistent cache (0 server reads).
     */
    suspend fun loadFromCache() {
        val cachedCats = runCatching {
            categoriesCol.get(Source.CACHE).awaitResult().documents
                .mapNotNull(::parseCategory)
                .sortedWith(compareBy<CategoryEntity> { it.sortOrder }.thenBy { it.id })
        }.getOrDefault(emptyList())

        val cachedTxs = runCatching {
            transactionsCol.get(Source.CACHE).awaitResult().documents
                .mapNotNull(::parseTransaction)
                .sortedWith(
                    compareByDescending<TransactionEntity> { it.dateIso }
                        .thenByDescending { it.createdAt }
                )
        }.getOrDefault(emptyList())

        val cachedLoans = runCatching {
            loansCol.get(Source.CACHE).awaitResult().documents
                .mapNotNull(::parseLoanRecord)
                .sortedWith(
                    compareByDescending<LoanRecord> { it.person.updatedAt }
                        .thenBy { it.person.name.lowercase() }
                )
        }.getOrDefault(emptyList())

        _categories.value = cachedCats
        _transactions.value = cachedTxs
        _loanRecords.value = cachedLoans
    }

    /**
     * 1-Read Smart Delta Sync:
     * - Throttled to once every 5 minutes unless [force] is true ("Sync Now").
     * - Fresh install (`lastSyncedAt == 0L`): one-time `Source.SERVER` full pull, seeds default categories if empty.
     * - Subsequent launches: fetches ONLY `users/{uid}/meta/sync` via `Source.SERVER` (1 read).
     * - If server `lastModified <= lastSyncedAt` (or matches local `deviceId` & timestamp): stops immediately (0 collection reads).
     * - Otherwise pulls ONLY docs with `updatedAt > lastSyncedAt - 60_000L` into local cache and refreshes StateFlows.
     */
    suspend fun syncWithServer(force: Boolean = false): SyncResult = syncMutex.withLock {
        val now = System.currentTimeMillis()
        val lastSyncedAt = preferencesRepository.getLastSyncedAt(uid)
        val lastCheckAt = preferencesRepository.getLastSyncCheckAt(uid)

        if (!force && lastSyncedAt > 0L && (now - lastCheckAt) < SYNC_THROTTLE_MS) {
            // Ensure cache is loaded in memory even when throttled
            if (_categories.value.isEmpty()) {
                loadFromCache()
            }
            return@withLock SyncResult.THROTTLED
        }

        _isSyncing.value = true
        try {
            val deviceId = preferencesRepository.getOrCreateDeviceId()

            if (lastSyncedAt == 0L) {
                // Fresh install / new device: one-time server bootstrap
                val metaSnap = runCatching { syncMetaDoc.get(Source.SERVER).awaitResult() }.getOrNull()
                val catsSnap = categoriesCol.get(Source.SERVER).awaitResult()
                transactionsCol.get(Source.SERVER).awaitResult()
                loansCol.get(Source.SERVER).awaitResult()

                val activeServerCats = catsSnap.documents.mapNotNull(::parseCategory)
                val serverMetaTs = (metaSnap?.data?.get("lastModified") as? Number)?.toLong() ?: 0L
                val syncTimestamp = maxOf(System.currentTimeMillis(), serverMetaTs)

                if (catsSnap.isEmpty || activeServerCats.isEmpty()) {
                    FirestoreProvider.seedDefaultCategoriesForUser(
                        uid = uid,
                        db = firestore,
                        timestamp = syncTimestamp,
                        deviceId = deviceId
                    )
                    _categories.value = FirestoreProvider.defaultCategoriesWithIds
                }

                preferencesRepository.setLastSyncedAt(uid, syncTimestamp)
                preferencesRepository.setLastSyncCheckAt(uid, System.currentTimeMillis())
                loadFromCache()
                if (_categories.value.isEmpty()) {
                    _categories.value = FirestoreProvider.defaultCategoriesWithIds
                }
                _isCloudSynced.value = true
                return@withLock SyncResult.INITIAL_SYNC
            }

            // 1-Read Smart Sync Check: fetch ONLY users/{uid}/meta/sync from SERVER
            val metaSnap = syncMetaDoc.get(Source.SERVER).awaitResult()
            preferencesRepository.setLastSyncCheckAt(uid, System.currentTimeMillis())

            val serverLastModified = (metaSnap.data?.get("lastModified") as? Number)?.toLong() ?: 0L
            val serverDeviceId = metaSnap.data?.get("lastDeviceId") as? String

            val nothingNew = !metaSnap.exists() ||
                serverLastModified <= lastSyncedAt ||
                (serverDeviceId == deviceId && serverLastModified <= lastSyncedAt)

            if (nothingNew) {
                if (_categories.value.isEmpty()) {
                    loadFromCache()
                    if (_categories.value.isEmpty()) {
                        seedDefaultsLocally(deviceId)
                    }
                }
                _isCloudSynced.value = true
                return@withLock SyncResult.UP_TO_DATE
            }

            // Newer changes exist on server: pull ONLY delta documents with 60s clock-skew buffer
            val deltaCursor = (lastSyncedAt - CLOCK_SKEW_BUFFER_MS).coerceAtLeast(0L)
            val catDelta = categoriesCol.whereGreaterThan("updatedAt", deltaCursor)
                .get(Source.SERVER).awaitResult()
            val txDelta = transactionsCol.whereGreaterThan("updatedAt", deltaCursor)
                .get(Source.SERVER).awaitResult()
            val loanDelta = loansCol.whereGreaterThan("updatedAt", deltaCursor)
                .get(Source.SERVER).awaitResult()

            val newSyncedAt = maxOf(serverLastModified, System.currentTimeMillis())
            preferencesRepository.setLastSyncedAt(uid, newSyncedAt)
            loadFromCache()
            _isCloudSynced.value = true

            val changedCount = catDelta.size() + txDelta.size() + loanDelta.size()
            return@withLock if (changedCount > 0) SyncResult.SYNCED_UPDATES else SyncResult.UP_TO_DATE
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Offline or sync skipped: ${e.message}")
            _isCloudSynced.value = false
            // If offline on very first launch with empty cache, seed default categories locally
            if (_categories.value.isEmpty()) {
                loadFromCache()
                if (_categories.value.isEmpty()) {
                    val deviceId = preferencesRepository.getOrCreateDeviceId()
                    seedDefaultsLocally(deviceId)
                }
            }
            return@withLock SyncResult.OFFLINE
        } finally {
            _isSyncing.value = false
        }
    }

    private suspend fun seedDefaultsLocally(deviceId: String) {
        val now = System.currentTimeMillis()
        FirestoreProvider.seedDefaultCategoriesForUser(
            uid = uid,
            db = firestore,
            timestamp = now,
            deviceId = deviceId
        )
        _categories.value = FirestoreProvider.defaultCategoriesWithIds
        preferencesRepository.setLastSyncedAt(uid, now)
    }

    private suspend fun touchSyncMetadata(timestamp: Long) {
        val deviceId = preferencesRepository.getOrCreateDeviceId()
        _isCloudSynced.value = false
        preferencesRepository.setLastSyncedAt(uid, timestamp)
        syncMetaDoc.set(
            mapOf(
                "lastModified" to timestamp,
                "lastDeviceId" to deviceId
            )
        ).addOnSuccessListener {
            _isCloudSynced.value = true
        }.addOnFailureListener { err ->
            Log.w(TAG, "Sync meta queued offline: ${err.message}")
            _isCloudSynced.value = false
        }
    }

    val allTransactionsWithCategories: Flow<List<TransactionWithCategory>> = combine(
        allTransactions,
        allCategories
    ) { transactions, categories ->
        val categoryMap = categories.associateBy { it.id }
        transactions.map { tx ->
            TransactionWithCategory(
                transaction = tx,
                category = categoryMap[tx.categoryId]
            )
        }
    }

    fun observeTransactionsWithCategoriesInRange(
        startIso: String,
        endIso: String
    ): Flow<List<TransactionWithCategory>> {
        return allTransactionsWithCategories.map { list ->
            list.filter { it.transaction.dateIso >= startIso && it.transaction.dateIso <= endIso }
        }
    }

    fun observeLoanPersonSummaries(): Flow<List<LoanPersonSummary>> {
        return _loanRecords.map { records ->
            val today = DateUtils.todayIso()
            records.map { record ->
                val net = record.entries.sumOf { it.loanEntryType.signedAmount(it.amount) }
                val lastDate = record.entries.maxOfOrNull { it.dateIso } ?: DateUtils.todayIso()
                val nextDue = record.entries
                    .mapNotNull { it.dueDateIso?.takeIf(String::isNotBlank) }
                    .filter { it >= today }
                    .minOrNull()
                LoanPersonSummary(
                    person = record.person,
                    netBalance = net,
                    lastEntryDateIso = lastDate,
                    entryCount = record.entries.size,
                    nextDueDateIso = nextDue
                )
            }
        }
    }

    fun observeLoanPerson(personId: Long): Flow<LoanPersonEntity?> =
        _loanRecords.map { records -> records.firstOrNull { it.person.id == personId }?.person }

    fun observeLoanEntriesForPerson(personId: Long): Flow<List<LoanEntryEntity>> =
        _loanRecords.map { records ->
            records.firstOrNull { it.person.id == personId }
                ?.entries
                ?.sortedWith(
                    compareByDescending<LoanEntryEntity> { it.dateIso }
                        .thenByDescending { it.createdAt }
                )
                .orEmpty()
        }

    // Categories CRUD (offline-instant cache update + delta sync metadata)
    suspend fun saveCategory(category: CategoryEntity): Long {
        val now = System.currentTimeMillis()
        val assignedId = if (category.id == 0L) nextId() else category.id
        val entity = category.copy(id = assignedId)

        // Instant in-memory StateFlow update
        _categories.value = (_categories.value.filterNot { it.id == assignedId } + entity)
            .sortedWith(compareBy<CategoryEntity> { it.sortOrder }.thenBy { it.id })

        categoriesCol.document(assignedId.toString())
            .set(categoryToMap(entity, updatedAt = now, isDeleted = false))
            .addOnFailureListener { Log.e(TAG, "Failed to save category", it) }

        touchSyncMetadata(now)
        return assignedId
    }

    suspend fun deleteCategory(category: CategoryEntity) {
        val now = System.currentTimeMillis()
        _categories.value = _categories.value.filterNot { it.id == category.id }

        // Soft delete so other devices pull the tombstone in delta sync
        categoriesCol.document(category.id.toString())
            .set(
                mapOf("isDeleted" to true, "updatedAt" to now),
                SetOptions.merge()
            )
            .addOnFailureListener { Log.e(TAG, "Failed to soft-delete category", it) }

        touchSyncMetadata(now)
    }

    // Transactions CRUD
    suspend fun saveTransaction(transaction: TransactionEntity): Long {
        val now = System.currentTimeMillis()
        val assignedId = if (transaction.id == 0L) nextId() else transaction.id
        val entity = transaction.copy(id = assignedId)

        _transactions.value = (_transactions.value.filterNot { it.id == assignedId } + entity)
            .sortedWith(
                compareByDescending<TransactionEntity> { it.dateIso }
                    .thenByDescending { it.createdAt }
            )

        transactionsCol.document(assignedId.toString())
            .set(transactionToMap(entity, updatedAt = now, isDeleted = false))
            .addOnFailureListener { Log.e(TAG, "Failed to save transaction", it) }

        touchSyncMetadata(now)
        return assignedId
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        val now = System.currentTimeMillis()
        _transactions.value = _transactions.value.filterNot { it.id == transaction.id }

        transactionsCol.document(transaction.id.toString())
            .set(
                mapOf("isDeleted" to true, "updatedAt" to now),
                SetOptions.merge()
            )
            .addOnFailureListener { Log.e(TAG, "Failed to soft-delete transaction", it) }

        touchSyncMetadata(now)
    }

    // Loans CRUD (stored per person under users/{uid}/loans/{personId})
    suspend fun addLoanEntry(
        personName: String,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        dueDateIso: String?,
        note: String
    ): Long {
        val trimmedName = personName.trim()
        val now = System.currentTimeMillis()
        val existingRecord = _loanRecords.value
            .firstOrNull { it.person.name.trim().equals(trimmedName, ignoreCase = true) }

        val personId = existingRecord?.person?.id ?: nextId()
        val newEntry = LoanEntryEntity(
            id = nextId(),
            personId = personId,
            entryType = entryType.value,
            amount = amount,
            dateIso = dateIso,
            dueDateIso = dueDateIso?.takeIf { it.isNotBlank() },
            note = note.trim(),
            createdAt = now
        )

        val updatedRecord = if (existingRecord != null) {
            LoanRecord(
                person = existingRecord.person.copy(updatedAt = now),
                entries = existingRecord.entries + newEntry
            )
        } else {
            LoanRecord(
                person = LoanPersonEntity(
                    id = personId,
                    name = trimmedName,
                    createdAt = now,
                    updatedAt = now
                ),
                entries = listOf(newEntry)
            )
        }

        _loanRecords.value = (_loanRecords.value.filterNot { it.person.id == personId } + updatedRecord)
            .sortedWith(
                compareByDescending<LoanRecord> { it.person.updatedAt }
                    .thenBy { it.person.name.lowercase() }
            )

        loansCol.document(personId.toString())
            .set(loanRecordToMap(updatedRecord, updatedAt = now, isDeleted = false))
            .addOnFailureListener { Log.e(TAG, "Failed to save loan entry", it) }

        touchSyncMetadata(now)
        return personId
    }

    suspend fun recordRepayment(
        personId: Long,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        note: String
    ) {
        val existingRecord = _loanRecords.value.firstOrNull { it.person.id == personId } ?: return
        val now = System.currentTimeMillis()
        val repaymentEntry = LoanEntryEntity(
            id = nextId(),
            personId = personId,
            entryType = entryType.value,
            amount = amount,
            dateIso = dateIso,
            dueDateIso = null,
            note = note.trim(),
            createdAt = now
        )
        val updated = LoanRecord(
            person = existingRecord.person.copy(updatedAt = now),
            entries = existingRecord.entries + repaymentEntry
        )

        _loanRecords.value = (_loanRecords.value.filterNot { it.person.id == personId } + updated)
            .sortedWith(
                compareByDescending<LoanRecord> { it.person.updatedAt }
                    .thenBy { it.person.name.lowercase() }
            )

        loansCol.document(personId.toString())
            .set(loanRecordToMap(updated, updatedAt = now, isDeleted = false))
            .addOnFailureListener { Log.e(TAG, "Failed to record repayment", it) }

        touchSyncMetadata(now)
    }

    suspend fun markPersonSettled(personId: Long, currentNetBalance: Double) {
        if (abs(currentNetBalance) < 0.005) return
        val settlementType = if (currentNetBalance > 0) {
            LoanEntryType.RECEIVED_REPAYMENT
        } else {
            LoanEntryType.PAID_REPAYMENT
        }
        recordRepayment(
            personId = personId,
            entryType = settlementType,
            amount = abs(currentNetBalance),
            dateIso = DateUtils.todayIso(),
            note = "Settled in full"
        )
    }

    suspend fun deleteLoanEntry(entry: LoanEntryEntity) {
        val existingRecord = _loanRecords.value.firstOrNull { it.person.id == entry.personId } ?: return
        val now = System.currentTimeMillis()
        val updated = LoanRecord(
            person = existingRecord.person.copy(updatedAt = now),
            entries = existingRecord.entries.filterNot { it.id == entry.id }
        )

        _loanRecords.value = (_loanRecords.value.filterNot { it.person.id == entry.personId } + updated)
            .sortedWith(
                compareByDescending<LoanRecord> { it.person.updatedAt }
                    .thenBy { it.person.name.lowercase() }
            )

        loansCol.document(entry.personId.toString())
            .set(loanRecordToMap(updated, updatedAt = now, isDeleted = false))
            .addOnFailureListener { Log.e(TAG, "Failed to delete loan entry", it) }

        touchSyncMetadata(now)
    }

    suspend fun deleteLoanPerson(person: LoanPersonEntity) {
        val now = System.currentTimeMillis()
        _loanRecords.value = _loanRecords.value.filterNot { it.person.id == person.id }

        loansCol.document(person.id.toString())
            .set(
                mapOf("isDeleted" to true, "updatedAt" to now),
                SetOptions.merge()
            )
            .addOnFailureListener { Log.e(TAG, "Failed to soft-delete loan person", it) }

        touchSyncMetadata(now)
    }

    // Snapshot & Restore for JSON/CSV Export & Import (excludes soft-deleted items automatically!)
    fun getSnapshot(): DatabaseSnapshot {
        val categories = _categories.value
        val transactions = _transactions.value
        val loans = _loanRecords.value
        return DatabaseSnapshot(
            categories = categories,
            transactions = transactions,
            loanPersons = loans.map { it.person },
            loanEntries = loans.flatMap { it.entries }
        )
    }

    suspend fun restoreSnapshot(snapshot: DatabaseSnapshot, isReplace: Boolean) {
        val now = System.currentTimeMillis()
        val catsToWrite = snapshot.categories.ifEmpty { FirestoreProvider.defaultCategoriesWithIds }
            .map { cat -> cat.copy(id = if (cat.id == 0L) nextId() else cat.id) }
        val txsToWrite = snapshot.transactions
            .map { tx -> tx.copy(id = if (tx.id == 0L) nextId() else tx.id) }

        val entriesByPerson = snapshot.loanEntries.groupBy { it.personId }
        val loansToWrite = snapshot.loanPersons.map { person ->
            val id = if (person.id == 0L) nextId() else person.id
            val entries = entriesByPerson[person.id].orEmpty().map { entry ->
                val entryId = if (entry.id == 0L) nextId() else entry.id
                entry.copy(id = entryId, personId = id)
            }
            LoanRecord(person = person.copy(id = id, updatedAt = now), entries = entries)
        }

        val newCatIds = catsToWrite.map { it.id }.toSet()
        val newTxIds = txsToWrite.map { it.id }.toSet()
        val newLoanIds = loansToWrite.map { it.person.id }.toSet()

        // Soft-delete existing active docs that are not in the restored snapshot
        val softDeleteRefs = buildList<DocumentReference> {
            if (isReplace) {
                _categories.value.filter { it.id !in newCatIds }.forEach {
                    add(categoriesCol.document(it.id.toString()))
                }
                _transactions.value.filter { it.id !in newTxIds }.forEach {
                    add(transactionsCol.document(it.id.toString()))
                }
                _loanRecords.value.filter { it.person.id !in newLoanIds }.forEach {
                    add(loansCol.document(it.person.id.toString()))
                }
            }
        }

        val writePairs = buildList<Pair<DocumentReference, Map<String, Any>>> {
            catsToWrite.forEach { cat ->
                add(categoriesCol.document(cat.id.toString()) to categoryToMap(cat, updatedAt = now, isDeleted = false))
            }
            txsToWrite.forEach { tx ->
                add(transactionsCol.document(tx.id.toString()) to transactionToMap(tx, updatedAt = now, isDeleted = false))
            }
            loansToWrite.forEach { record ->
                add(loansCol.document(record.person.id.toString()) to loanRecordToMap(record, updatedAt = now, isDeleted = false))
            }
        }

        // Update in-memory StateFlows instantaneously
        if (isReplace) {
            _categories.value = catsToWrite.sortedWith(compareBy<CategoryEntity> { it.sortOrder }.thenBy { it.id })
            _transactions.value = txsToWrite.sortedWith(
                compareByDescending<TransactionEntity> { it.dateIso }.thenByDescending { it.createdAt }
            )
            _loanRecords.value = loansToWrite.sortedWith(
                compareByDescending<LoanRecord> { it.person.updatedAt }.thenBy { it.person.name.lowercase() }
            )
        } else {
            val allCats = (_categories.value + catsToWrite).distinctBy { it.id }
            val allTxs = (_transactions.value + txsToWrite).distinctBy { it.id }
            val allLoans = (_loanRecords.value + loansToWrite).associateBy { it.person.id }.values.toList()
            
            _categories.value = allCats.sortedWith(compareBy<CategoryEntity> { it.sortOrder }.thenBy { it.id })
            _transactions.value = allTxs.sortedWith(
                compareByDescending<TransactionEntity> { it.dateIso }.thenByDescending { it.createdAt }
            )
            _loanRecords.value = allLoans.sortedWith(
                compareByDescending<LoanRecord> { it.person.updatedAt }.thenBy { it.person.name.lowercase() }
            )
        }

        // Commit in safe chunks of 400
        softDeleteRefs.chunked(400).forEach { chunk ->
            val batch = firestore.batch()
            val tombstone = mapOf("isDeleted" to true, "updatedAt" to now)
            chunk.forEach { ref -> batch.set(ref, tombstone, SetOptions.merge()) }
            batch.commit().addOnFailureListener { Log.e(TAG, "Restore soft-delete batch failed", it) }
        }
        writePairs.chunked(400).forEach { chunk ->
            val batch = firestore.batch()
            chunk.forEach { (ref, map) -> batch.set(ref, map) }
            batch.commit().addOnFailureListener { Log.e(TAG, "Restore write batch failed", it) }
        }

        touchSyncMetadata(now)
    }

    // Serialization / Deserialization helpers with soft-delete filtering & safe number coercion
    private fun categoryToMap(
        cat: CategoryEntity,
        updatedAt: Long,
        isDeleted: Boolean
    ): Map<String, Any> = mapOf(
        "id" to cat.id,
        "name" to cat.name,
        "type" to cat.type,
        "iconKey" to cat.iconKey,
        "colorHex" to cat.colorHex,
        "sortOrder" to cat.sortOrder,
        "isDefault" to cat.isDefault,
        "updatedAt" to updatedAt,
        "isDeleted" to isDeleted
    )

    private fun parseCategory(doc: DocumentSnapshot): CategoryEntity? {
        val data = doc.data ?: return null
        if ((data["isDeleted"] as? Boolean) == true) return null
        val id = (data["id"] as? Number)?.toLong() ?: doc.id.toLongOrNull() ?: return null
        val name = (data["name"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        return CategoryEntity(
            id = id,
            name = name,
            type = TransactionType.fromValue((data["type"] as? String) ?: "EXPENSE").value,
            iconKey = (data["iconKey"] as? String)?.ifBlank { "category" } ?: "category",
            colorHex = (data["colorHex"] as? Number)?.toLong() ?: 0xFF14B8A6,
            sortOrder = (data["sortOrder"] as? Number)?.toInt() ?: 0,
            isDefault = (data["isDefault"] as? Boolean) ?: false
        )
    }

    private fun transactionToMap(
        tx: TransactionEntity,
        updatedAt: Long,
        isDeleted: Boolean
    ): Map<String, Any> = mapOf(
        "id" to tx.id,
        "type" to tx.type,
        "amount" to tx.amount,
        "categoryId" to tx.categoryId,
        "note" to tx.note,
        "dateIso" to tx.dateIso,
        "createdAt" to tx.createdAt,
        "updatedAt" to updatedAt,
        "isDeleted" to isDeleted
    )

    private fun parseTransaction(doc: DocumentSnapshot): TransactionEntity? {
        val data = doc.data ?: return null
        if ((data["isDeleted"] as? Boolean) == true) return null
        val id = (data["id"] as? Number)?.toLong() ?: doc.id.toLongOrNull() ?: return null
        val amount = (data["amount"] as? Number)?.toDouble() ?: return null
        val dateIso = (data["dateIso"] as? String)?.takeIf { DateUtils.isValidIsoDate(it) } ?: return null
        return TransactionEntity(
            id = id,
            type = TransactionType.fromValue((data["type"] as? String) ?: "EXPENSE").value,
            amount = amount,
            categoryId = (data["categoryId"] as? Number)?.toLong() ?: 0L,
            note = (data["note"] as? String) ?: "",
            dateIso = dateIso,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L
        )
    }

    private fun loanRecordToMap(
        record: LoanRecord,
        updatedAt: Long,
        isDeleted: Boolean
    ): Map<String, Any> {
        val entryMaps = record.entries.map { entry ->
            buildMap<String, Any> {
                put("id", entry.id)
                put("personId", record.person.id)
                put("entryType", entry.entryType)
                put("amount", entry.amount)
                put("dateIso", entry.dateIso)
                entry.dueDateIso?.takeIf { it.isNotBlank() }?.let { put("dueDateIso", it) }
                put("note", entry.note)
                put("createdAt", entry.createdAt)
            }
        }
        return mapOf(
            "id" to record.person.id,
            "name" to record.person.name,
            "createdAt" to record.person.createdAt,
            "updatedAt" to updatedAt,
            "isDeleted" to isDeleted,
            "entries" to entryMaps
        )
    }

    private fun parseLoanRecord(doc: DocumentSnapshot): LoanRecord? {
        val data = doc.data ?: return null
        if ((data["isDeleted"] as? Boolean) == true) return null
        val personId = (data["id"] as? Number)?.toLong() ?: doc.id.toLongOrNull() ?: return null
        val name = (data["name"] as? String)?.takeIf { it.isNotBlank() } ?: return null
        val person = LoanPersonEntity(
            id = personId,
            name = name,
            createdAt = (data["createdAt"] as? Number)?.toLong() ?: 0L,
            updatedAt = (data["updatedAt"] as? Number)?.toLong() ?: 0L
        )
        val rawEntries = data["entries"] as? List<*> ?: emptyList<Any>()
        val entries = rawEntries.mapNotNull { item ->
            val map = item as? Map<*, *> ?: return@mapNotNull null
            val entryId = (map["id"] as? Number)?.toLong() ?: return@mapNotNull null
            val amount = (map["amount"] as? Number)?.toDouble() ?: return@mapNotNull null
            val dateIso = (map["dateIso"] as? String)?.takeIf { DateUtils.isValidIsoDate(it) }
                ?: DateUtils.todayIso()
            LoanEntryEntity(
                id = entryId,
                personId = personId,
                entryType = LoanEntryType.fromValue((map["entryType"] as? String) ?: "LENT").value,
                amount = amount,
                dateIso = dateIso,
                dueDateIso = (map["dueDateIso"] as? String)?.takeIf { it.isNotBlank() },
                note = (map["note"] as? String) ?: "",
                createdAt = (map["createdAt"] as? Number)?.toLong() ?: 0L
            )
        }
        return LoanRecord(person = person, entries = entries)
    }

    companion object {
        private const val TAG = "FinanceRepository"
        private const val SYNC_THROTTLE_MS = 5 * 60 * 1000L
        private const val CLOCK_SKEW_BUFFER_MS = 60 * 1000L

        /**
         * Permanent hard-delete used EXCLUSIVELY by the "Delete Account & All Data" flow.
         * Removes all documents under transactions, categories, loans, and meta (including soft-deleted tombstones).
         */
        suspend fun deleteAllUserDataForUid(
            uid: String,
            firestore: FirebaseFirestore = FirestoreProvider.getInstance()
        ) {
            if (uid.isBlank()) return
            val userDoc = firestore.collection("users").document(uid)
            val collections = listOf("transactions", "categories", "loans", "meta")
            val refsToDelete = mutableListOf<DocumentReference>()

            for (colName in collections) {
                val snap = userDoc.collection(colName).get(Source.SERVER).awaitResult()
                snap.documents.forEach { doc -> refsToDelete.add(doc.reference) }
            }

            refsToDelete.chunked(400).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { ref -> batch.delete(ref) }
                batch.commit().awaitResult()
            }
        }
    }
}

@Keep
data class DatabaseSnapshot(
    val categories: List<CategoryEntity>,
    val transactions: List<TransactionEntity>,
    val loanPersons: List<LoanPersonEntity>,
    val loanEntries: List<LoanEntryEntity>
)

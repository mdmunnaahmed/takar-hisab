package com.example.data.backup

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.Keep
import com.example.data.local.CategoryEntity
import com.example.data.local.LoanEntryEntity
import com.example.data.local.LoanPersonEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.LoanEntryType
import com.example.data.model.TransactionType
import com.example.data.repository.DatabaseSnapshot
import com.example.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import kotlin.math.abs

@Keep
data class BackupPreview(
    val exportedAt: String,
    val currency: String?,
    val categoryCount: Int,
    val transactionCount: Int,
    val loanPersonCount: Int,
    val loanEntryCount: Int,
    val snapshot: DatabaseSnapshot
)

object BackupManager {

    fun buildPrettyJson(snapshot: DatabaseSnapshot, currencySymbol: String): String {
        val categoryMap = snapshot.categories.associateBy { it.id }

        val totalIncome = snapshot.transactions
            .filter { it.transactionType == TransactionType.INCOME }
            .sumOf { it.amount }
        val totalExpense = snapshot.transactions
            .filter { it.transactionType == TransactionType.EXPENSE }
            .sumOf { it.amount }

        val entriesByPerson = snapshot.loanEntries.groupBy { it.personId }
        var totalReceivable = 0.0
        var totalPayable = 0.0

        val loansArray = JSONArray()
        snapshot.loanPersons.forEach { person ->
            val entries = entriesByPerson[person.id].orEmpty()
            val net = entries.sumOf { it.loanEntryType.signedAmount(it.amount) }
            if (net >= 0.005) totalReceivable += net
            if (net <= -0.005) totalPayable += abs(net)

            val status = when {
                net >= 0.005 -> "OWES_YOU"
                net <= -0.005 -> "YOU_OWE"
                else -> "SETTLED"
            }

            val entriesJson = JSONArray()
            entries.forEach { entry ->
                entriesJson.put(
                    JSONObject().apply {
                        put("id", entry.id)
                        put("entryType", entry.entryType)
                        put("amount", entry.amount)
                        put("date", entry.dateIso)
                        put("dueDate", entry.dueDateIso ?: JSONObject.NULL)
                        put("note", entry.note)
                        put("createdAt", entry.createdAt)
                    }
                )
            }

            loansArray.put(
                JSONObject().apply {
                    put("personId", person.id)
                    put("personName", person.name)
                    put("netBalance", net)
                    put("status", status)
                    put("createdAt", person.createdAt)
                    put("updatedAt", person.updatedAt)
                    put("entries", entriesJson)
                }
            )
        }

        val metadataObj = JSONObject().apply {
            put("appName", "Takar Hisab")
            put("appVersion", "1.0.0")
            put("developedBy", "Munna Ahmed")
            put("schemaVersion", 1)
            put("exportedAt", DateUtils.currentIsoTimestamp())
            put("currency", currencySymbol)
            put(
                "summary",
                JSONObject().apply {
                    put("totalIncome", totalIncome)
                    put("totalExpense", totalExpense)
                    put("remainingBalance", totalIncome - totalExpense)
                    put("categoryCount", snapshot.categories.size)
                    put("transactionCount", snapshot.transactions.size)
                    put("loanPersonCount", snapshot.loanPersons.size)
                    put("totalReceivable", totalReceivable)
                    put("totalPayable", totalPayable)
                }
            )
        }

        val categoriesArray = JSONArray()
        snapshot.categories.forEach { cat ->
            categoriesArray.put(
                JSONObject().apply {
                    put("id", cat.id)
                    put("name", cat.name)
                    put("type", cat.type)
                    put("iconKey", cat.iconKey)
                    put("colorHex", String.format("#%08X", cat.colorHex))
                    put("sortOrder", cat.sortOrder)
                    put("isDefault", cat.isDefault)
                }
            )
        }

        val transactionsArray = JSONArray()
        snapshot.transactions.forEach { tx ->
            val catName = categoryMap[tx.categoryId]?.name ?: "Uncategorized"
            transactionsArray.put(
                JSONObject().apply {
                    put("id", tx.id)
                    put("type", tx.type)
                    put("amount", tx.amount)
                    put("categoryId", tx.categoryId)
                    put("categoryName", catName)
                    put("date", tx.dateIso)
                    put("note", tx.note)
                    put("createdAt", tx.createdAt)
                }
            )
        }

        val root = JSONObject().apply {
            put("metadata", metadataObj)
            put("categories", categoriesArray)
            put("transactions", transactionsArray)
            put("loans", loansArray)
        }

        return root.toString(2)
    }

    fun parseAndValidateBackupJson(rawJson: String): Result<BackupPreview> = runCatching {
        val root = JSONObject(rawJson)
        if (!root.has("metadata") || !root.has("categories") || !root.has("transactions")) {
            error("Invalid backup file: missing required sections (metadata, categories, transactions).")
        }

        val metadata = root.getJSONObject("metadata")
        val exportedAt = metadata.optString("exportedAt", "Unknown date")
        val currency = metadata.optString("currency", "").takeIf { it.isNotBlank() }

        val categoriesJson = root.getJSONArray("categories")
        val categories = mutableListOf<CategoryEntity>()
        for (i in 0 until categoriesJson.length()) {
            val obj = categoriesJson.getJSONObject(i)
            val id = obj.optLong("id", (i + 1).toLong())
            val name = obj.optString("name", "").trim()
            require(name.isNotEmpty()) { "Category at index $i has an empty name." }
            val type = TransactionType.fromValue(obj.optString("type", "EXPENSE")).value
            val iconKey = obj.optString("iconKey", "category").ifBlank { "category" }
            val colorHex = parseColorLong(obj.opt("colorHex"))
            categories.add(
                CategoryEntity(
                    id = id,
                    name = name,
                    type = type,
                    iconKey = iconKey,
                    colorHex = colorHex,
                    sortOrder = obj.optInt("sortOrder", i),
                    isDefault = obj.optBoolean("isDefault", false)
                )
            )
        }

        val transactionsJson = root.getJSONArray("transactions")
        val transactions = mutableListOf<TransactionEntity>()
        for (i in 0 until transactionsJson.length()) {
            val obj = transactionsJson.getJSONObject(i)
            val amount = obj.optDouble("amount", Double.NaN)
            require(!amount.isNaN() && amount >= 0.0) { "Transaction at index $i has invalid amount." }
            val dateIso = obj.optString("date", "")
            require(DateUtils.isValidIsoDate(dateIso)) { "Transaction at index $i has invalid ISO date: $dateIso" }
            val type = TransactionType.fromValue(obj.optString("type", "EXPENSE")).value
            transactions.add(
                TransactionEntity(
                    id = obj.optLong("id", 0L),
                    type = type,
                    amount = amount,
                    categoryId = obj.optLong("categoryId", 0L),
                    note = obj.optString("note", ""),
                    dateIso = dateIso,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }

        val loanPersons = mutableListOf<LoanPersonEntity>()
        val loanEntries = mutableListOf<LoanEntryEntity>()
        val loansJson = root.optJSONArray("loans") ?: JSONArray()
        for (i in 0 until loansJson.length()) {
            val personObj = loansJson.getJSONObject(i)
            val personId = personObj.optLong("personId", (i + 1).toLong())
            val personName = personObj.optString("personName", "").trim()
            require(personName.isNotEmpty()) { "Loan record at index $i has empty personName." }
            loanPersons.add(
                LoanPersonEntity(
                    id = personId,
                    name = personName,
                    createdAt = personObj.optLong("createdAt", System.currentTimeMillis()),
                    updatedAt = personObj.optLong("updatedAt", System.currentTimeMillis())
                )
            )
            val entriesJson = personObj.optJSONArray("entries") ?: JSONArray()
            for (j in 0 until entriesJson.length()) {
                val entryObj = entriesJson.getJSONObject(j)
                val amount = entryObj.optDouble("amount", Double.NaN)
                require(!amount.isNaN() && amount >= 0.0) { "Loan entry has invalid amount." }
                val dateIso = entryObj.optString("date", DateUtils.todayIso())
                require(DateUtils.isValidIsoDate(dateIso)) { "Loan entry has invalid date: $dateIso" }
                val dueDate = if (entryObj.isNull("dueDate")) null else entryObj.optString("dueDate", "").takeIf { it.isNotBlank() }
                loanEntries.add(
                    LoanEntryEntity(
                        id = entryObj.optLong("id", 0L),
                        personId = personId,
                        entryType = LoanEntryType.fromValue(entryObj.optString("entryType", "LENT")).value,
                        amount = amount,
                        dateIso = dateIso,
                        dueDateIso = dueDate,
                        note = entryObj.optString("note", ""),
                        createdAt = entryObj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }

        BackupPreview(
            exportedAt = exportedAt,
            currency = currency,
            categoryCount = categories.size,
            transactionCount = transactions.size,
            loanPersonCount = loanPersons.size,
            loanEntryCount = loanEntries.size,
            snapshot = DatabaseSnapshot(
                categories = categories,
                transactions = transactions,
                loanPersons = loanPersons,
                loanEntries = loanEntries
            )
        )
    }

    fun buildCsv(snapshot: DatabaseSnapshot): String {
        val categoryMap = snapshot.categories.associateBy { it.id }
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel renders BDT symbol and Unicode cleanly
        sb.append('\uFEFF')
        sb.append("date,type,category,amount,note\n")
        snapshot.transactions.forEach { tx ->
            val catName = categoryMap[tx.categoryId]?.name ?: "Uncategorized"
            sb.append(escapeCsv(tx.dateIso)).append(',')
            sb.append(escapeCsv(tx.type)).append(',')
            sb.append(escapeCsv(catName)).append(',')
            sb.append(tx.amount).append(',')
            sb.append(escapeCsv(tx.note)).append('\n')
        }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    private fun parseColorLong(raw: Any?): Long {
        return when (raw) {
            is Number -> raw.toLong()
            is String -> {
                val cleaned = raw.trim().removePrefix("#")
                val parsed = cleaned.toLongOrNull(16)
                when {
                    parsed == null -> 0xFF14B8A6
                    cleaned.length == 6 -> 0xFF000000L or parsed
                    else -> parsed
                }
            }
            else -> 0xFF14B8A6
        }
    }

    suspend fun writeTextToUri(context: Context, uri: Uri, content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                appCtx.contentResolver.openOutputStream(uri)?.use { stream ->
                    OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                        writer.write(content)
                        writer.flush()
                    }
                } ?: error("Unable to open destination file.")
            }
        }

    suspend fun readTextFromUri(context: Context, uri: Uri): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val appCtx = context.applicationContext
                appCtx.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                        reader.readText()
                    }
                } ?: error("Unable to read selected file.")
            }
        }

    suspend fun saveBackupToDownloadsFallback(
        context: Context,
        content: String,
        fileName: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val appCtx = context.applicationContext
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val resolver = appCtx.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Could not create MediaStore Downloads entry.")
                resolver.openOutputStream(uri)?.use { stream ->
                    OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                        writer.write(content)
                        writer.flush()
                    }
                } ?: error("Could not write to MediaStore stream.")
                "Downloads/$fileName"
            } else {
                val dir = appCtx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    ?: appCtx.filesDir
                dir.mkdirs()
                val file = File(dir, fileName)
                file.writeText(content, StandardCharsets.UTF_8)
                file.absolutePath
            }
        }
    }
}

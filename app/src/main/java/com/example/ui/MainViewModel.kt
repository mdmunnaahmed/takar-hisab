package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.CategoryBreakdownItem
import com.example.data.local.CategoryEntity
import com.example.data.local.LoanEntryEntity
import com.example.data.local.LoanPersonEntity
import com.example.data.local.LoanPersonSummary
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionWithCategory
import com.example.data.model.AccentColorOption
import com.example.data.model.AppLanguage
import com.example.data.model.LoanEntryType
import com.example.data.model.LoanFilter
import com.example.data.model.LogoColorPreset
import com.example.data.model.StatsTimeframe
import com.example.data.model.ThemeMode
import com.example.data.model.TransactionType
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.DatabaseSnapshot
import com.example.data.repository.FinanceRepository
import com.example.ui.i18n.AppStrings
import com.example.util.DateUtils
import com.example.util.YearMonthKey
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs

data class DateTransactionGroup(
    val dateIso: String,
    val label: String,
    val dayTotal: Double,
    val items: List<TransactionWithCategory>
)

data class HomeUiState(
    val selectedMonth: YearMonthKey = YearMonthKey.current(),
    val isCurrentMonth: Boolean = true,
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val remainingBalance: Double = 0.0,
    val spendingRatio: Float = 0f,
    val spendingPercent: Int = 0,
    val groups: List<DateTransactionGroup> = emptyList(),
    val isCloudSynced: Boolean = false,
    val isSearchActive: Boolean = false,
    val searchQuery: String = "",
    val searchResultCount: Int = 0,
    val searchGroups: List<DateTransactionGroup> = emptyList()
)

data class StatsPeriodState(
    val timeframe: StatsTimeframe = StatsTimeframe.MONTHLY,
    val weekOffset: Int = 0,
    val selectedMonth: YearMonthKey = YearMonthKey.current(),
    val selectedYear: Int = Calendar.getInstance().get(Calendar.YEAR),
    val customStartIso: String = YearMonthKey.current().startIso(),
    val customEndIso: String = DateUtils.todayIso()
) {
    fun resolveBounds(): Triple<String, String, String> {
        return when (timeframe) {
            StatsTimeframe.WEEKLY -> {
                val (start, end) = DateUtils.weekRange(weekOffset)
                Triple(start, end, DateUtils.formatWeekRangeLabel(start, end))
            }
            StatsTimeframe.MONTHLY -> {
                Triple(selectedMonth.startIso(), selectedMonth.endIso(), selectedMonth.shortLabel())
            }
            StatsTimeframe.ANNUAL -> {
                Triple("$selectedYear-01-01", "$selectedYear-12-31", selectedYear.toString())
            }
            StatsTimeframe.CUSTOM -> {
                val start = minOf(customStartIso, customEndIso)
                val end = maxOf(customStartIso, customEndIso)
                Triple(start, end, DateUtils.formatRangeLabel(start, end))
            }
        }
    }
}

data class StatsUiState(
    val period: StatsPeriodState = StatsPeriodState(),
    val periodLabel: String = YearMonthKey.current().shortLabel(),
    val startIso: String = YearMonthKey.current().startIso(),
    val endIso: String = YearMonthKey.current().endIso(),
    val selectedTab: TransactionType = TransactionType.EXPENSE,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netSavings: Double = 0.0,
    val savingsRatePercent: Int = 0,
    val activeTabTotal: Double = 0.0,
    val breakdowns: List<CategoryBreakdownItem> = emptyList(),
    val transactionsInPeriod: List<TransactionWithCategory> = emptyList()
)

data class LoansUiState(
    val selectedFilter: LoanFilter = LoanFilter.ACTIVE,
    val totalYouWillGet: Double = 0.0,
    val totalYouWillGive: Double = 0.0,
    val allPersons: List<LoanPersonEntity> = emptyList(),
    val filteredSummaries: List<LoanPersonSummary> = emptyList()
)

data class PersonLedgerDetailState(
    val person: LoanPersonEntity? = null,
    val entries: List<LoanEntryEntity> = emptyList(),
    val netBalance: Double = 0.0
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: FinanceRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _homeMonth = MutableStateFlow(YearMonthKey.current())
    private val _homeTab = MutableStateFlow(TransactionType.EXPENSE)
    private val _isSearchActive = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    private val _statsPeriod = MutableStateFlow(StatsPeriodState())
    private val _statsTab = MutableStateFlow(TransactionType.EXPENSE)

    private val _loanFilter = MutableStateFlow(LoanFilter.ACTIVE)

    val isCloudSynced: StateFlow<Boolean> = repository.isCloudSynced
    val isSyncing: StateFlow<Boolean> = repository.isSyncing

    init {
        viewModelScope.launch {
            // Instant-open: render local cache immediately (0 server reads)
            repository.loadFromCache()
            // Background 1-read delta sync (throttled to once per 5 minutes)
            repository.syncWithServer(force = false)
        }
    }

    fun triggerBackgroundSync() {
        viewModelScope.launch {
            repository.syncWithServer(force = false)
        }
    }

    suspend fun syncNowManual(): com.example.data.repository.SyncResult {
        return repository.syncWithServer(force = true)
    }

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val allCategories: StateFlow<List<CategoryEntity>> = repository.allCategories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val homeMonthAndSyncFlow = combine(
        _homeMonth,
        _homeTab,
        repository.allTransactionsWithCategories,
        repository.isCloudSynced
    ) { month, tab, allTransactions, synced ->
        Quad(month, tab, allTransactions, synced)
    }

    val homeUiState: StateFlow<HomeUiState> = combine(
        homeMonthAndSyncFlow,
        _isSearchActive,
        _searchQuery
    ) { (month, tab, allTransactions, synced), searchActive, rawQuery ->
        val startIso = month.startIso()
        val endIso = month.endIso()
        val monthTransactions = allTransactions.filter {
            it.transaction.dateIso >= startIso && it.transaction.dateIso <= endIso
        }

        val income = monthTransactions
            .filter { it.transaction.transactionType == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val expense = monthTransactions
            .filter { it.transaction.transactionType == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val remaining = income - expense
        val ratio = if (income > 0.0) (expense / income).toFloat() else if (expense > 0.0) 1f else 0f
        val percent = if (income > 0.0) ((expense / income) * 100.0).toInt() else 0

        val tabFiltered = monthTransactions.filter { it.transaction.transactionType == tab }
        val grouped = tabFiltered
            .groupBy { it.transaction.dateIso }
            .entries
            .sortedByDescending { it.key }
            .map { (dateIso, items) ->
                DateTransactionGroup(
                    dateIso = dateIso,
                    label = DateUtils.formatFriendlyDateHeader(dateIso),
                    dayTotal = items.sumOf { it.transaction.amount },
                    items = items
                )
            }

        val trimmedQuery = rawQuery.trim()
        val searchMatches = if (searchActive && trimmedQuery.isNotEmpty()) {
            allTransactions.filter { item ->
                val noteMatches = item.transaction.note.contains(trimmedQuery, ignoreCase = true)
                val catName = item.category?.name.orEmpty()
                val catEnMatches = catName.contains(trimmedQuery, ignoreCase = true)
                val catBnName = if (item.category?.isDefault == true) {
                    AppStrings.banglaNameForDefault(catName).orEmpty()
                } else ""
                val catBnMatches = catBnName.contains(trimmedQuery, ignoreCase = true)
                noteMatches || catEnMatches || catBnMatches
            }
        } else {
            emptyList()
        }

        val searchGrouped = searchMatches
            .groupBy { it.transaction.dateIso }
            .entries
            .sortedByDescending { it.key }
            .map { (dateIso, items) ->
                DateTransactionGroup(
                    dateIso = dateIso,
                    label = DateUtils.formatFriendlyDateHeader(dateIso),
                    dayTotal = items.sumOf { it.transaction.amount },
                    items = items
                )
            }

        HomeUiState(
            selectedMonth = month,
            isCurrentMonth = month == YearMonthKey.current(),
            selectedTab = tab,
            totalIncome = income,
            totalExpense = expense,
            remainingBalance = remaining,
            spendingRatio = ratio.coerceIn(0f, 1f),
            spendingPercent = percent,
            groups = grouped,
            isCloudSynced = synced,
            isSearchActive = searchActive,
            searchQuery = rawQuery,
            searchResultCount = searchMatches.size,
            searchGroups = searchGrouped
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    val statsUiState: StateFlow<StatsUiState> = combine(
        _statsPeriod,
        _statsTab,
        _statsPeriod.flatMapLatest { period ->
            val (start, end, _) = period.resolveBounds()
            repository.observeTransactionsWithCategoriesInRange(start, end)
        }
    ) { period, tab, txs ->
        val (start, end, label) = period.resolveBounds()
        val income = txs.filter { it.transaction.transactionType == TransactionType.INCOME }
            .sumOf { it.transaction.amount }
        val expense = txs.filter { it.transaction.transactionType == TransactionType.EXPENSE }
            .sumOf { it.transaction.amount }
        val netSavings = income - expense
        val savingsRate = if (income > 0.0) ((netSavings / income) * 100.0).toInt() else 0

        val tabTxs = txs.filter { it.transaction.transactionType == tab }
        val tabTotal = tabTxs.sumOf { it.transaction.amount }

        val breakdowns = tabTxs
            .groupBy { it.transaction.categoryId }
            .map { (catId, list) ->
                val cat = list.firstNotNullOfOrNull { it.category }
                val sum = list.sumOf { it.transaction.amount }
                val pct = if (tabTotal > 0.0) (sum / tabTotal).toFloat() else 0f
                CategoryBreakdownItem(
                    categoryId = catId,
                    categoryName = cat?.name ?: "Other",
                    iconKey = cat?.iconKey ?: "category",
                    colorHex = cat?.colorHex ?: 0xFF64748B,
                    amount = sum,
                    percentage = pct,
                    count = list.size
                )
            }
            .sortedByDescending { it.amount }

        StatsUiState(
            period = period,
            periodLabel = label,
            startIso = start,
            endIso = end,
            selectedTab = tab,
            totalIncome = income,
            totalExpense = expense,
            netSavings = netSavings,
            savingsRatePercent = savingsRate,
            activeTabTotal = tabTotal,
            breakdowns = breakdowns,
            transactionsInPeriod = tabTxs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )

    val loansUiState: StateFlow<LoansUiState> = combine(
        _loanFilter,
        repository.allLoanPersons,
        repository.observeLoanPersonSummaries()
    ) { filter, persons, summaries ->
        val totalGet = summaries.filter { it.isToGet }.sumOf { it.netBalance }
        val totalGive = summaries.filter { it.isToGive }.sumOf { abs(it.netBalance) }

        val filtered = when (filter) {
            LoanFilter.ACTIVE -> summaries.filter { !it.isSettled }
            LoanFilter.TO_GET -> summaries.filter { it.isToGet }
            LoanFilter.TO_GIVE -> summaries.filter { it.isToGive }
            LoanFilter.SETTLED -> summaries.filter { it.isSettled }
        }.sortedByDescending { it.person.updatedAt }

        LoansUiState(
            selectedFilter = filter,
            totalYouWillGet = totalGet,
            totalYouWillGive = totalGive,
            allPersons = persons,
            filteredSummaries = filtered
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LoansUiState()
    )

    fun observePersonLedgerDetail(personId: Long): Flow<PersonLedgerDetailState> {
        return combine(
            repository.observeLoanPerson(personId),
            repository.observeLoanEntriesForPerson(personId)
        ) { person, entries ->
            val net = entries.sumOf { it.loanEntryType.signedAmount(it.amount) }
            PersonLedgerDetailState(
                person = person,
                entries = entries,
                netBalance = net
            )
        }
    }

    // Home actions
    fun changeHomeMonth(delta: Int) {
        _homeMonth.value = _homeMonth.value.plusMonths(delta)
    }

    fun jumpHomeToCurrentMonth() {
        _homeMonth.value = YearMonthKey.current()
    }

    fun selectHomeTab(type: TransactionType) {
        _homeTab.value = type
    }

    fun toggleHomeSearch(active: Boolean) {
        _isSearchActive.value = active
        if (!active) {
            _searchQuery.value = ""
        }
    }

    fun updateHomeSearchQuery(query: String) {
        _searchQuery.value = query.take(60)
    }

    // Stats actions
    fun selectStatsTimeframe(timeframe: StatsTimeframe) {
        _statsPeriod.value = _statsPeriod.value.copy(timeframe = timeframe)
    }

    fun navigateStatsPeriod(delta: Int) {
        val current = _statsPeriod.value
        _statsPeriod.value = when (current.timeframe) {
            StatsTimeframe.WEEKLY -> current.copy(weekOffset = current.weekOffset + delta)
            StatsTimeframe.MONTHLY -> current.copy(selectedMonth = current.selectedMonth.plusMonths(delta))
            StatsTimeframe.ANNUAL -> current.copy(selectedYear = current.selectedYear + delta)
            StatsTimeframe.CUSTOM -> current
        }
    }

    fun setStatsCustomRange(startIso: String, endIso: String) {
        _statsPeriod.value = _statsPeriod.value.copy(
            timeframe = StatsTimeframe.CUSTOM,
            customStartIso = minOf(startIso, endIso),
            customEndIso = maxOf(startIso, endIso)
        )
    }

    fun selectStatsTab(type: TransactionType) {
        _statsTab.value = type
    }

    // Transaction CRUD
    fun saveTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.saveTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Category CRUD
    fun saveCategory(category: CategoryEntity, onSaved: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val id = repository.saveCategory(category)
            onSaved?.invoke(id)
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    // Loans actions
    fun selectLoanFilter(filter: LoanFilter) {
        _loanFilter.value = filter
    }

    fun addLoanEntry(
        personName: String,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        dueDateIso: String?,
        note: String
    ) {
        viewModelScope.launch {
            repository.addLoanEntry(personName, entryType, amount, dateIso, dueDateIso, note)
        }
    }

    fun recordRepayment(
        personId: Long,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordRepayment(personId, entryType, amount, dateIso, note)
        }
    }

    fun markPersonSettled(personId: Long, currentNetBalance: Double) {
        viewModelScope.launch {
            repository.markPersonSettled(personId, currentNetBalance)
        }
    }

    fun deleteLoanEntry(entry: LoanEntryEntity) {
        viewModelScope.launch {
            repository.deleteLoanEntry(entry)
        }
    }

    fun deleteLoanPerson(person: LoanPersonEntity) {
        viewModelScope.launch {
            repository.deleteLoanPerson(person)
        }
    }

    // Preferences actions
    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setSelectedPresetId(presetId: String) {
        viewModelScope.launch {
            preferencesRepository.setSelectedPresetId(presetId)
        }
    }

    fun setCustomColorHex(hex: String) {
        viewModelScope.launch {
            preferencesRepository.setCustomColorHex(hex)
        }
    }

    fun setCustomFlatColorHex(hex: String) {
        setCustomColorHex(hex)
    }

    fun setAccentColor(accent: AccentColorOption) {
        viewModelScope.launch {
            preferencesRepository.setAccentColor(accent)
        }
    }

    fun setCustomAccentHex(hex: String) {
        setCustomFlatColorHex(hex)
    }

    fun setCurrencySymbol(symbol: String) {
        viewModelScope.launch {
            preferencesRepository.setCurrencySymbol(symbol)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    // Security (4-Digit PIN & Biometric) actions
    suspend fun setPin(pin: String) {
        preferencesRepository.setPin(pin)
    }

    suspend fun verifyPin(pin: String): Boolean = preferencesRepository.verifyPin(pin)

    suspend fun clearPin() {
        preferencesRepository.clearPin()
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        preferencesRepository.setBiometricEnabled(enabled)
    }

    // Backup helpers
    suspend fun getDatabaseSnapshot(): DatabaseSnapshot = repository.getSnapshot()

    suspend fun restoreBackupSnapshot(snapshot: DatabaseSnapshot, restoredCurrency: String?, isReplace: Boolean) {
        repository.restoreSnapshot(snapshot, isReplace)
        if (!restoredCurrency.isNullOrBlank()) {
            preferencesRepository.setCurrencySymbol(restoredCurrency)
        }
    }

    class Factory(
        private val repository: FinanceRepository,
        private val preferencesRepository: UserPreferencesRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, preferencesRepository) as T
        }
    }
}

private data class Quad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

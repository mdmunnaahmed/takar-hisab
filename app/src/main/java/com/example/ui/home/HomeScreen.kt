package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.TransactionWithCategory
import com.example.data.model.AppLanguage
import com.example.data.model.TransactionType
import com.example.ui.HomeUiState
import com.example.ui.components.AmountText
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SegmentedTabControl
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.BrandTitleBanglaFontFamily
import com.example.ui.theme.BrandTitleEnglishFontFamily
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit,
    onSelectTab: (TransactionType) -> Unit,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSaveTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onCreateCategory: (CategoryEntity, (Long) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var showTransactionSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }

    val deletedMsg = strings.transactionDeleted
    val undoLabel = strings.undo

    val handleDeleteWithUndo: (TransactionEntity) -> Unit = { tx ->
        onDeleteTransaction(tx)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = deletedMsg,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                onSaveTransaction(tx)
            }
        }
    }

    val fabColor by animateColorAsState(
        targetValue = if (uiState.selectedTab == TransactionType.EXPENSE) {
            semantic.expense
        } else {
            semantic.income
        },
        animationSpec = tween(220),
        label = "fabColor"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingTransaction = null
                    showTransactionSheet = true
                },
                containerColor = fabColor,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("home_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (uiState.selectedTab == TransactionType.EXPENSE) {
                        strings.addExpense
                    } else {
                        strings.addIncome
                    },
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Header: TakaFlow + Sync Status Dot + Search Icon + Month Selector
                item(key = "home_header") {
                    HomeTopBar(
                        monthLabel = uiState.selectedMonth.shortLabel(),
                        isCurrentMonth = uiState.isCurrentMonth,
                        isCloudSynced = uiState.isCloudSynced,
                        isSearchActive = uiState.isSearchActive,
                        onSyncDotClick = {
                            scope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(
                                    message = if (uiState.isCloudSynced) strings.syncStatusSynced else strings.syncStatusOffline,
                                    duration = SnackbarDuration.Short
                                )
                            }
                        },
                        onToggleSearch = {
                            val newState = !uiState.isSearchActive
                            if (!newState) {
                                onSearchQueryChanged("")
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }
                            onToggleSearch(newState)
                        },
                        onPrevMonth = onPrevMonth,
                        onNextMonth = onNextMonth,
                        onJumpCurrentMonth = onJumpCurrentMonth
                    )
                }

                // Expandable Instant Search Bar (filters all months in memory)
                item(key = "home_search_bar") {
                    AnimatedVisibility(visible = uiState.isSearchActive) {
                        LaunchedEffect(Unit) {
                            withFrameNanos { }
                            delay(100)
                            runCatching { focusRequester.requestFocus() }
                            keyboardController?.show()
                        }
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChanged,
                            placeholder = {
                                Text(
                                    text = strings.searchPlaceholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        if (uiState.searchQuery.isNotEmpty()) {
                                            onSearchQueryChanged("")
                                        } else {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            onToggleSearch(false)
                                        }
                                    },
                                    modifier = Modifier.testTag("home_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.searchCloseAction,
                                        tint = semantic.mutedText
                                    )
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = semantic.cardBorder,
                                focusedContainerColor = semantic.cardSurface,
                                unfocusedContainerColor = semantic.cardSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                                .focusRequester(focusRequester)
                        )
                    }
                }

                val showingSearchResults = uiState.isSearchActive && uiState.searchQuery.isNotBlank()

                if (showingSearchResults) {
                    item(key = "search_result_count") {
                        Text(
                            text = strings.searchResultsCount(uiState.searchResultCount),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    if (uiState.searchGroups.isEmpty()) {
                        item(key = "search_empty_state") {
                            EmptyStateCard(
                                icon = Icons.Rounded.SearchOff,
                                title = strings.searchEmptyTitle,
                                subtitle = strings.searchEmptySubtitle,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    } else {
                        uiState.searchGroups.forEach { group ->
                            item(key = "search_header_${group.dateIso}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.friendlyDateHeader(group.dateIso),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = semantic.mutedText
                                    )
                                    AmountText(
                                        text = CurrencyFormatter.format(group.dayTotal, currencySymbol),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = semantic.mutedText
                                    )
                                }
                            }

                            items(
                                items = group.items,
                                key = { "search_tx_${it.transaction.id}" }
                            ) { item ->
                                SwipeableTransactionCard(
                                    item = item,
                                    currencySymbol = currencySymbol,
                                    onClick = {
                                        editingTransaction = item.transaction
                                        showTransactionSheet = true
                                    },
                                    onDelete = { handleDeleteWithUndo(item.transaction) }
                                )
                            }
                        }
                    }
                } else {
                    // Hero Overview Card
                    item(key = "hero_card") {
                        HeroOverviewCard(
                            remainingBalance = uiState.remainingBalance,
                            totalIncome = uiState.totalIncome,
                            totalExpense = uiState.totalExpense,
                            spendingRatio = uiState.spendingRatio,
                            spendingPercent = uiState.spendingPercent,
                            currencySymbol = currencySymbol
                        )
                    }

                    // Contextual 2-Segment Tabs (Expenses default / Income)
                    item(key = "home_tabs") {
                        SegmentedTabControl(
                            items = listOf(
                                TransactionType.EXPENSE to strings.expenses,
                                TransactionType.INCOME to strings.income
                            ),
                            selected = uiState.selectedTab,
                            onSelect = onSelectTab,
                            activeColorFor = { type ->
                                if (type == TransactionType.EXPENSE) semantic.expense else semantic.income
                            },
                            testTagPrefix = "home_tab"
                        )
                    }

                    // Empty State or Grouped Transaction List
                    if (uiState.groups.isEmpty()) {
                        item(key = "empty_state") {
                            EmptyStateCard(
                                icon = if (uiState.selectedTab == TransactionType.EXPENSE) {
                                    Icons.Rounded.ReceiptLong
                                } else {
                                    Icons.Rounded.AccountBalanceWallet
                                },
                                title = if (uiState.selectedTab == TransactionType.EXPENSE) {
                                    strings.emptyExpensesTitle
                                } else {
                                    strings.emptyIncomeTitle
                                },
                                subtitle = if (uiState.selectedTab == TransactionType.EXPENSE) {
                                    strings.emptyExpensesSubtitle
                                } else {
                                    strings.emptyIncomeSubtitle
                                },
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    } else {
                        uiState.groups.forEach { group ->
                            item(key = "header_${group.dateIso}") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.friendlyDateHeader(group.dateIso),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = semantic.mutedText
                                    )
                                    AmountText(
                                        text = CurrencyFormatter.format(group.dayTotal, currencySymbol),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = semantic.mutedText
                                    )
                                }
                            }

                            items(
                                items = group.items,
                                key = { "tx_${it.transaction.id}" }
                            ) { item ->
                                SwipeableTransactionCard(
                                    item = item,
                                    currencySymbol = currencySymbol,
                                    onClick = {
                                        editingTransaction = item.transaction
                                        showTransactionSheet = true
                                    },
                                    onDelete = { handleDeleteWithUndo(item.transaction) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTransactionSheet) {
        TransactionFormSheet(
            initialType = editingTransaction?.transactionType ?: uiState.selectedTab,
            categories = categories,
            currencySymbol = currencySymbol,
            editingTransaction = editingTransaction,
            onDismiss = {
                showTransactionSheet = false
                editingTransaction = null
            },
            onSaveTransaction = { tx ->
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onSaveTransaction(tx)
            },
            onDeleteTransaction = handleDeleteWithUndo,
            onCreateCategory = onCreateCategory
        )
    }
}

@Composable
private fun HomeTopBar(
    monthLabel: String,
    isCurrentMonth: Boolean,
    isCloudSynced: Boolean,
    isSearchActive: Boolean,
    onSyncDotClick: () -> Unit,
    onToggleSearch: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpCurrentMonth: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val syncDotColor by animateColorAsState(
        targetValue = if (isCloudSynced) semantic.income else semantic.warning,
        animationSpec = tween(260),
        label = "syncDotColor"
    )
    val syncDescription = if (isCloudSynced) strings.syncStatusSynced else strings.syncStatusOffline
    val isBangla = strings.language == AppLanguage.BN

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Branding Block: App Logo badge + Brand Title + Sync Status Subtitle
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onSyncDotClick)
                .padding(vertical = 2.dp, horizontal = 2.dp)
                .semantics { contentDescription = syncDescription }
                .testTag("home_sync_status_dot")
        ) {
            Image(
                painter = painterResource(id = R.drawable.home_logo),
                contentDescription = "App Logo",
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = strings.appName,
                    fontFamily = if (isBangla) BrandTitleBanglaFontFamily else BrandTitleEnglishFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 19.sp,
                    letterSpacing = if (isBangla) 0.sp else (-0.4).sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(syncDotColor)
                    )
                    Text(
                        text = syncDescription,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = semantic.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onToggleSearch,
                modifier = Modifier.testTag("home_search_toggle")
            ) {
                Icon(
                    imageVector = if (isSearchActive) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = if (isSearchActive) strings.searchCloseAction else strings.searchTransactionsAction,
                    tint = if (isSearchActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Compact interactive Month Selector (< Dec 2026 >)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = semantic.cardSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isCurrentMonth) semantic.cardBorder else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevMonth,
                        modifier = Modifier.testTag("home_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = strings.previousPeriod,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onJumpCurrentMonth)
                            .padding(horizontal = 4.dp, vertical = 10.dp)
                            .testTag("home_month_label"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = monthLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCurrentMonth) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier.testTag("home_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = strings.nextPeriod,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroOverviewCard(
    remainingBalance: Double,
    totalIncome: Double,
    totalExpense: Double,
    spendingRatio: Float,
    spendingPercent: Int,
    currencySymbol: String
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val primaryAccent = MaterialTheme.colorScheme.primary

    val animatedProgress by animateFloatAsState(
        targetValue = spendingRatio,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "spendingRatio"
    )

    val progressBarColor = when {
        totalIncome <= 0.0 && totalExpense > 0.0 -> semantic.expense
        spendingPercent >= 90 -> semantic.expense
        spendingPercent >= 70 -> semantic.warning
        else -> primaryAccent
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                primaryAccent.copy(alpha = 0.13f),
                                Color.Transparent
                            ),
                            center = Offset(size.width * 0.92f, size.height * 0.12f),
                            radius = size.width * 0.65f
                        ),
                        radius = size.width * 0.65f,
                        center = Offset(size.width * 0.92f, size.height * 0.12f)
                    )
                }
                .padding(20.dp)
        ) {
            Text(
                text = strings.remainingBalance,
                style = MaterialTheme.typography.labelMedium,
                color = semantic.mutedText
            )
            Spacer(modifier = Modifier.height(6.dp))
            AmountText(
                text = CurrencyFormatter.format(remainingBalance, currencySymbol),
                style = MaterialTheme.typography.displayMedium,
                color = if (remainingBalance < -0.004) semantic.expense else MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Side-by-side Income & Expense metric pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricPill(
                    label = strings.income,
                    amount = CurrencyFormatter.format(totalIncome, currencySymbol),
                    dotColor = semantic.income,
                    modifier = Modifier.weight(1f)
                )
                MetricPill(
                    label = strings.expenses,
                    amount = CurrencyFormatter.format(totalExpense, currencySymbol),
                    dotColor = semantic.expense,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Slim smooth Spending Ratio Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (totalIncome > 0.0) {
                        strings.spentOfIncome(spendingPercent)
                    } else if (totalExpense > 0.0) {
                        strings.noIncomeLogged
                    } else {
                        strings.spentOfIncome(0)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.mutedText
                )
                if (totalIncome > 0.0) {
                    Text(
                        text = "${spendingPercent.coerceAtMost(999)}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.SemiBold,
                        color = progressBarColor
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(semantic.elevatedSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(progressBarColor.copy(alpha = 0.85f), progressBarColor)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    amount: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = semantic.elevatedSurface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.mutedText
                )
            }
            AmountText(
                text = amount,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableTransactionCard(
    item: TransactionWithCategory,
    currencySymbol: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(semantic.expense.copy(alpha = 0.2f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = semantic.expense,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    ) {
        TransactionRowCard(
            item = item,
            currencySymbol = currencySymbol,
            onClick = onClick
        )
    }
}

@Composable
fun TransactionRowCard(
    item: TransactionWithCategory,
    currencySymbol: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val tx = item.transaction
    val categoryName = strings.categoryDisplayName(item.category)
    val iconKey = item.category?.iconKey ?: "category"
    val colorHex = item.category?.colorHex ?: 0xFF64748B
    val isExpense = tx.transactionType == TransactionType.EXPENSE
    val amountColor = if (isExpense) semantic.expense else semantic.income
    val primaryLabel = tx.note.ifBlank { categoryName }

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("tx_card_${tx.id}"),
        shape = RoundedCornerShape(16.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(
                iconKey = iconKey,
                colorHex = colorHex,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = primaryLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = categoryName,
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            AmountText(
                text = (if (isExpense) "-" else "+") + CurrencyFormatter.format(tx.amount, currencySymbol),
                style = MaterialTheme.typography.titleMedium,
                color = amountColor
            )
        }
    }
}

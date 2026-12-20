package com.example.ui.stats

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.PieChartOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryBreakdownItem
import com.example.data.local.TransactionWithCategory
import com.example.data.model.StatsTimeframe
import com.example.data.model.TransactionType
import com.example.ui.StatsUiState
import com.example.ui.components.AmountText
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SegmentedTabControl
import com.example.ui.components.TakaFlowDatePickerDialog
import com.example.ui.home.TransactionRowCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils

@Composable
fun StatsScreen(
    uiState: StatsUiState,
    currencySymbol: String,
    onSelectTimeframe: (StatsTimeframe) -> Unit,
    onNavigatePeriod: (Int) -> Unit,
    onSetCustomRange: (String, String) -> Unit,
    onSelectTab: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    var selectedCategorySheet by remember { mutableStateOf<CategoryBreakdownItem?>(null) }
    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 14.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item(key = "stats_header") {
                Text(
                    text = strings.statsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Timeframe Segmented Selector
            item(key = "stats_timeframes") {
                SegmentedTabControl(
                    items = listOf(
                        StatsTimeframe.WEEKLY to strings.timeframeWeekly,
                        StatsTimeframe.MONTHLY to strings.timeframeMonthly,
                        StatsTimeframe.ANNUAL to strings.timeframeAnnual,
                        StatsTimeframe.CUSTOM to strings.timeframeCustom
                    ),
                    selected = uiState.period.timeframe,
                    onSelect = onSelectTimeframe,
                    testTagPrefix = "stats_timeframe"
                )
            }

            // Period Navigator or Custom Date Pickers
            item(key = "stats_period_nav") {
                if (uiState.period.timeframe != StatsTimeframe.CUSTOM) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = semantic.cardSurface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = { onNavigatePeriod(-1) },
                                modifier = Modifier.testTag("stats_prev_period")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    contentDescription = strings.previousPeriod,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = uiState.periodLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { onNavigatePeriod(1) },
                                modifier = Modifier.testTag("stats_next_period")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = strings.nextPeriod,
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CustomDateButton(
                            label = strings.fromLabel,
                            dateIso = uiState.startIso,
                            onClick = { pickingStartDate = true },
                            modifier = Modifier.weight(1f)
                        )
                        CustomDateButton(
                            label = strings.toLabel,
                            dateIso = uiState.endIso,
                            onClick = { pickingEndDate = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Compact 3-Column Summary Card (Income, Expense, Net Savings + Savings Rate %)
            item(key = "stats_summary_card") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = semantic.cardSurface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryMetricColumn(
                                label = strings.income,
                                value = CurrencyFormatter.format(uiState.totalIncome, currencySymbol),
                                valueColor = semantic.income,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryMetricColumn(
                                label = strings.expenses,
                                value = CurrencyFormatter.format(uiState.totalExpense, currencySymbol),
                                valueColor = semantic.expense,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryMetricColumn(
                                label = strings.netSavings,
                                value = CurrencyFormatter.format(uiState.netSavings, currencySymbol),
                                valueColor = if (uiState.netSavings >= 0) MaterialTheme.colorScheme.primary else semantic.expense,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Savings Rate Pill
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(semantic.elevatedSurface.copy(alpha = 0.7f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.savingsRate,
                                style = MaterialTheme.typography.labelMedium,
                                color = semantic.mutedText
                            )
                            val rateColor = when {
                                uiState.totalIncome <= 0.0 -> semantic.mutedText
                                uiState.savingsRatePercent >= 20 -> semantic.income
                                uiState.savingsRatePercent >= 0 -> MaterialTheme.colorScheme.primary
                                else -> semantic.expense
                            }
                            Text(
                                text = if (uiState.totalIncome > 0.0) "${uiState.savingsRatePercent}%" else "—",
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.Bold,
                                color = rateColor
                            )
                        }
                    }
                }
            }

            // Expenses / Income Toggle
            item(key = "stats_type_toggle") {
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
                    testTagPrefix = "stats_tab"
                )
            }

            // Donut Chart or Empty State
            if (uiState.breakdowns.isEmpty()) {
                item(key = "stats_empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.PieChartOutline,
                        title = strings.noStatsTitle,
                        subtitle = strings.noStatsSubtitle
                    )
                }
            } else {
                item(key = "stats_donut") {
                    AnimatedDonutChartCard(
                        breakdowns = uiState.breakdowns,
                        totalAmount = uiState.activeTabTotal,
                        currencySymbol = currencySymbol,
                        centerLabel = if (uiState.selectedTab == TransactionType.EXPENSE) {
                            strings.totalExpense
                        } else {
                            strings.totalIncome
                        },
                        animationKey = "${uiState.startIso}_${uiState.endIso}_${uiState.selectedTab.value}"
                    )
                }

                item(key = "breakdown_header") {
                    Text(
                        text = strings.categoryBreakdown,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                    )
                }

                items(
                    items = uiState.breakdowns,
                    key = { "cat_break_${it.categoryId}" }
                ) { item ->
                    CategoryBreakdownRow(
                        item = item,
                        currencySymbol = currencySymbol,
                        onClick = { selectedCategorySheet = item }
                    )
                }
            }
        }
    }

    if (pickingStartDate) {
        TakaFlowDatePickerDialog(
            initialDateIso = uiState.startIso,
            onDateSelected = { picked ->
                onSetCustomRange(picked, uiState.endIso)
                pickingStartDate = false
            },
            onDismiss = { pickingStartDate = false }
        )
    }

    if (pickingEndDate) {
        TakaFlowDatePickerDialog(
            initialDateIso = uiState.endIso,
            onDateSelected = { picked ->
                onSetCustomRange(uiState.startIso, picked)
                pickingEndDate = false
            },
            onDismiss = { pickingEndDate = false }
        )
    }

    selectedCategorySheet?.let { categoryItem ->
        val filteredTxs = remember(uiState.transactionsInPeriod, categoryItem.categoryId) {
            uiState.transactionsInPeriod.filter { it.transaction.categoryId == categoryItem.categoryId }
        }
        CategoryTransactionsBottomSheet(
            breakdown = categoryItem,
            transactions = filteredTxs,
            currencySymbol = currencySymbol,
            periodLabel = uiState.periodLabel,
            onDismiss = { selectedCategorySheet = null }
        )
    }
}

@Composable
private fun CustomDateButton(
    label: String,
    dateIso: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = semantic.mutedText
                )
                Text(
                    text = DateUtils.formatShortDate(dateIso),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = semantic.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        AmountText(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = valueColor
        )
    }
}

@Composable
private fun AnimatedDonutChartCard(
    breakdowns: List<CategoryBreakdownItem>,
    totalAmount: Double,
    currencySymbol: String,
    centerLabel: String,
    animationKey: String
) {
    val semantic = TakaFlowTheme.colors
    val animProgress = remember(animationKey, breakdowns) { Animatable(0f) }

    LaunchedEffect(animationKey, breakdowns) {
        animProgress.snapTo(0f)
        animProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
        )
    }

    val trackColor = semantic.elevatedSurface

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 26.dp, horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier.size(220.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 28.dp.toPx()
                    val diameter = minOf(size.width, size.height) - strokePx
                    val topLeft = Offset(
                        (size.width - diameter) / 2f,
                        (size.height - diameter) / 2f
                    )
                    val arcSize = Size(diameter, diameter)

                    // Subtle background ring
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )

                    val gapAngle = if (breakdowns.size > 1) 2.5f else 0f
                    var currentStart = -90f
                    val progress = animProgress.value

                    breakdowns.forEach { slice ->
                        val rawSweep = slice.percentage * 360f * progress
                        val drawSweep = (rawSweep - gapAngle).coerceAtLeast(0.8f)
                        if (rawSweep > 0.5f) {
                            drawArc(
                                color = Color(slice.colorHex),
                                startAngle = currentStart + gapAngle / 2f,
                                sweepAngle = drawSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = strokePx,
                                    cap = if (breakdowns.size == 1) StrokeCap.Butt else StrokeCap.Butt
                                )
                            )
                        }
                        currentStart += rawSweep
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Text(
                        text = centerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.mutedText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    AmountText(
                        text = CurrencyFormatter.format(totalAmount, currencySymbol),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    item: CategoryBreakdownItem,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val catColor = Color(item.colorHex)
    val pctInt = (item.percentage * 100f).toInt().coerceIn(0, 100)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_category_${item.categoryName.lowercase().replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CategoryBadge(
                iconKey = item.iconKey,
                colorHex = item.colorHex,
                size = 42.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.breakdownDisplayName(item.categoryName),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AmountText(
                        text = CurrencyFormatter.format(item.amount, currencySymbol),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(semantic.elevatedSurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(item.percentage.coerceIn(0.03f, 1f))
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(catColor)
                        )
                    }
                    Text(
                        text = "$pctInt% • ${item.count}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = semantic.mutedText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryTransactionsBottomSheet(
    breakdown: CategoryBreakdownItem,
    transactions: List<TransactionWithCategory>,
    currencySymbol: String,
    periodLabel: String,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CategoryBadge(
                        iconKey = breakdown.iconKey,
                        colorHex = breakdown.colorHex,
                        size = 44.dp
                    )
                    Column {
                        Text(
                            text = strings.breakdownDisplayName(breakdown.categoryName),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$periodLabel • ${strings.entriesCount(transactions.size)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.mutedText
                        )
                    }
                }
                AmountText(
                    text = CurrencyFormatter.format(breakdown.amount, currencySymbol),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(breakdown.colorHex)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(transactions, key = { "sheet_tx_${it.transaction.id}" }) { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.friendlyDateHeader(item.transaction.dateIso),
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.mutedText,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                        TransactionRowCard(
                            item = item,
                            currencySymbol = currencySymbol,
                            onClick = {}
                        )
                    }
                }
            }
        }
    }
}

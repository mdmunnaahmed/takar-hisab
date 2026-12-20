package com.example.ui.loans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LoanPersonSummary
import com.example.data.model.LoanEntryType
import com.example.data.model.LoanFilter
import com.example.ui.LoansUiState
import com.example.ui.components.AmountText
import com.example.ui.components.EmptyStateCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils
import kotlin.math.abs

@Composable
fun LoansScreen(
    uiState: LoansUiState,
    currencySymbol: String,
    onSelectFilter: (LoanFilter) -> Unit,
    onPersonClick: (Long) -> Unit,
    onAddLoanEntry: (
        personName: String,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        dueDateIso: String?,
        note: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("loans_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.addLoanEntry,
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
                    top = 14.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "loans_header") {
                    Text(
                        text = strings.loansTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Dual Summary Card: You'll Get (Emerald) & You'll Give (Rose)
                item(key = "loans_dual_summary") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LoanSummaryCard(
                            title = strings.youWillGet,
                            amount = CurrencyFormatter.format(uiState.totalYouWillGet, currencySymbol),
                            accent = semantic.income,
                            icon = Icons.Rounded.ArrowDownward,
                            modifier = Modifier.weight(1f)
                        )
                        LoanSummaryCard(
                            title = strings.youWillGive,
                            amount = CurrencyFormatter.format(uiState.totalYouWillGive, currencySymbol),
                            accent = semantic.expense,
                            icon = Icons.Rounded.ArrowUpward,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Filter Chips: Active (default), To Get, To Give, Settled
                item(key = "loans_filters") {
                    val filters = listOf(
                        LoanFilter.ACTIVE to strings.filterActive,
                        LoanFilter.TO_GET to strings.filterToGet,
                        LoanFilter.TO_GIVE to strings.filterToGive,
                        LoanFilter.SETTLED to strings.filterSettled
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filters) { (filter, label) ->
                            val selected = filter == uiState.selectedFilter
                            val chipAccent = when (filter) {
                                LoanFilter.TO_GET -> semantic.income
                                LoanFilter.TO_GIVE -> semantic.expense
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Surface(
                                onClick = { onSelectFilter(filter) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) chipAccent.copy(alpha = 0.16f) else semantic.cardSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) chipAccent.copy(alpha = 0.7f) else semantic.cardBorder
                                ),
                                modifier = Modifier.testTag("loan_filter_${filter.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) chipAccent else semantic.mutedText
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.filteredSummaries.isEmpty()) {
                    item(key = "loans_empty") {
                        EmptyStateCard(
                            icon = Icons.Rounded.Handshake,
                            title = strings.emptyLoansTitle,
                            subtitle = strings.emptyLoansSubtitle,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                } else {
                    items(
                        items = uiState.filteredSummaries,
                        key = { "loan_person_${it.person.id}" }
                    ) { summary ->
                        PersonSummaryCard(
                            summary = summary,
                            currencySymbol = currencySymbol,
                            onClick = { onPersonClick(summary.person.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddLoanEntrySheet(
            existingPersons = uiState.allPersons,
            currencySymbol = currencySymbol,
            onDismiss = { showAddSheet = false },
            onSave = onAddLoanEntry
        )
    }
}

@Composable
private fun LoanSummaryCard(
    title: String,
    amount: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = semantic.mutedText
                )
            }
            AmountText(
                text = amount,
                style = MaterialTheme.typography.titleLarge,
                color = accent
            )
        }
    }
}

@Composable
private fun PersonSummaryCard(
    summary: LoanPersonSummary,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val initial = summary.person.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    val statusColor = when {
        summary.isToGet -> semantic.income
        summary.isToGive -> semantic.expense
        else -> semantic.mutedText
    }
    val statusText = when {
        summary.isToGet -> strings.owesYou(CurrencyFormatter.format(summary.netBalance, currencySymbol))
        summary.isToGive -> strings.youOwe(CurrencyFormatter.format(abs(summary.netBalance), currencySymbol))
        else -> strings.settledLabel
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("loan_person_card_${summary.person.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = summary.person.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.updatedOn(DateUtils.formatShortDate(summary.lastEntryDateIso)),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.mutedText
                    )
                    if (!summary.isSettled && summary.nextDueDateIso != null) {
                        Text(
                            text = strings.dueOn(DateUtils.formatShortDate(summary.nextDueDateIso)),
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.warning
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = statusColor.copy(alpha = 0.14f)
            ) {
                AmountText(
                    text = statusText,
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = semantic.mutedText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

package com.example.ui.loans

import android.content.Intent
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LoanEntryEntity
import com.example.data.local.LoanPersonEntity
import com.example.data.model.LoanEntryType
import com.example.ui.PersonLedgerDetailState
import com.example.ui.components.AmountText
import com.example.ui.i18n.AppStrings
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonLedgerScreen(
    detailState: PersonLedgerDetailState,
    allPersons: List<LoanPersonEntity>,
    currencySymbol: String,
    onBack: () -> Unit,
    onAddEntry: (
        personName: String,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        dueDateIso: String?,
        note: String
    ) -> Unit,
    onRecordRepayment: (personId: Long, entryType: LoanEntryType, amount: Double, dateIso: String, note: String) -> Unit,
    onMarkSettled: (personId: Long, netBalance: Double) -> Unit,
    onDeleteEntry: (LoanEntryEntity) -> Unit,
    onDeletePerson: (LoanPersonEntity) -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val person = detailState.person

    var showRepaymentSheet by remember { mutableStateOf(false) }
    var showAddEntrySheet by remember { mutableStateOf(false) }
    var showSettleConfirm by remember { mutableStateOf(false) }
    var showDeletePersonConfirm by remember { mutableStateOf(false) }
    var entryToDelete by remember { mutableStateOf<LoanEntryEntity?>(null) }

    val isSettled = abs(detailState.netBalance) < 0.005
    val statusColor = when {
        detailState.netBalance >= 0.005 -> semantic.income
        detailState.netBalance <= -0.005 -> semantic.expense
        else -> semantic.mutedText
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = person?.name ?: strings.ledgerFallbackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ledger_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                actions = {
                    if (person != null) {
                        IconButton(
                            onClick = {
                                val statementText = buildLoanStatementText(
                                    personName = person.name,
                                    netBalance = detailState.netBalance,
                                    entries = detailState.entries,
                                    currencySymbol = currencySymbol,
                                    strings = strings
                                )
                                try {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, strings.loanStatementTitle(person.name))
                                        putExtra(Intent.EXTRA_TEXT, statementText)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(sendIntent, strings.shareStatementChooserTitle)
                                    )
                                } catch (_: Exception) {
                                    // Safely ignore if no share target exists
                                }
                            },
                            modifier = Modifier.testTag("ledger_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = strings.shareStatementAction,
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        IconButton(
                            onClick = { showAddEntrySheet = true },
                            modifier = Modifier.testTag("ledger_add_more_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = strings.addLoanEntry,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { showDeletePersonConfirm = true },
                            modifier = Modifier.testTag("ledger_delete_person_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = semantic.expense
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            if (person != null) {
                Surface(
                    color = semantic.cardSurface,
                    border = BorderStroke(1.dp, semantic.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showRepaymentSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("record_repayment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Payments,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.recordRepayment,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { showSettleConfirm = true },
                            enabled = !isSettled,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (detailState.netBalance >= 0) semantic.income else MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("mark_settled_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.markSettled,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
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
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Running Net Balance Hero Card
                item(key = "net_balance_card") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = semantic.cardSurface,
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = when {
                                    detailState.netBalance >= 0.005 -> strings.personOwesYouHeader(person?.name ?: "")
                                    detailState.netBalance <= -0.005 -> strings.youOwePersonHeader(person?.name ?: "")
                                    else -> strings.balanceSettled
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = semantic.mutedText
                            )
                            AmountText(
                                text = CurrencyFormatter.format(abs(detailState.netBalance), currencySymbol),
                                style = MaterialTheme.typography.displayMedium,
                                color = statusColor
                            )
                            Text(
                                text = strings.ledgerEntriesCount(detailState.entries.size),
                                style = MaterialTheme.typography.bodySmall,
                                color = semantic.mutedText
                            )
                        }
                    }
                }

                item(key = "timeline_header") {
                    Text(
                        text = strings.timelineLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
                    )
                }

                items(
                    items = detailState.entries,
                    key = { "entry_${it.id}" }
                ) { entry ->
                    LoanTimelineCard(
                        entry = entry,
                        currencySymbol = currencySymbol,
                        onDeleteClick = { entryToDelete = entry }
                    )
                }
            }
        }
    }

    if (showRepaymentSheet && person != null) {
        RecordRepaymentSheet(
            personName = person.name,
            currentNetBalance = detailState.netBalance,
            currencySymbol = currencySymbol,
            onDismiss = { showRepaymentSheet = false },
            onSaveRepayment = { type, amount, dateIso, note ->
                onRecordRepayment(person.id, type, amount, dateIso, note)
            }
        )
    }

    if (showAddEntrySheet && person != null) {
        AddLoanEntrySheet(
            existingPersons = allPersons,
            currencySymbol = currencySymbol,
            prefillPersonName = person.name,
            onDismiss = { showAddEntrySheet = false },
            onSave = onAddEntry
        )
    }

    if (showSettleConfirm && person != null && !isSettled) {
        val absBal = CurrencyFormatter.format(abs(detailState.netBalance), currencySymbol)
        AlertDialog(
            onDismissRequest = { showSettleConfirm = false },
            title = { Text(strings.settleConfirmTitle) },
            text = {
                Text(strings.settleConfirmBody(person.name, absBal, detailState.netBalance > 0))
            },
            confirmButton = {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onMarkSettled(person.id, detailState.netBalance)
                        showSettleConfirm = false
                    }
                ) {
                    Text(strings.confirm)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettleConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    if (showDeletePersonConfirm && person != null) {
        AlertDialog(
            onDismissRequest = { showDeletePersonConfirm = false },
            title = { Text(strings.deletePersonTitle(person.name)) },
            text = { Text(strings.deletePersonBody(person.name, detailState.entries.size)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePerson(person)
                        showDeletePersonConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.expense)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeletePersonConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }

    entryToDelete?.let { entry ->
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            title = { Text(strings.deleteEntryTitle) },
            text = { Text(strings.deleteEntryBody(CurrencyFormatter.format(entry.amount, currencySymbol))) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteEntry(entry)
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.expense)
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun LoanTimelineCard(
    entry: LoanEntryEntity,
    currencySymbol: String,
    onDeleteClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val type = entry.loanEntryType

    val (label, badgeColor, icon) = when (type) {
        LoanEntryType.LENT -> Triple(strings.youLent, semantic.income, Icons.Rounded.ArrowUpward)
        LoanEntryType.BORROWED -> Triple(strings.youBorrowed, semantic.expense, Icons.Rounded.ArrowDownward)
        LoanEntryType.RECEIVED_REPAYMENT -> Triple(strings.repaymentReceived, MaterialTheme.colorScheme.primary, Icons.Rounded.ArrowDownward)
        LoanEntryType.PAID_REPAYMENT -> Triple(strings.repaymentPaid, MaterialTheme.colorScheme.primary, Icons.Rounded.ArrowUpward)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = semantic.cardSurface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (entry.note.isNotBlank()) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = strings.friendlyDateHeader(entry.dateIso),
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.mutedText
                    )
                    if (!entry.dueDateIso.isNullOrBlank()) {
                        Text(
                            text = strings.dueOn(DateUtils.formatShortDate(entry.dueDateIso)),
                            style = MaterialTheme.typography.labelSmall,
                            color = semantic.warning
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            AmountText(
                text = CurrencyFormatter.format(entry.amount, currencySymbol),
                style = MaterialTheme.typography.titleMedium,
                color = badgeColor
            )
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.delete,
                    tint = semantic.mutedText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun buildLoanStatementText(
    personName: String,
    netBalance: Double,
    entries: List<LoanEntryEntity>,
    currencySymbol: String,
    strings: AppStrings
): String {
    val formattedNet = CurrencyFormatter.format(abs(netBalance), currencySymbol)
    val sb = StringBuilder()
    sb.appendLine(strings.loanStatementTitle(personName))
    sb.appendLine("------------------------------")
    sb.appendLine(strings.loanStatementSummaryLine(personName, netBalance, formattedNet))

    val recent = entries.take(15)
    if (recent.isNotEmpty()) {
        sb.appendLine()
        sb.appendLine(strings.loanStatementRecentHeader())
        recent.forEach { entry ->
            val typeLabel = when (entry.loanEntryType) {
                LoanEntryType.LENT -> strings.youLent
                LoanEntryType.BORROWED -> strings.youBorrowed
                LoanEntryType.RECEIVED_REPAYMENT -> strings.repaymentReceived
                LoanEntryType.PAID_REPAYMENT -> strings.repaymentPaid
            }
            val dateStr = DateUtils.formatShortDate(entry.dateIso)
            val amountStr = CurrencyFormatter.format(entry.amount, currencySymbol)
            val noteSuffix = if (entry.note.isNotBlank()) " (${entry.note})" else ""
            sb.appendLine("• $dateStr — $typeLabel: $amountStr$noteSuffix")
        }
    }

    sb.appendLine()
    sb.append(strings.loanStatementFooter())
    return sb.toString()
}

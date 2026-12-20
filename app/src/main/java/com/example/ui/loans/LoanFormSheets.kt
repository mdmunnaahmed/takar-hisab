package com.example.ui.loans

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.LoanPersonEntity
import com.example.data.model.LoanEntryType
import com.example.ui.components.SegmentedTabControl
import com.example.ui.components.TakaFlowDatePickerDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddLoanEntrySheet(
    existingPersons: List<LoanPersonEntity>,
    currencySymbol: String,
    prefillPersonName: String? = null,
    onDismiss: () -> Unit,
    onSave: (
        personName: String,
        entryType: LoanEntryType,
        amount: Double,
        dateIso: String,
        dueDateIso: String?,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    var personName by remember { mutableStateOf(prefillPersonName ?: "") }
    var entryType by remember { mutableStateOf(LoanEntryType.LENT) }
    var amountText by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(DateUtils.todayIso()) }
    var dueDateIso by remember { mutableStateOf<String?>(null) }
    var noteText by remember { mutableStateOf("") }

    var pickingDate by remember { mutableStateOf(false) }
    var pickingDueDate by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = personName.trim().isNotEmpty() && parsedAmount > 0.0
    val activeAccent = if (entryType == LoanEntryType.LENT) semantic.income else semantic.expense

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
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Text(
                text = strings.addLoanEntry,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2-Way Toggle: I Lent vs I Borrowed
                SegmentedTabControl(
                    items = listOf(
                        LoanEntryType.LENT to strings.iLentLabel,
                        LoanEntryType.BORROWED to strings.iBorrowedLabel
                    ),
                    selected = entryType,
                    onSelect = { entryType = it },
                    activeColorFor = { type ->
                        if (type == LoanEntryType.LENT) semantic.income else semantic.expense
                    },
                    testTagPrefix = "loan_type"
                )

                // Person Name Input + Quick Chips for Existing Persons
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = personName,
                        onValueChange = { if (it.length <= 40) personName = it },
                        label = { Text(strings.personNameLabel) },
                        placeholder = { Text(strings.personNameHint) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.PersonOutline,
                                contentDescription = null,
                                tint = semantic.mutedText
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = activeAccent,
                            unfocusedBorderColor = semantic.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("loan_person_name_input")
                    )

                    if (existingPersons.isNotEmpty() && prefillPersonName == null) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(existingPersons, key = { "quick_person_${it.id}" }) { person ->
                                val isSelected = personName.equals(person.name, ignoreCase = true)
                                Surface(
                                    onClick = { personName = person.name },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSelected) activeAccent.copy(alpha = 0.16f) else semantic.elevatedSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) activeAccent else semantic.cardBorder
                                    )
                                ) {
                                    Text(
                                        text = person.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) activeAccent else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Amount Input
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = semantic.elevatedSurface,
                    border = BorderStroke(1.5.dp, activeAccent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currencySymbol,
                            style = MaterialTheme.typography.headlineMedium,
                            color = activeAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = semantic.mutedText.copy(alpha = 0.45f)
                                )
                            }
                            BasicTextField(
                                value = amountText,
                                onValueChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() || it == '.' }
                                    val parts = filtered.split(".")
                                    amountText = when {
                                        parts.size <= 1 -> filtered.take(10)
                                        else -> "${parts[0].take(10)}.${parts[1].take(2)}"
                                    }
                                },
                                textStyle = MaterialTheme.typography.headlineMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFeatureSettings = "tnum"
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(activeAccent),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("loan_amount_input")
                            )
                        }
                    }
                }

                // Date & Optional Due Date Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = { pickingDate = true },
                        shape = RoundedCornerShape(14.dp),
                        color = semantic.elevatedSurface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                    text = strings.dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.mutedText
                                )
                                Text(
                                    text = strings.friendlyDateHeader(dateIso),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { pickingDueDate = true },
                        shape = RoundedCornerShape(14.dp),
                        color = semantic.elevatedSurface,
                        border = BorderStroke(
                            1.dp,
                            if (dueDateIso != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            else semantic.cardBorder
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.dueDateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.mutedText
                                )
                                Text(
                                    text = dueDateIso?.let { DateUtils.formatShortDate(it) } ?: strings.optional,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (dueDateIso != null) MaterialTheme.colorScheme.primary else semantic.mutedText
                                )
                            }
                            if (dueDateIso != null) {
                                IconButton(onClick = { dueDateIso = null }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = strings.clearDueDate,
                                        tint = semantic.mutedText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Optional Note
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 80) noteText = it },
                    placeholder = { Text(strings.loanNoteHint) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeAccent,
                        unfocusedBorderColor = semantic.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("loan_note_input")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (canSave) {
                        onSave(
                            personName.trim(),
                            entryType,
                            parsedAmount,
                            dateIso,
                            dueDateIso,
                            noteText.trim()
                        )
                        onDismiss()
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = activeAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_loan_entry_button")
            ) {
                Text(
                    text = strings.save,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (pickingDate) {
        TakaFlowDatePickerDialog(
            initialDateIso = dateIso,
            onDateSelected = {
                dateIso = it
                pickingDate = false
            },
            onDismiss = { pickingDate = false }
        )
    }

    if (pickingDueDate) {
        TakaFlowDatePickerDialog(
            initialDateIso = dueDateIso ?: DateUtils.todayIso(),
            onDateSelected = {
                dueDateIso = it
                pickingDueDate = false
            },
            onDismiss = { pickingDueDate = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordRepaymentSheet(
    personName: String,
    currentNetBalance: Double,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSaveRepayment: (entryType: LoanEntryType, amount: Double, dateIso: String, note: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    val defaultType = if (currentNetBalance >= 0) {
        LoanEntryType.RECEIVED_REPAYMENT
    } else {
        LoanEntryType.PAID_REPAYMENT
    }

    var repaymentType by remember { mutableStateOf(defaultType) }
    var amountText by remember { mutableStateOf("") }
    var dateIso by remember { mutableStateOf(DateUtils.todayIso()) }
    var noteText by remember { mutableStateOf("") }
    var pickingDate by remember { mutableStateOf(false) }

    val remainingAbs = abs(currentNetBalance)
    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = parsedAmount > 0.0
    val accent = MaterialTheme.colorScheme.primary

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
                .imePadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = strings.recordRepayment,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (currentNetBalance >= 0) {
                        strings.personCurrentlyOwes(personName, CurrencyFormatter.format(remainingAbs, currencySymbol))
                    } else {
                        strings.youCurrentlyOwe(personName, CurrencyFormatter.format(remainingAbs, currencySymbol))
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = semantic.mutedText
                )
            }

            SegmentedTabControl(
                items = listOf(
                    LoanEntryType.RECEIVED_REPAYMENT to strings.theyPaidMe,
                    LoanEntryType.PAID_REPAYMENT to strings.iPaidThem
                ),
                selected = repaymentType,
                onSelect = { repaymentType = it },
                activeColorFor = { type ->
                    if (type == LoanEntryType.RECEIVED_REPAYMENT) semantic.income else semantic.expense
                },
                testTagPrefix = "repay_type"
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = semantic.elevatedSurface,
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currencySymbol,
                        style = MaterialTheme.typography.headlineMedium,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (amountText.isEmpty()) {
                            Text(
                                text = CurrencyFormatter.formatInput(remainingAbs),
                                style = MaterialTheme.typography.headlineMedium,
                                color = semantic.mutedText.copy(alpha = 0.45f)
                            )
                        }
                        BasicTextField(
                            value = amountText,
                            onValueChange = { raw ->
                                val filtered = raw.filter { it.isDigit() || it == '.' }
                                val parts = filtered.split(".")
                                amountText = when {
                                    parts.size <= 1 -> filtered.take(10)
                                    else -> "${parts[0].take(10)}.${parts[1].take(2)}"
                                }
                            },
                            textStyle = MaterialTheme.typography.headlineMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFeatureSettings = "tnum"
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(accent),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("repayment_amount_input")
                        )
                    }
                    if (remainingAbs >= 0.005) {
                        Surface(
                            onClick = { amountText = CurrencyFormatter.formatInput(remainingAbs) },
                            shape = RoundedCornerShape(8.dp),
                            color = accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = strings.full,
                                style = MaterialTheme.typography.labelMedium,
                                color = accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = { pickingDate = true },
                shape = RoundedCornerShape(14.dp),
                color = semantic.elevatedSurface,
                border = BorderStroke(1.dp, semantic.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.dateWithValue(strings.friendlyDateHeader(dateIso)),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 80) noteText = it },
                placeholder = { Text(strings.repaymentNoteHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (canSave) {
                        onSaveRepayment(repaymentType, parsedAmount, dateIso, noteText.trim())
                        onDismiss()
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_repayment_button")
            ) {
                Text(
                    text = strings.save,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (pickingDate) {
        TakaFlowDatePickerDialog(
            initialDateIso = dateIso,
            onDateSelected = {
                dateIso = it
                pickingDate = false
            },
            onDismiss = { pickingDate = false }
        )
    }
}

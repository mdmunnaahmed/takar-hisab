package com.example.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CategoryEntity
import com.example.data.local.TransactionEntity
import com.example.data.model.TransactionType
import com.example.ui.components.CategoryBadge
import com.example.ui.components.CategoryEditorSheet
import com.example.ui.components.TakaFlowDatePickerDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme
import com.example.util.CurrencyFormatter
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormSheet(
    initialType: TransactionType,
    categories: List<CategoryEntity>,
    currencySymbol: String,
    editingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSaveTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: ((TransactionEntity) -> Unit)? = null,
    onCreateCategory: (CategoryEntity, (Long) -> Unit) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val focusRequester = remember { FocusRequester() }

    val txType = editingTransaction?.transactionType ?: initialType
    val filteredCategories = remember(categories, txType) {
        categories.filter { it.transactionType == txType }
    }

    var amountText by remember {
        mutableStateOf(editingTransaction?.let { CurrencyFormatter.formatInput(it.amount) } ?: "")
    }
    var noteText by remember { mutableStateOf(editingTransaction?.note ?: "") }
    var dateIso by remember { mutableStateOf(editingTransaction?.dateIso ?: DateUtils.todayIso()) }
    var selectedCategoryId by remember {
        mutableLongStateOf(
            editingTransaction?.categoryId ?: filteredCategories.firstOrNull()?.id ?: 0L
        )
    }

    LaunchedEffect(filteredCategories) {
        if (selectedCategoryId == 0L && filteredCategories.isNotEmpty()) {
            selectedCategoryId = filteredCategories.first().id
        }
    }

    LaunchedEffect(Unit) {
        if (editingTransaction == null) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showNewCategorySheet by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toDoubleOrNull() ?: 0.0
    val canSave = parsedAmount > 0.0 && selectedCategoryId != 0L
    val accentColor = if (txType == TransactionType.EXPENSE) semantic.expense else semantic.income

    val todayIso = remember { DateUtils.todayIso() }
    val yesterdayIso = remember { DateUtils.yesterdayIso() }
    val isCustomDate = dateIso != todayIso && dateIso != yesterdayIso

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
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        editingTransaction == null && txType == TransactionType.EXPENSE -> strings.addExpense
                        editingTransaction == null && txType == TransactionType.INCOME -> strings.addIncome
                        txType == TransactionType.EXPENSE -> strings.editExpense
                        else -> strings.editIncome
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (editingTransaction != null && onDeleteTransaction != null) {
                    IconButton(
                        onClick = {
                            onDeleteTransaction(editingTransaction)
                            onDismiss()
                        },
                        modifier = Modifier.testTag("delete_tx_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.delete,
                            tint = semantic.expense
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick date chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateQuickChip(
                    label = strings.today,
                    selected = dateIso == todayIso,
                    accentColor = accentColor,
                    onClick = { dateIso = todayIso }
                )
                DateQuickChip(
                    label = strings.yesterday,
                    selected = dateIso == yesterdayIso,
                    accentColor = accentColor,
                    onClick = { dateIso = yesterdayIso }
                )
                DateQuickChip(
                    label = if (isCustomDate) DateUtils.formatShortDate(dateIso) else strings.pickDate,
                    selected = isCustomDate,
                    accentColor = accentColor,
                    showCalendar = true,
                    onClick = { showDatePicker = true }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Scrollable form body so Save button stays sticky above keyboard
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Large numeric amount input
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = semantic.elevatedSurface,
                    border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currencySymbol,
                            style = MaterialTheme.typography.displayMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (amountText.isEmpty()) {
                                Text(
                                    text = "0",
                                    style = MaterialTheme.typography.displayMedium,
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
                                textStyle = MaterialTheme.typography.displayMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontFeatureSettings = "tnum"
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(accentColor),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                                    .testTag("transaction_amount_input")
                            )
                        }
                    }
                }

                // Optional short note input
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 80) noteText = it },
                    placeholder = {
                        Text(
                            text = if (txType == TransactionType.EXPENSE) {
                                strings.noteHintExpense
                            } else {
                                strings.noteHintIncome
                            },
                            color = semantic.mutedText
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = semantic.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("transaction_note_input")
                )

                // 4-column Visual Category Grid
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.categoryLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = semantic.mutedText
                    )

                    val gridItems: List<CategoryEntity?> = filteredCategories + listOf(null)
                    val rows = gridItems.chunked(4)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { cat ->
                                    if (cat != null) {
                                        val isSelected = cat.id == selectedCategoryId
                                        CategoryGridTile(
                                            category = cat,
                                            isSelected = isSelected,
                                            onClick = { selectedCategoryId = cat.id },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        NewCategoryGridTile(
                                            onClick = { showNewCategorySheet = true },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                repeat(4 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Full-width sticky Save button
            Button(
                onClick = {
                    if (canSave) {
                        onSaveTransaction(
                            TransactionEntity(
                                id = editingTransaction?.id ?: 0L,
                                type = txType.value,
                                amount = parsedAmount,
                                categoryId = selectedCategoryId,
                                note = noteText.trim(),
                                dateIso = dateIso,
                                createdAt = editingTransaction?.createdAt ?: System.currentTimeMillis()
                            )
                        )
                        onDismiss()
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_transaction_button")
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

    if (showDatePicker) {
        TakaFlowDatePickerDialog(
            initialDateIso = dateIso,
            onDateSelected = {
                dateIso = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showNewCategorySheet) {
        CategoryEditorSheet(
            initialType = txType,
            onDismiss = { showNewCategorySheet = false },
            onSave = { newCategory ->
                onCreateCategory(newCategory) { createdId ->
                    selectedCategoryId = createdId
                }
                showNewCategorySheet = false
            }
        )
    }
}

@Composable
private fun DateQuickChip(
    label: String,
    selected: Boolean,
    accentColor: Color,
    showCalendar: Boolean = false,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) accentColor.copy(alpha = 0.16f) else semantic.elevatedSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accentColor.copy(alpha = 0.7f) else semantic.cardBorder
        )
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = 38.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showCalendar) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = if (selected) accentColor else semantic.mutedText,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) accentColor else semantic.mutedText
            )
        }
    }
}

@Composable
private fun CategoryGridTile(
    category: CategoryEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    val catColor = Color(category.colorHex)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isSelected) catColor.copy(alpha = 0.15f) else semantic.elevatedSurface.copy(alpha = 0.55f)
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) catColor else semantic.cardBorder,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag("category_tile_${category.name.lowercase().replace(" ", "_")}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CategoryBadge(
            iconKey = category.iconKey,
            colorHex = category.colorHex,
            size = 38.dp,
            cornerRadius = 11.dp,
            isSelected = isSelected
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = strings.categoryDisplayName(category),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface else semantic.mutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun NewCategoryGridTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(semantic.elevatedSurface.copy(alpha = 0.35f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag("new_category_tile"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = strings.newCategoryChip,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = strings.newCategoryChip,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CategoryEntity
import com.example.data.model.TransactionType
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.TakaFlowTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorSheet(
    initialType: TransactionType,
    editingCategory: CategoryEntity? = null,
    onDismiss: () -> Unit,
    onSave: (CategoryEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = TakaFlowTheme.colors
    val strings = LocalAppStrings.current

    var name by remember { mutableStateOf(editingCategory?.name ?: "") }
    var selectedType by remember {
        mutableStateOf(editingCategory?.transactionType ?: initialType)
    }
    var selectedIconKey by remember {
        mutableStateOf(editingCategory?.iconKey ?: "restaurant")
    }
    var useEmojiTab by remember {
        mutableStateOf(CategoryIconRegistry.isEmoji(editingCategory?.iconKey ?: ""))
    }
    var customEmojiText by remember {
        mutableStateOf(
            if (CategoryIconRegistry.isEmoji(editingCategory?.iconKey ?: "")) {
                CategoryIconRegistry.extractEmoji(editingCategory?.iconKey ?: "")
            } else ""
        )
    }
    var selectedColorHex by remember {
        mutableLongStateOf(editingCategory?.colorHex ?: CategoryIconRegistry.categoryColorSwatches.first())
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (editingCategory == null) strings.addCategory else strings.editCategory,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                CategoryBadge(
                    iconKey = selectedIconKey,
                    colorHex = selectedColorHex,
                    size = 44.dp,
                    isSelected = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (editingCategory == null) {
                    SegmentedTabControl(
                        items = listOf(
                            TransactionType.EXPENSE to strings.expenses,
                            TransactionType.INCOME to strings.income
                        ),
                        selected = selectedType,
                        onSelect = { selectedType = it },
                        activeColorFor = { type ->
                            if (type == TransactionType.EXPENSE) semantic.expense else semantic.income
                        },
                        testTagPrefix = "cat_editor_type"
                    )
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text(strings.categoryNameLabel) },
                    placeholder = { Text(strings.categoryNamePlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = semantic.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_name_input")
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.colorSwatchLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = semantic.mutedText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CategoryIconRegistry.categoryColorSwatches.forEach { swatch ->
                            val isSelected = swatch == selectedColorHex
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { selectedColorHex = swatch },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(swatch))
                                        .border(
                                            width = if (isSelected) 2.5.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = strings.selectedLabel,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.iconOrEmojiLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = semantic.mutedText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ModeChip(
                                label = strings.iconsTab,
                                selected = !useEmojiTab,
                                onClick = { useEmojiTab = false }
                            )
                            ModeChip(
                                label = strings.emojiTab,
                                selected = useEmojiTab,
                                onClick = { useEmojiTab = true }
                            )
                        }
                    }

                    if (!useEmojiTab) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryIconRegistry.materialIcons.forEach { option ->
                                val isSelected = selectedIconKey == option.key
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) Color(selectedColorHex).copy(alpha = 0.22f)
                                            else semantic.elevatedSurface
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) Color(selectedColorHex) else semantic.cardBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedIconKey = option.key },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = option.vector,
                                        contentDescription = option.label,
                                        tint = if (isSelected) Color(selectedColorHex) else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = customEmojiText,
                            onValueChange = { input ->
                                val trimmed = input.trim().take(4)
                                customEmojiText = trimmed
                                if (trimmed.isNotEmpty()) {
                                    selectedIconKey = CategoryIconRegistry.emojiKey(trimmed)
                                }
                            },
                            placeholder = { Text(strings.emojiPlaceholder) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CategoryIconRegistry.quickEmojis.forEach { emoji ->
                                val key = CategoryIconRegistry.emojiKey(emoji)
                                val isSelected = selectedIconKey == key
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) Color(selectedColorHex).copy(alpha = 0.22f)
                                            else semantic.elevatedSurface
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) Color(selectedColorHex) else semantic.cardBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable {
                                            customEmojiText = emoji
                                            selectedIconKey = key
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isNotEmpty()) {
                        onSave(
                            CategoryEntity(
                                id = editingCategory?.id ?: 0L,
                                name = trimmed,
                                type = selectedType.value,
                                iconKey = selectedIconKey,
                                colorHex = selectedColorHex,
                                sortOrder = editingCategory?.sortOrder ?: 99,
                                isDefault = if (editingCategory != null && trimmed == editingCategory.name) {
                                    editingCategory.isDefault
                                } else {
                                    false
                                }
                            )
                        )
                    }
                },
                enabled = name.trim().isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_category_button")
            ) {
                Text(
                    text = strings.save,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val semantic = TakaFlowTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else semantic.elevatedSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else semantic.cardBorder
        )
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.primary else semantic.mutedText
            )
        }
    }
}

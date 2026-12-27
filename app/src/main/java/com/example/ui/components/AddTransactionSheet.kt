package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PaymentMethod
import com.example.data.PersonSummary
import com.example.data.TransactionType
import com.example.ui.EntryFormRequest
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionSheet(
    request: EntryFormRequest,
    existingPeople: List<PersonSummary>,
    onDismiss: () -> Unit,
    onSave: (
        existingTransactionId: Long?,
        personName: String,
        personPhone: String,
        type: TransactionType,
        amount: Double,
        dateMillis: Long,
        method: PaymentMethod,
        note: String,
        dueDateMillis: Long?
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val editing = request.editingTransaction
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val semantic = LedgerTheme.colors

    var type by remember(request) { mutableStateOf(editing?.type ?: request.initialType) }
    var name by remember(request) { mutableStateOf(editing?.personName ?: request.prefillName) }
    var phone by remember(request) { mutableStateOf(editing?.personPhone ?: request.prefillPhone) }
    var amountText by remember(request) {
        mutableStateOf(editing?.amount?.let { BengaliFormatter.formatPlainAmountInput(it) }.orEmpty())
    }
    var dateMillis by remember(request) {
        mutableLongStateOf(editing?.dateMillis ?: System.currentTimeMillis())
    }
    var method by remember(request) { mutableStateOf(editing?.method ?: PaymentMethod.CASH) }
    var note by remember(request) { mutableStateOf(editing?.note.orEmpty()) }
    var dueDateMillis by remember(request) { mutableStateOf(editing?.dueDateMillis) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDueDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val matchedPerson = remember(name, existingPeople) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) null
        else existingPeople.firstOrNull { it.name.equals(trimmed, ignoreCase = true) }
    }

    val suggestedPeople = remember(name, existingPeople) {
        val q = name.trim()
        if (existingPeople.isEmpty()) emptyList()
        else if (q.isEmpty()) existingPeople.take(6)
        else existingPeople.filter {
            it.name.contains(q, ignoreCase = true) && !it.name.equals(q, ignoreCase = true)
        }.take(6)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editing != null) "লেনদেন সম্পাদনা" else "নতুন লেনদেন লিখুন",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            // 1. Transaction Type Selector (দেওয়া / ফেরত পাওয়া / নেওয়া)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "লেনদেনের ধরন",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransactionType.entries.forEach { option ->
                        val selected = type == option
                        val (activeBg, activeFg) = when (option) {
                            TransactionType.GIVEN -> semantic.given to Color.White
                            TransactionType.RETURNED -> semantic.returned to Color.White
                            TransactionType.BORROWED -> semantic.payable to Color.White
                        }
                        Surface(
                            onClick = { type = option },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) activeBg else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("entry_type_${option.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp)) {
                                Text(
                                    text = option.labelBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) activeFg else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 2. Person Name + Existing Person Suggestions
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text("ব্যক্তির নাম *") },
                    placeholder = { Text("যেমন: করিম মিয়া") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_name_input")
                )

                if (suggestedPeople.isNotEmpty() && editing == null) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(suggestedPeople, key = { it.id }) { person ->
                            AssistChip(
                                onClick = {
                                    name = person.name
                                    if (phone.isBlank() && person.phone.isNotBlank()) {
                                        phone = person.phone
                                    }
                                    nameError = null
                                },
                                label = {
                                    val hint = if (person.balance > 0.004) {
                                        "${person.name} (${BengaliFormatter.formatTaka(person.balance)})"
                                    } else person.name
                                    Text(hint, style = MaterialTheme.typography.labelSmall)
                                },
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                }
            }

            // 3. Mobile Number (optional)
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("মোবাইল নম্বর (ঐচ্ছিক)") },
                placeholder = { Text("017XXXXXXXX") },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("entry_phone_input")
            )

            // 4. Amount + "Fill Full Due" Quick Chip
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        amountError = null
                    },
                    label = { Text("টাকার পরিমাণ (৳) *") },
                    placeholder = { Text("৫,০০০") },
                    prefix = {
                        Text(
                            "৳ ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    isError = amountError != null,
                    supportingText = amountError?.let { msg -> { Text(msg) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_amount_input")
                )

                val fillDue = matchedPerson?.balance?.takeIf { it > 0.004 }
                    ?: request.prefillRemainingDue?.takeIf { it > 0.004 }

                if (type == TransactionType.RETURNED && fillDue != null && editing == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "বর্তমান বাকি: ${BengaliFormatter.formatTaka(fillDue)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.given,
                            fontWeight = FontWeight.SemiBold
                        )
                        AssistChip(
                            onClick = {
                                amountText = BengaliFormatter.formatPlainAmountInput(fillDue)
                                amountError = null
                            },
                            label = { Text("পুরো বাকি বসান") },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            // 5. Payment Method Chips (মাধ্যম)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "মাধ্যম",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PaymentMethod.entries) { option ->
                        FilterChip(
                            selected = method == option,
                            onClick = { method = option },
                            label = { Text(option.labelBn) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }
            }

            // 6. Transaction Date & Optional Due Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerFieldCard(
                    label = "তারিখ",
                    value = BengaliFormatter.formatDateShort(dateMillis),
                    onClick = { showDatePicker = true },
                    modifier = Modifier.weight(1f)
                )
                if (type != TransactionType.RETURNED) {
                    DatePickerFieldCard(
                        label = "ফেরতের তারিখ (ঐচ্ছিক)",
                        value = dueDateMillis?.let { BengaliFormatter.formatDateShort(it) } ?: "নির্বাচন করুন",
                        isPlaceholder = dueDateMillis == null,
                        onClick = { showDueDatePicker = true },
                        onClear = if (dueDateMillis != null) {
                            { dueDateMillis = null }
                        } else null,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 7. Note / Reason
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("নোট / কারণ (ঐচ্ছিক)") },
                placeholder = { Text("যেমন: জরুরি প্রয়োজনে") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("entry_note_input")
            )

            Spacer(Modifier.height(4.dp))

            // Save Button
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val parsedAmount = BengaliFormatter.parseAmount(amountText)
                    if (trimmedName.isEmpty()) {
                        nameError = "অনুগ্রহ করে ব্যক্তির নাম লিখুন"
                        return@Button
                    }
                    if (parsedAmount == null) {
                        amountError = "সঠিক টাকার পরিমাণ লিখুন (০-এর বেশি)"
                        return@Button
                    }
                    onSave(
                        editing?.id,
                        trimmedName,
                        phone.trim(),
                        type,
                        parsedAmount,
                        dateMillis,
                        method,
                        note.trim(),
                        dueDateMillis
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("entry_save_button")
            ) {
                Text(
                    text = if (editing != null) stringResource(R.string.action_update) else stringResource(R.string.action_save),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // Delete Button when Editing Existing Transaction
            if (editing != null) {
                TextButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = semantic.overdue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("entry_delete_button")
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("এই লেনদেনটি মুছে ফেলুন")
                }
            }
        }
    }

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateMillis = it }
                    showDatePicker = false
                }) { Text("ঠিক আছে") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showDueDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = dueDateMillis ?: System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDueDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dueDateMillis = it }
                    showDueDatePicker = false
                }) { Text("ঠিক আছে") }
            },
            dismissButton = {
                TextButton(onClick = { showDueDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showDeleteConfirm && editing != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("লেনদেন মুছে ফেলবেন?") },
            text = { Text("${editing.personName}-এর ${BengaliFormatter.formatTaka(editing.amount)} টাকার এন্ট্রিটি মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editing.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.overdue)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DatePickerFieldCard(
    label: String,
    value: String,
    onClick: () -> Unit,
    isPlaceholder: Boolean = false,
    onClear: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                .clickable(onClick = onClick)
                .padding(start = 12.dp, end = if (onClear != null) 0.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Rounded.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_calendar),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (isPlaceholder) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (isPlaceholder) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            if (onClear != null) {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

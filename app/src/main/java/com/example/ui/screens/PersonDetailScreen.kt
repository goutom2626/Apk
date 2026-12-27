package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BalanceStatus
import com.example.data.PersonSummary
import com.example.data.TransactionItem
import com.example.data.TransactionType
import com.example.ui.components.PersonMonogramAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter
import com.example.util.ExportManager
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    person: PersonSummary,
    transactions: List<TransactionItem>,
    onBack: () -> Unit,
    onAddTransaction: (TransactionType) -> Unit,
    onEditTransaction: (TransactionItem) -> Unit,
    onUpdatePerson: (name: String, phone: String, note: String) -> Unit,
    onDeletePerson: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val semantic = LedgerTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val (heroBg, heroFg) = when (person.status) {
        BalanceStatus.OVERDUE -> semantic.overdueContainer to semantic.overdue
        BalanceStatus.RECEIVABLE -> semantic.givenContainer to semantic.given
        BalanceStatus.SETTLED -> semantic.settledContainer to semantic.settled
        BalanceStatus.PAYABLE -> semantic.payableContainer to semantic.payable
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = person.name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back)
                    )
                }
            },
            actions = {
                if (person.phone.isNotBlank()) {
                    IconButton(onClick = { ExportManager.openDialer(context, person.phone) }) {
                        Icon(
                            Icons.Rounded.Phone,
                            contentDescription = stringResource(R.string.cd_call_person)
                        )
                    }
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            Icons.Rounded.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_options)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("ব্যক্তির তথ্য সম্পাদনা") },
                            leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                showEditDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("ব্যক্তি মুছে ফেলুন", color = semantic.overdue) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = semantic.overdue)
                            },
                            onClick = {
                                menuExpanded = false
                                showDeleteDialog = true
                            }
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Balance Card
            item {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = heroBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, heroFg.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PersonMonogramAvatar(name = person.name, size = 54.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = person.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (person.phone.isNotBlank()) {
                                    Text(
                                        text = BengaliFormatter.toBanglaDigits(person.phone),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            StatusBadge(status = person.status, overdueDays = person.overdueDays)
                        }

                        Column {
                            Text(
                                text = when (person.status) {
                                    BalanceStatus.SETTLED -> "হিসাব পরিশোধিত"
                                    BalanceStatus.PAYABLE -> "আপনাকে দিতে হবে"
                                    BalanceStatus.OVERDUE -> "মেয়াদোত্তীর্ণ বকেয়া (পাবে)"
                                    BalanceStatus.RECEIVABLE -> "মোট বাকি (পাবে টাকা)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = heroFg
                            )
                            Text(
                                text = BengaliFormatter.formatTaka(abs(person.balance)),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold,
                                color = heroFg
                            )
                        }

                        if (person.totalGiven > 0.0) {
                            val ratio = (person.totalReturned / person.totalGiven).coerceIn(0.0, 1.0).toFloat()
                            val pct = (ratio * 100).toInt()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${BengaliFormatter.formatTaka(person.totalReturned)} / ${BengaliFormatter.formatTaka(person.totalGiven)} পরিশোধিত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${BengaliFormatter.toBanglaDigits(pct.toString())}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = heroFg
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(Color.White.copy(alpha = 0.65f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(heroFg)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            DetailStat("মোট দেওয়া", BengaliFormatter.formatTaka(person.totalGiven), semantic.given)
                            DetailStat("ফেরত দিয়েছে", BengaliFormatter.formatTaka(person.totalReturned), semantic.returned)
                            if (person.totalBorrowed > 0.0) {
                                DetailStat("মোট নেওয়া", BengaliFormatter.formatTaka(person.totalBorrowed), semantic.payable)
                            } else {
                                DetailStat(
                                    "লেনদেন",
                                    "${BengaliFormatter.toBanglaDigits(person.transactionCount.toString())}টি",
                                    MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        if (person.nearestDueDateMillis != null && person.balance > 0.004) {
                            Text(
                                text = "ফেরতের সম্ভাব্য তারিখ: ${BengaliFormatter.formatDateReadable(person.nearestDueDateMillis)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (person.isOverdue) semantic.overdue else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (person.isOverdue) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Primary Action Buttons: Partial Payment & Give More
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onAddTransaction(TransactionType.RETURNED) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = semantic.returned),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_receive_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.CallReceived, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ফেরত নিন", style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        onClick = { onAddTransaction(TransactionType.GIVEN) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = semantic.given),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("detail_give_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.CallMade, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("হাওলাত দিন", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Reminder Actions (if balance > 0)
            if (person.balance > 0.004) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { ExportManager.shareReminder(context, person) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("তাগাদা শেয়ার")
                        }
                        if (person.phone.isNotBlank()) {
                            OutlinedButton(
                                onClick = { ExportManager.openSms(context, person) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("SMS পাঠান")
                            }
                        }
                    }
                }
            }

            // Person Note
            if (person.note.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "মন্তব্য: ${person.note}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            // Transactions Section
            item {
                Text(
                    text = "সব লেনদেন (${BengaliFormatter.toBanglaDigits(transactions.size.toString())})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(transactions, key = { it.id }) { tx ->
                TransactionRowCard(
                    item = tx,
                    showPersonName = false,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }
    }

    if (showEditDialog) {
        EditPersonDialog(
            initialName = person.name,
            initialPhone = person.phone,
            initialNote = person.note,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, note ->
                onUpdatePerson(name, phone, note)
                showEditDialog = false
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("ব্যক্তি মুছে ফেলবেন?") },
            text = {
                Text("${person.name}-এর সব লেনদেনের ইতিহাস স্থায়ীভাবে মুছে যাবে। এই কাজটি ফিরিয়ে আনা যাবে না।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeletePerson()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = semantic.overdue)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailStat(label: String, value: String, color: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun EditPersonDialog(
    initialName: String,
    initialPhone: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var note by remember { mutableStateOf(initialNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ব্যক্তির তথ্য সম্পাদনা") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ব্যক্তির নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), phone.trim(), note.trim()) },
                enabled = name.isNotBlank()
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

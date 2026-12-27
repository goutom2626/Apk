package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BalanceStatus
import com.example.data.PeopleFilter
import com.example.data.PersonSummary
import com.example.ui.LedgerUiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PersonMonogramAvatar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter
import kotlin.math.abs

@Composable
fun PeopleScreen(
    uiState: LedgerUiState,
    onSearchChange: (String) -> Unit,
    onFilterChange: (PeopleFilter) -> Unit,
    onPersonClick: (Long) -> Unit,
    onReceiveClick: (PersonSummary) -> Unit,
    onAddFirstClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Header + Search + Chips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ব্যক্তির তালিকা",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "মোট ${BengaliFormatter.toBanglaDigits(uiState.allPeople.size.toString())} জন",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = uiState.peopleSearchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("নাম বা মোবাইল নম্বর খুঁজুন…") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search))
                },
                trailingIcon = {
                    if (uiState.peopleSearchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_clear_search))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("people_search_input")
            )

            val visibleFilters = buildList {
                add(PeopleFilter.ALL)
                add(PeopleFilter.DUE)
                if (uiState.overduePeople.isNotEmpty()) add(PeopleFilter.OVERDUE)
                add(PeopleFilter.SETTLED)
                if (uiState.allPeople.any { it.status == BalanceStatus.PAYABLE }) add(PeopleFilter.PAYABLE)
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(visibleFilters) { filter ->
                    val selected = uiState.peopleFilter == filter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter.labelBn, style = MaterialTheme.typography.labelMedium) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("people_filter_${filter.name.lowercase()}")
                    )
                }
            }
        }

        if (uiState.allPeople.isEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 104.dp)
            ) {
                item {
                    EmptyLedgerState(
                        title = "কোনো ব্যক্তির হিসাব এখনো নেই",
                        subtitle = "নতুন হাওলাত যোগ করলে এখানে ব্যক্তির নাম, মোট দেওয়া, ফেরত ও বাকি টাকা দেখাবে।",
                        ctaLabel = stringResource(R.string.empty_ledger_cta),
                        onCtaClick = onAddFirstClick
                    )
                }
            }
        } else if (uiState.filteredPeople.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.empty_search_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.empty_search_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredPeople, key = { it.id }) { person ->
                    PersonSummaryCard(
                        person = person,
                        onClick = { onPersonClick(person.id) },
                        onReceiveClick = { onReceiveClick(person) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PersonSummaryCard(
    person: PersonSummary,
    onClick: () -> Unit,
    onReceiveClick: () -> Unit
) {
    val semantic = LedgerTheme.colors
    val balanceColor = when (person.status) {
        BalanceStatus.OVERDUE -> semantic.overdue
        BalanceStatus.RECEIVABLE -> semantic.given
        BalanceStatus.SETTLED -> semantic.settled
        BalanceStatus.PAYABLE -> semantic.payable
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("person_card_${person.id}"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (person.isOverdue) semantic.overdue.copy(alpha = 0.35f)
                    else MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PersonMonogramAvatar(name = person.name, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (person.phone.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = BengaliFormatter.toBanglaDigits(person.phone),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    } else {
                        Text(
                            text = "${BengaliFormatter.toBanglaDigits(person.transactionCount.toString())}টি লেনদেন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                StatusBadge(status = person.status, overdueDays = person.overdueDays)
            }

            // 3-Column Ledger Strip matching user blueprint table
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LedgerMiniColumn(
                    label = "মোট দেওয়া",
                    value = BengaliFormatter.formatTaka(person.totalGiven),
                    color = MaterialTheme.colorScheme.onSurface
                )
                LedgerMiniColumn(
                    label = "ফেরত দিয়েছে",
                    value = BengaliFormatter.formatTaka(person.totalReturned),
                    color = semantic.returned,
                    horizontalAlignment = Alignment.CenterHorizontally
                )
                LedgerMiniColumn(
                    label = if (person.status == BalanceStatus.PAYABLE) "দিতে হবে" else "বাকি পাবে",
                    value = BengaliFormatter.formatTaka(abs(person.balance)),
                    color = balanceColor,
                    isBold = true,
                    horizontalAlignment = Alignment.End
                )
            }

            // Repayment Progress & Quick Partial Payment Action
            if (person.balance > 0.004) {
                val progress = if (person.totalGiven > 0.0) {
                    (person.totalReturned / person.totalGiven).coerceIn(0.0, 1.0).toFloat()
                } else 0f

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(semantic.given)
                            )
                        }
                        if (person.nearestDueDateMillis != null) {
                            Text(
                                text = "ফেরতের তারিখ: ${BengaliFormatter.formatDateShort(person.nearestDueDateMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (person.isOverdue) semantic.overdue else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = onReceiveClick,
                        shape = RoundedCornerShape(12.dp),
                        color = semantic.given,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("receive_btn_${person.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.CallReceived,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "ফেরত নিন",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerMiniColumn(
    label: String,
    value: String,
    color: Color,
    isBold: Boolean = false,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    Column(horizontalAlignment = horizontalAlignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = color,
            maxLines = 1
        )
    }
}

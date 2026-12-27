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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PersonSummary
import com.example.data.TransactionItem
import com.example.data.TransactionType
import com.example.ui.LedgerUiState
import com.example.ui.components.EmptyLedgerState
import com.example.ui.components.PersonMonogramAvatar
import com.example.ui.components.TransactionRowCard
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter
import com.example.util.ExportManager

@Composable
fun DashboardScreen(
    uiState: LedgerUiState,
    onQuickAdd: (TransactionType) -> Unit,
    onReceiveFromPerson: (PersonSummary) -> Unit,
    onOpenPerson: (Long) -> Unit,
    onEditTransaction: (TransactionItem) -> Unit,
    onSeeAllPeople: () -> Unit,
    onSeeAllHistory: () -> Unit,
    onOpenReports: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val totals = uiState.totals
    val semantic = LedgerTheme.colors

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = BengaliFormatter.formatDateReadable(System.currentTimeMillis()),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (totals.activePeopleCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = semantic.goldContainer
                    ) {
                        Text(
                            text = "${BengaliFormatter.toBanglaDigits(totals.activePeopleCount.toString())} জন বাকি",
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.goldAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Primary Hero Card: Total Receivable (মোট বকেয়া / পাবে টাকা)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF074636),
                                Color(0xFF0B5D47),
                                Color(0xFF147E60)
                            )
                        )
                    )
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.height * 0.85f,
                            center = Offset(size.width * 0.92f, size.height * 0.15f)
                        )
                        drawCircle(
                            color = Color(0xFFE0A034).copy(alpha = 0.14f),
                            radius = size.height * 0.42f,
                            center = Offset(size.width * 0.95f, size.height * 0.9f)
                        )
                    }
                    .padding(20.dp)
                    .testTag("hero_receivable_card")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.total_receivable_title),
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        if (totals.overdueCount > 0) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(Color(0xFFB92C2C).copy(alpha = 0.92f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${BengaliFormatter.toBanglaDigits(totals.overdueCount.toString())} মেয়াদোত্তীর্ণ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = BengaliFormatter.formatTaka(totals.totalReceivable),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(14.dp))
                    // Repayment progress indicator bar
                    val ratio = if (totals.totalGiven > 0.0) {
                        (totals.totalReturned / totals.totalGiven).coerceIn(0.0, 1.0).toFloat()
                    } else 0f
                    val pct = (ratio * 100).toInt()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "আদায়ের হার",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "${BengaliFormatter.toBanglaDigits(pct.toString())}% ফেরত এসেছে",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFDF99),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(7.dp)
                                .clip(RoundedCornerShape(100.dp))
                                .background(Color(0xFFF2BE6B))
                        )
                    }
                }
            }
        }

        // Two Companion Summary Cards (Total Given & Total Returned)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    title = stringResource(R.string.total_given_title),
                    amount = BengaliFormatter.formatTaka(totals.totalGiven),
                    icon = Icons.AutoMirrored.Rounded.CallMade,
                    accentColor = semantic.given,
                    containerColor = semantic.givenContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("card_total_given")
                )
                SummaryStatCard(
                    title = stringResource(R.string.total_returned_title),
                    amount = BengaliFormatter.formatTaka(totals.totalReturned),
                    icon = Icons.AutoMirrored.Rounded.CallReceived,
                    accentColor = semantic.returned,
                    containerColor = semantic.returnedContainer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("card_total_returned")
                )
            }
        }

        // Optional Payable Strip (if user also logged 'নেওয়া' exceeding given)
        if (totals.totalPayable > 0.004) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = semantic.payableContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.AccountBalanceWallet,
                                contentDescription = null,
                                tint = semantic.payable,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.total_payable_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = semantic.payable,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = BengaliFormatter.formatTaka(totals.totalPayable),
                            style = MaterialTheme.typography.titleMedium,
                            color = semantic.payable,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.quick_actions_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = stringResource(R.string.action_give_loan),
                        icon = Icons.AutoMirrored.Rounded.CallMade,
                        tint = semantic.given,
                        bg = semantic.givenContainer,
                        onClick = { onQuickAdd(TransactionType.GIVEN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_give")
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_receive_payment),
                        icon = Icons.AutoMirrored.Rounded.CallReceived,
                        tint = semantic.returned,
                        bg = semantic.returnedContainer,
                        onClick = { onQuickAdd(TransactionType.RETURNED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_receive")
                    )
                    QuickActionTile(
                        label = "নেওয়া",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        tint = semantic.payable,
                        bg = semantic.payableContainer,
                        onClick = { onQuickAdd(TransactionType.BORROWED) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_borrow")
                    )
                    QuickActionTile(
                        label = stringResource(R.string.action_view_reports),
                        icon = Icons.Rounded.Assessment,
                        tint = semantic.goldAccent,
                        bg = semantic.goldContainer,
                        onClick = onOpenReports,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_reports")
                    )
                }
            }
        }

        // Empty State when no transactions exist yet
        if (uiState.allTransactions.isEmpty()) {
            item {
                EmptyLedgerState(
                    title = stringResource(R.string.empty_ledger_title),
                    subtitle = stringResource(R.string.empty_ledger_subtitle),
                    ctaLabel = stringResource(R.string.empty_ledger_cta),
                    onCtaClick = { onQuickAdd(TransactionType.GIVEN) }
                )
            }
        } else {
            // Overdue Alerts Section (তাগাদা নোট)
            if (uiState.overduePeople.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = stringResource(R.string.overdue_section_title),
                        actionLabel = stringResource(R.string.see_all),
                        onAction = onSeeAllPeople
                    )
                }
                items(uiState.overduePeople.take(3), key = { "overdue_${it.id}" }) { person ->
                    OverdueAlertCard(
                        person = person,
                        onCardClick = { onOpenPerson(person.id) },
                        onRemind = { ExportManager.shareReminder(context, person) },
                        onReceive = { onReceiveFromPerson(person) }
                    )
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = stringResource(R.string.recent_transactions_title),
                    actionLabel = stringResource(R.string.see_all),
                    onAction = onSeeAllHistory
                )
            }
            items(uiState.recentTransactions, key = { "recent_${it.id}" }) { tx ->
                TransactionRowCard(
                    item = tx,
                    showPersonName = true,
                    onClick = { onEditTransaction(tx) }
                )
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    title: String,
    amount: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clip(RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.SemiBold
        )
        TextButton(
            onClick = onAction,
            contentPadding = ButtonDefaults.TextButtonContentPadding
        ) {
            Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun OverdueAlertCard(
    person: PersonSummary,
    onCardClick: () -> Unit,
    onRemind: () -> Unit,
    onReceive: () -> Unit
) {
    val semantic = LedgerTheme.colors
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(18.dp),
        color = semantic.overdueContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, semantic.overdue.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PersonMonogramAvatar(name = person.name, size = 40.dp)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ফেরতের তারিখ ${BengaliFormatter.toBanglaDigits(person.overdueDays.toString())} দিন পার হয়েছে",
                        style = MaterialTheme.typography.labelSmall,
                        color = semantic.overdue,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = BengaliFormatter.formatTaka(person.balance),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = semantic.overdue
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = onRemind,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = semantic.overdue,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_send_reminder),
                            style = MaterialTheme.typography.labelMedium,
                            color = semantic.overdue,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    onClick = onReceive,
                    shape = RoundedCornerShape(10.dp),
                    color = semantic.given,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.CallReceived,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_receive_payment),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BalanceStatus
import com.example.data.TransactionItem
import com.example.data.TransactionType
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter
import kotlin.math.abs

@Composable
fun StatusBadge(
    status: BalanceStatus,
    overdueDays: Int = 0,
    modifier: Modifier = Modifier
) {
    val semantic = LedgerTheme.colors
    val (bg, fg, icon) = when (status) {
        BalanceStatus.OVERDUE -> Triple(semantic.overdueContainer, semantic.overdue, Icons.Rounded.ErrorOutline)
        BalanceStatus.RECEIVABLE -> Triple(semantic.givenContainer, semantic.given, Icons.Rounded.Schedule)
        BalanceStatus.SETTLED -> Triple(semantic.settledContainer, semantic.settled, Icons.Rounded.CheckCircle)
        BalanceStatus.PAYABLE -> Triple(semantic.payableContainer, semantic.payable, Icons.AutoMirrored.Rounded.ArrowBack)
    }
    val text = if (status == BalanceStatus.OVERDUE && overdueDays > 0) {
        "${status.labelBn} • ${BengaliFormatter.toBanglaDigits(overdueDays.toString())} দিন"
    } else {
        status.labelBn
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(100.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun PersonMonogramAvatar(
    name: String,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val palette = listOf(
        Color(0xFF0B5D47) to Color(0xFFD9F0E6),
        Color(0xFF0E6A85) to Color(0xFFD8EEF5),
        Color(0xFF9C5E08) to Color(0xFFFCECD1),
        Color(0xFF8E3B23) to Color(0xFFF8E3DC),
        Color(0xFF3E4C8F) to Color(0xFFE3E7FA)
    )
    val idx = abs(name.trim().hashCode()) % palette.size
    val (fg, bg) = palette[idx]

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.14f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = BengaliFormatter.getInitials(name),
            style = if (size >= 52.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun TransactionTypeBadgeIcon(
    type: TransactionType,
    modifier: Modifier = Modifier
) {
    val semantic = LedgerTheme.colors
    val (bg, fg, icon) = when (type) {
        TransactionType.GIVEN -> Triple(semantic.givenContainer, semantic.given, Icons.AutoMirrored.Rounded.CallMade)
        TransactionType.RETURNED -> Triple(semantic.returnedContainer, semantic.returned, Icons.AutoMirrored.Rounded.CallReceived)
        TransactionType.BORROWED -> Triple(semantic.payableContainer, semantic.payable, Icons.Rounded.AccountBalanceWallet)
    }
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = type.labelBn,
            tint = fg,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun TransactionRowCard(
    item: TransactionItem,
    showPersonName: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LedgerTheme.colors
    val (amountColor, prefix) = when (item.type) {
        TransactionType.GIVEN -> semantic.given to "−"
        TransactionType.RETURNED -> semantic.returned to "+"
        TransactionType.BORROWED -> semantic.payable to "+"
    }

    val isOverdue = item.type == TransactionType.GIVEN &&
        item.dueDateMillis != null &&
        item.dueDateMillis < BengaliFormatter.startOfDayMillis()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("transaction_row_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransactionTypeBadgeIcon(type = item.type)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (showPersonName) item.personName else item.type.labelBn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (showPersonName) "${item.type.shortLabelBn} • ${item.method.labelBn}" else item.method.labelBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = BengaliFormatter.formatDateShort(item.dateMillis),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (item.note.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = item.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$prefix ${BengaliFormatter.formatTaka(item.amount)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = amountColor,
                    maxLines = 1
                )
                if (item.dueDateMillis != null && item.type == TransactionType.GIVEN) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "ফেরত: ${BengaliFormatter.formatDateShort(item.dueDateMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) semantic.overdue else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyLedgerState(
    title: String,
    subtitle: String,
    ctaLabel: String? = null,
    onCtaClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_ledger_1798385413054)
    } else {
        null
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 260.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
        ) {
            AsyncImage(
                model = R.drawable.img_empty_ledger_1798385413054,
                contentDescription = stringResource(R.string.cd_empty_ledger),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )
        if (ctaLabel != null && onCtaClick != null) {
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onCtaClick,
                shape = RoundedCornerShape(14.dp),
                contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_state_cta_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(ctaLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

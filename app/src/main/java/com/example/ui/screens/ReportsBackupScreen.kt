package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BalanceStatus
import com.example.ui.LedgerUiState
import com.example.ui.theme.LedgerTheme
import com.example.util.BengaliFormatter
import com.example.util.ExportManager
import kotlin.math.abs

@Composable
fun ReportsBackupScreen(
    uiState: LedgerUiState,
    onExportPdf: () -> Unit,
    onExportCsv: () -> Unit,
    onExportBackup: () -> Unit,
    onRestoreBackupClick: () -> Unit,
    onOpenPerson: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LedgerTheme.colors
    val totals = uiState.totals

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "রিপোর্ট ও ব্যাকআপ",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "সারসংক্ষেপ টেবিল, PDF/Excel এক্সপোর্ট ও ব্যাকআপ সংরক্ষণ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Exact Summary Table matching the user's blueprint example!
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("summary_report_table")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ব্যক্তিভিত্তিক হিসাবের টেবিল",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${BengaliFormatter.toBanglaDigits(uiState.allPeople.size.toString())} জন",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val scrollState = rememberScrollState()
                    Column(modifier = Modifier.horizontalScroll(scrollState)) {
                        // Header Row
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableHeaderCell("নাম", 128.dp, TextAlign.Start)
                            TableHeaderCell("মোট দেওয়া", 86.dp, TextAlign.End)
                            TableHeaderCell("ফেরত দিয়েছে", 86.dp, TextAlign.End)
                            TableHeaderCell("বাকি পাবে", 86.dp, TextAlign.End)
                            TableHeaderCell("অবস্থা", 88.dp, TextAlign.Center)
                        }

                        if (uiState.allPeople.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .width(474.dp)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "এখনো কোনো হিসাব যোগ করা হয়নি।",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            uiState.allPeople.forEachIndexed { idx, person ->
                                val rowBg = if (idx % 2 == 1) {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                                val statusColor = when (person.status) {
                                    BalanceStatus.OVERDUE -> semantic.overdue
                                    BalanceStatus.RECEIVABLE -> semantic.given
                                    BalanceStatus.SETTLED -> semantic.settled
                                    BalanceStatus.PAYABLE -> semantic.payable
                                }
                                Row(
                                    modifier = Modifier
                                        .background(rowBg)
                                        .clickable { onOpenPerson(person.id) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableBodyCell(person.name, 128.dp, TextAlign.Start, MaterialTheme.colorScheme.onSurface, true)
                                    TableBodyCell(BengaliFormatter.formatTaka(person.totalGiven, false), 86.dp, TextAlign.End, MaterialTheme.colorScheme.onSurface)
                                    TableBodyCell(BengaliFormatter.formatTaka(person.totalReturned, false), 86.dp, TextAlign.End, semantic.returned)
                                    TableBodyCell(BengaliFormatter.formatTaka(abs(person.balance), false), 86.dp, TextAlign.End, statusColor, true)
                                    TableBodyCell(person.status.labelBn, 88.dp, TextAlign.Center, statusColor, true)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }

                        // Totals Footer Row
                        Row(
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TableBodyCell("মোট", 128.dp, TextAlign.Start, MaterialTheme.colorScheme.onPrimaryContainer, true)
                            TableBodyCell(BengaliFormatter.formatTaka(totals.totalGiven, false), 86.dp, TextAlign.End, MaterialTheme.colorScheme.onPrimaryContainer, true)
                            TableBodyCell(BengaliFormatter.formatTaka(totals.totalReturned, false), 86.dp, TextAlign.End, MaterialTheme.colorScheme.onPrimaryContainer, true)
                            TableBodyCell(BengaliFormatter.formatTaka(totals.totalReceivable, false), 86.dp, TextAlign.End, MaterialTheme.colorScheme.onPrimaryContainer, true)
                            TableBodyCell("বকেয়া", 88.dp, TextAlign.Center, MaterialTheme.colorScheme.onPrimaryContainer, true)
                        }
                    }
                }
            }
        }

        // Export Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "রিপোর্ট এক্সপোর্ট ও শেয়ার",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                ExportActionCard(
                    title = "PDF রিপোর্ট তৈরি ও শেয়ার",
                    subtitle = "প্রিন্ট বা হোয়াটসঅ্যাপে পাঠানোর উপযোগী বাংলা PDF",
                    icon = Icons.Rounded.PictureAsPdf,
                    iconTint = semantic.overdue,
                    iconBg = semantic.overdueContainer,
                    onClick = onExportPdf,
                    testTag = "export_pdf_button"
                )
                ExportActionCard(
                    title = "Excel / CSV এক্সপোর্ট",
                    subtitle = "Google Sheets বা Excel-এ খোলার জন্য সম্পূর্ণ হিসাব",
                    icon = Icons.Rounded.TableChart,
                    iconTint = semantic.given,
                    iconBg = semantic.givenContainer,
                    onClick = onExportCsv,
                    testTag = "export_csv_button"
                )
                ExportActionCard(
                    title = "টেক্সট রিপোর্ট শেয়ার",
                    subtitle = "এক ক্লিকে সংক্ষিপ্ত হিসাব মেসেজ হিসেবে পাঠান",
                    icon = Icons.Rounded.Share,
                    iconTint = semantic.returned,
                    iconBg = semantic.returnedContainer,
                    onClick = { ExportManager.shareTextReport(context, totals, uiState.allPeople) },
                    testTag = "export_text_button"
                )
            }
        }

        // Backup & Restore Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ডেটা ব্যাকআপ ও রিস্টোর",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                ExportActionCard(
                    title = "ব্যাকআপ ফাইল সংরক্ষণ (JSON)",
                    subtitle = "ফোন বদলানোর আগে ফাইলটি Google Drive বা ফাইলে রাখুন",
                    icon = Icons.Rounded.CloudUpload,
                    iconTint = semantic.goldAccent,
                    iconBg = semantic.goldContainer,
                    onClick = onExportBackup,
                    testTag = "export_backup_button"
                )
                ExportActionCard(
                    title = "ব্যাকআপ থেকে রিস্টোর",
                    subtitle = "আগের সংরক্ষিত .json ব্যাকআপ ফাইল ফিরিয়ে আনুন",
                    icon = Icons.Rounded.Restore,
                    iconTint = MaterialTheme.colorScheme.primary,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onRestoreBackupClick,
                    testTag = "restore_backup_button"
                )
            }
        }

        // Honest Local Storage Notice
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.local_storage_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, width: androidx.compose.ui.unit.Dp, align: TextAlign) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = align,
        maxLines = 1,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun TableBodyCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    align: TextAlign,
    color: Color,
    bold: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        textAlign = align,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.width(width)
    )
}

@Composable
private fun ExportActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                Icons.Rounded.Description,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.DashboardTotals
import com.example.data.PersonEntity
import com.example.data.PersonSummary
import com.example.data.TransactionEntity
import com.example.data.TransactionItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

data class BackupPayload(
    val people: List<PersonEntity>,
    val transactions: List<TransactionEntity>
)

object ExportManager {

    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun shareTextReport(context: Context, totals: DashboardTotals, summaries: List<PersonSummary>) {
        val dateStr = BengaliFormatter.formatDateReadable(System.currentTimeMillis())
        val text = buildString {
            appendLine("📒 হাওলাত হিসাব রিপোর্ট")
            appendLine("তারিখ: $dateStr")
            appendLine("━━━━━━━━━━━━━━")
            appendLine("মোট হাওলাত দেওয়া: ${BengaliFormatter.formatTaka(totals.totalGiven)}")
            appendLine("মোট ফেরত এসেছে: ${BengaliFormatter.formatTaka(totals.totalReturned)}")
            appendLine("মোট বকেয়া (পাবে): ${BengaliFormatter.formatTaka(totals.totalReceivable)}")
            if (totals.totalPayable > 0.0) {
                appendLine("মোট দিতে হবে: ${BengaliFormatter.formatTaka(totals.totalPayable)}")
            }
            appendLine("━━━━━━━━━━━━━━")
            if (summaries.isEmpty()) {
                appendLine("কোনো হিসাব পাওয়া যায়নি।")
            } else {
                for (p in summaries) {
                    val statusTag = when (p.status) {
                        com.example.data.BalanceStatus.OVERDUE -> "মেয়াদোত্তীর্ণ (${BengaliFormatter.toBanglaDigits(p.overdueDays.toString())} দিন)"
                        com.example.data.BalanceStatus.RECEIVABLE -> "পাবে"
                        com.example.data.BalanceStatus.SETTLED -> "পরিশোধিত"
                        com.example.data.BalanceStatus.PAYABLE -> "দিতে হবে"
                    }
                    appendLine("• ${p.name} — দেওয়া: ${BengaliFormatter.formatTaka(p.totalGiven)}, ফেরত: ${BengaliFormatter.formatTaka(p.totalReturned)}, বাকি: ${BengaliFormatter.formatTaka(kotlin.math.abs(p.balance))} ($statusTag)")
                }
            }
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "রিপোর্ট শেয়ার করুন"))
    }

    fun buildReminderMessage(person: PersonSummary): String {
        val amountStr = BengaliFormatter.formatTaka(person.balance)
        val duePart = if (person.nearestDueDateMillis != null) {
            " ফেরতের নির্ধারিত তারিখ ছিল ${BengaliFormatter.formatDateReadable(person.nearestDueDateMillis)}।"
        } else {
            ""
        }
        return "আসসালামু আলাইকুম ${person.name}, আপনার কাছে আমার $amountStr হাওলাত পাওনা আছে।$duePart সুবিধামতো পরিশোধ করলে কৃতজ্ঞ থাকব। ধন্যবাদ।"
    }

    fun shareReminder(context: Context, person: PersonSummary) {
        val msg = buildReminderMessage(person)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, msg)
        }
        context.startActivity(Intent.createChooser(intent, "তাগাদা বার্তা পাঠান"))
    }

    fun openDialer(context: Context, phone: String) {
        if (phone.isBlank()) return
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone.trim())}"))
        context.startActivity(intent)
    }

    fun openSms(context: Context, person: PersonSummary) {
        if (person.phone.isBlank()) {
            shareReminder(context, person)
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(person.phone.trim())}")).apply {
            putExtra("sms_body", buildReminderMessage(person))
        }
        context.startActivity(intent)
    }

    fun exportCsv(
        context: Context,
        summaries: List<PersonSummary>,
        transactions: List<TransactionItem>
    ) {
        val file = File(exportsDir(context), "haolat_hisab_report.csv")
        val csv = buildString {
            // UTF-8 BOM for proper Bengali display in Excel / Google Sheets
            append('\uFEFF')
            appendLine("নাম,মোবাইল,মোট দেওয়া,ফেরত দিয়েছে,মোট নেওয়া,বাকি পাবে,অবস্থা")
            for (p in summaries) {
                appendLine(
                    listOf(
                        csvEscape(p.name),
                        csvEscape(p.phone),
                        csvEscape(BengaliFormatter.formatPlainAmountInput(p.totalGiven)),
                        csvEscape(BengaliFormatter.formatPlainAmountInput(p.totalReturned)),
                        csvEscape(BengaliFormatter.formatPlainAmountInput(p.totalBorrowed)),
                        csvEscape(BengaliFormatter.formatPlainAmountInput(p.balance)),
                        csvEscape(p.status.labelBn)
                    ).joinToString(",")
                )
            }
            appendLine()
            appendLine("তারিখ,ব্যক্তি,ধরন,টাকা,মাধ্যম,নোট,ফেরতের তারিখ")
            for (t in transactions) {
                appendLine(
                    listOf(
                        csvEscape(BengaliFormatter.formatDateShort(t.dateMillis)),
                        csvEscape(t.personName),
                        csvEscape(t.type.labelBn),
                        csvEscape(BengaliFormatter.formatPlainAmountInput(t.amount)),
                        csvEscape(t.method.labelBn),
                        csvEscape(t.note),
                        csvEscape(t.dueDateMillis?.let { BengaliFormatter.formatDateShort(it) } ?: "")
                    ).joinToString(",")
                )
            }
        }
        file.writeText(csv, Charsets.UTF_8)
        shareFile(context, file, "text/csv", "Excel / CSV রিপোর্ট শেয়ার করুন")
    }

    fun exportPdf(
        context: Context,
        totals: DashboardTotals,
        summaries: List<PersonSummary>
    ) {
        val file = File(exportsDir(context), "haolat_hisab_report.pdf")
        val document = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 36f

        val bengaliTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.noto_sans_bengali) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val boldTypeface: Typeface = try {
            ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }

        val headerBgPaint = Paint().apply { color = Color.rgb(11, 93, 71) }
        val cardBgPaint = Paint().apply { color = Color.rgb(227, 243, 236) }
        val stripePaint = Paint().apply { color = Color.rgb(246, 248, 245) }
        val linePaint = Paint().apply {
            color = Color.rgb(212, 223, 217)
            strokeWidth = 1f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = boldTypeface
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(210, 238, 227)
            textSize = 11f
            typeface = bengaliTypeface
        }
        val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(65, 84, 76)
            textSize = 10f
            typeface = bengaliTypeface
        }
        val valuePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 93, 71)
            textSize = 14f
            typeface = boldTypeface
        }
        val tableHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 10.5f
            typeface = boldTypeface
        }
        val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(26, 38, 33)
            textSize = 10f
            typeface = bengaliTypeface
        }
        val cellBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(11, 93, 71)
            textSize = 10.5f
            typeface = boldTypeface
        }

        val colX = floatArrayOf(margin + 8f, margin + 175f, margin + 265f, margin + 355f, margin + 445f)
        val tableWidth = pageWidth - margin * 2

        fun drawHeader(canvas: Canvas, pageNum: Int): Float {
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), 88f, headerBgPaint)
            canvas.drawText("হাওলাত হিসাব — সারসংক্ষেপ রিপোর্ট", margin, 40f, titlePaint)
            val dateText = "তৈরির তারিখ: ${BengaliFormatter.formatDateReadable(System.currentTimeMillis())}   •   পৃষ্ঠা ${BengaliFormatter.toBanglaDigits(pageNum.toString())}"
            canvas.drawText(dateText, margin, 64f, subtitlePaint)

            // Summary strip
            val stripTop = 104f
            val cardW = (tableWidth - 16f) / 3f
            val cards = listOf(
                "মোট হাওলাত দেওয়া" to BengaliFormatter.formatTaka(totals.totalGiven),
                "মোট ফেরত এসেছে" to BengaliFormatter.formatTaka(totals.totalReturned),
                "মোট বকেয়া (পাবে)" to BengaliFormatter.formatTaka(totals.totalReceivable)
            )
            cards.forEachIndexed { idx, (label, value) ->
                val left = margin + idx * (cardW + 8f)
                canvas.drawRoundRect(left, stripTop, left + cardW, stripTop + 52f, 8f, 8f, cardBgPaint)
                canvas.drawText(label, left + 10f, stripTop + 20f, labelPaint)
                canvas.drawText(value, left + 10f, stripTop + 40f, valuePaint)
            }

            // Table header
            val thTop = stripTop + 70f
            canvas.drawRect(margin, thTop, margin + tableWidth, thTop + 28f, headerBgPaint)
            canvas.drawText("নাম", colX[0], thTop + 18f, tableHeaderPaint)
            canvas.drawText("মোট দেওয়া", colX[1], thTop + 18f, tableHeaderPaint)
            canvas.drawText("ফেরত দিয়েছে", colX[2], thTop + 18f, tableHeaderPaint)
            canvas.drawText("বাকি পাবে", colX[3], thTop + 18f, tableHeaderPaint)
            canvas.drawText("অবস্থা", colX[4], thTop + 18f, tableHeaderPaint)
            return thTop + 28f
        }

        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
        var page = document.startPage(pageInfo)
        var y = drawHeader(page.canvas, pageNum)

        summaries.forEachIndexed { index, person ->
            if (y > pageHeight - 80f) {
                document.finishPage(page)
                pageNum++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                page = document.startPage(pageInfo)
                y = drawHeader(page.canvas, pageNum)
            }
            if (index % 2 == 1) {
                page.canvas.drawRect(margin, y, margin + tableWidth, y + 26f, stripePaint)
            }
            val displayName = if (person.name.length > 22) person.name.take(21) + "…" else person.name
            page.canvas.drawText(displayName, colX[0], y + 17f, cellPaint)
            page.canvas.drawText(BengaliFormatter.formatTaka(person.totalGiven, false), colX[1], y + 17f, cellPaint)
            page.canvas.drawText(BengaliFormatter.formatTaka(person.totalReturned, false), colX[2], y + 17f, cellPaint)
            page.canvas.drawText(BengaliFormatter.formatTaka(person.balance, false), colX[3], y + 17f, cellBoldPaint)
            page.canvas.drawText(person.status.labelBn, colX[4], y + 17f, cellPaint)
            page.canvas.drawLine(margin, y + 26f, margin + tableWidth, y + 26f, linePaint)
            y += 26f
        }

        // Total row
        if (y > pageHeight - 60f) {
            document.finishPage(page)
            pageNum++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            page = document.startPage(pageInfo)
            y = drawHeader(page.canvas, pageNum)
        }
        page.canvas.drawRect(margin, y, margin + tableWidth, y + 28f, cardBgPaint)
        page.canvas.drawText("মোট", colX[0], y + 18f, cellBoldPaint)
        page.canvas.drawText(BengaliFormatter.formatTaka(totals.totalGiven, false), colX[1], y + 18f, cellBoldPaint)
        page.canvas.drawText(BengaliFormatter.formatTaka(totals.totalReturned, false), colX[2], y + 18f, cellBoldPaint)
        page.canvas.drawText(BengaliFormatter.formatTaka(totals.totalReceivable, false), colX[3], y + 18f, cellBoldPaint)
        page.canvas.drawText("বকেয়া", colX[4], y + 18f, cellBoldPaint)

        document.finishPage(page)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        document.close()

        shareFile(context, file, "application/pdf", "PDF রিপোর্ট শেয়ার করুন")
    }

    fun exportJsonBackup(
        context: Context,
        people: List<PersonEntity>,
        transactions: List<TransactionEntity>
    ) {
        val root = JSONObject().apply {
            put("app", "haolat_hisab")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("people", JSONArray().apply {
                for (p in people) {
                    put(
                        JSONObject().apply {
                            put("id", p.id)
                            put("name", p.name)
                            put("normalizedName", p.normalizedName)
                            put("phone", p.phone)
                            put("note", p.note)
                            put("createdAt", p.createdAt)
                        }
                    )
                }
            })
            put("transactions", JSONArray().apply {
                for (t in transactions) {
                    put(
                        JSONObject().apply {
                            put("id", t.id)
                            put("personId", t.personId)
                            put("type", t.type)
                            put("amount", t.amount)
                            put("dateMillis", t.dateMillis)
                            put("method", t.method)
                            put("note", t.note)
                            if (t.dueDateMillis != null) put("dueDateMillis", t.dueDateMillis)
                            put("createdAt", t.createdAt)
                        }
                    )
                }
            })
        }
        val file = File(exportsDir(context), "haolat_hisab_backup.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        shareFile(context, file, "application/json", "ব্যাকআপ ফাইল সংরক্ষণ / শেয়ার করুন")
    }

    fun parseJsonBackup(rawJson: String): BackupPayload {
        val root = JSONObject(rawJson)
        val peopleArr = root.getJSONArray("people")
        val txArr = root.getJSONArray("transactions")

        val people = buildList {
            for (i in 0 until peopleArr.length()) {
                val obj = peopleArr.getJSONObject(i)
                add(
                    PersonEntity(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        normalizedName = obj.optString("normalizedName", obj.getString("name").lowercase()),
                        phone = obj.optString("phone", ""),
                        note = obj.optString("note", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        val transactions = buildList {
            for (i in 0 until txArr.length()) {
                val obj = txArr.getJSONObject(i)
                add(
                    TransactionEntity(
                        id = obj.getLong("id"),
                        personId = obj.getLong("personId"),
                        type = obj.getString("type"),
                        amount = obj.getDouble("amount"),
                        dateMillis = obj.getLong("dateMillis"),
                        method = obj.getString("method"),
                        note = obj.optString("note", ""),
                        dueDateMillis = if (obj.has("dueDateMillis") && !obj.isNull("dueDateMillis")) obj.getLong("dueDateMillis") else null,
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        return BackupPayload(people, transactions)
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }
}

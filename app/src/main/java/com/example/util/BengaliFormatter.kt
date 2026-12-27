package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToLong

object BengaliFormatter {
    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    private val bnMonths = arrayOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    fun toBanglaDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            if (ch in '0'..'9') {
                append(banglaDigits[ch - '0'])
            } else {
                append(ch)
            }
        }
    }

    fun toEnglishDigits(input: String): String = buildString(input.length) {
        for (ch in input) {
            val idx = banglaDigits.indexOf(ch)
            if (idx >= 0) {
                append(('0' + idx))
            } else {
                append(ch)
            }
        }
    }

    fun parseAmount(input: String): Double? {
        val cleaned = toEnglishDigits(input)
            .replace(",", "")
            .replace("৳", "")
            .trim()
        if (cleaned.isEmpty()) return null
        val parsed = cleaned.toDoubleOrNull() ?: return null
        return if (parsed.isFinite() && parsed > 0.0) parsed else null
    }

    fun formatPlainAmountInput(amount: Double): String {
        val rounded = amount.roundToLong()
        return if (abs(amount - rounded) < 0.005) {
            rounded.toString()
        } else {
            String.format(Locale.US, "%.2f", amount)
        }
    }

    /** Formats BDT with South Asian lakh/crore grouping (e.g., ৳ ১,২০,০০০) in Bangla numerals. */
    fun formatTaka(amount: Double, includeSymbol: Boolean = true): String {
        val isNegative = amount < -0.004
        val absVal = abs(amount)
        val hasFraction = abs(absVal - floor(absVal)) > 0.005 && abs(absVal - kotlin.math.ceil(absVal)) > 0.005
        val formattedNumber = if (hasFraction) {
            val whole = absVal.toLong()
            val frac = ((absVal - whole) * 100.0).roundToLong().toString().padStart(2, '0')
            "${groupSouthAsian(whole)}.$frac"
        } else {
            groupSouthAsian(absVal.roundToLong())
        }
        val bn = toBanglaDigits(formattedNumber)
        val sign = if (isNegative) "−" else ""
        return if (includeSymbol) "$sign৳ $bn" else "$sign$bn"
    }

    private fun groupSouthAsian(number: Long): String {
        val s = number.toString()
        if (s.length <= 3) return s
        val lastThree = s.substring(s.length - 3)
        val remaining = s.substring(0, s.length - 3)
        val groupedRemaining = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$groupedRemaining,$lastThree"
    }

    fun formatDateShort(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        return toBanglaDigits(sdf.format(Date(millis)))
    }

    fun formatDateReadable(millis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val day = toBanglaDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
        val month = bnMonths[cal.get(Calendar.MONTH)]
        val year = toBanglaDigits(cal.get(Calendar.YEAR).toString())
        return "$day $month $year"
    }

    fun startOfDayMillis(millis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun daysBetweenStartOfDays(earlierMillis: Long, laterMillis: Long): Int {
        val diff = startOfDayMillis(laterMillis) - startOfDayMillis(earlierMillis)
        return (diff / 86_400_000L).toInt()
    }

    fun getInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(1)
            else -> "${parts[0].take(1)}${parts[1].take(1)}"
        }
    }
}

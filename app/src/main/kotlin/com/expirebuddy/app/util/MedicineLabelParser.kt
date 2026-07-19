package com.expirebuddy.app.util

import java.time.LocalDate
import java.time.YearMonth
import java.util.Locale

/**
 * Heuristics for reading medicine-label text captured via OCR. Pure functions so the tricky
 * format handling (date styles, pack sizes) can be unit tested without Android.
 *
 * Numeric day/month dates are treated as dd/mm/yyyy, matching Indian label conventions.
 */
object MedicineLabelParser {

    data class QuantityMatch(val count: String, val unit: String?)

    private val expiryKeyword = Regex("(?i)(exp\\.?|expiry|expires|use\\s+by|best\\s+before)")
    private val mfgKeyword = Regex("(?i)(mfg\\.?|mfd\\.?|manufactur\\w*)")

    private val isoDate = Regex("\\b(20\\d{2})[-/.](\\d{1,2})[-/.](\\d{1,2})\\b")
    private val dmyDate = Regex("\\b(\\d{1,2})[-/.](\\d{1,2})[-/.](20\\d{2})\\b")
    private val monDdYyyy = Regex("\\b([A-Za-z]{3,9})\\.?\\s+(\\d{1,2}),?\\s+(20\\d{2})\\b")
    private val monthYear = Regex("\\b(\\d{1,2})[-/.](20\\d{2})\\b")
    private val monthNameYear = Regex("\\b([A-Za-z]{3,9})\\.?\\s+(20\\d{2})\\b")

    private val quantityPattern =
        Regex("(?i)\\b(\\d{1,4})\\s*(tablets?|tabs?|capsules?|caps?|pills?|sachets?|units?|'s)")
    private val multiplierPattern = Regex("(?i)[x×]\\s*(\\d{1,4})\\b")

    private val nameSkipKeywords = listOf(
        "exp", "expiry", "expires", "batch", "lot", "mfg", "mfd", "manufactured",
        "ingredients", "dosage", "warning", "tablets", "capsules",
    )

    /** Picks the line most likely to be the medicine name: letter-rich and free of label jargon. */
    fun extractName(lines: List<String>): String? =
        lines
            .filter { line ->
                val lower = line.lowercase(Locale.ROOT)
                nameSkipKeywords.none { lower.contains(it) } &&
                    line.any { it.isLetter() } &&
                    line.length in 3..60
            }
            .maxByOrNull { line -> line.count { it.isLetter() } }

    /** Month-only expiry dates ("08/2027") resolve to the end of the month. */
    fun extractExpiryDate(lines: List<String>): String? =
        extractDateNear(lines, expiryKeyword, endOfMonth = true)

    /** Month-only mfg dates resolve to the first of the month. */
    fun extractMfgDate(lines: List<String>): String? =
        extractDateNear(lines, mfgKeyword, endOfMonth = false)

    fun extractQuantity(lines: List<String>): QuantityMatch? {
        for (line in lines) {
            quantityPattern.find(line)?.let { m ->
                return QuantityMatch(m.groupValues[1], normalizeUnit(m.groupValues[2]))
            }
        }
        for (line in lines) {
            multiplierPattern.find(line)?.let { m ->
                return QuantityMatch(m.groupValues[1], null)
            }
        }
        return null
    }

    private fun extractDateNear(lines: List<String>, keyword: Regex, endOfMonth: Boolean): String? {
        // Prefer a date after the keyword on the same line (handles "MFG 01/2025 EXP 01/2027"),
        // then any date on a keyword line, then any date at all — the guided scanner points at a
        // single line, so a bare date under the right step is still meaningful.
        for (line in lines) {
            val match = keyword.find(line) ?: continue
            extractDate(line.substring(match.range.last + 1), endOfMonth)?.let { return it }
            extractDate(line, endOfMonth)?.let { return it }
        }
        return lines.firstNotNullOfOrNull { extractDate(it, endOfMonth) }
    }

    fun extractDate(text: String, endOfMonth: Boolean): String? {
        val normalized = text.replace(",", " ")
        isoDate.find(normalized)?.groupValues?.let { g ->
            toYmd(g[1].toInt(), g[2].toInt(), g[3].toInt())?.let { return it }
        }
        dmyDate.find(normalized)?.groupValues?.let { g ->
            toYmd(g[3].toInt(), g[2].toInt(), g[1].toInt())?.let { return it }
        }
        monDdYyyy.find(normalized)?.groupValues?.let { g ->
            parseMonth(g[1])?.let { month ->
                toYmd(g[3].toInt(), month, g[2].toInt())?.let { return it }
            }
        }
        monthYear.find(normalized)?.groupValues?.let { g ->
            monthOnly(g[2].toInt(), g[1].toInt(), endOfMonth)?.let { return it }
        }
        monthNameYear.find(normalized)?.groupValues?.let { g ->
            parseMonth(g[1])?.let { month ->
                monthOnly(g[2].toInt(), month, endOfMonth)?.let { return it }
            }
        }
        return null
    }

    private fun normalizeUnit(raw: String): String? = when {
        raw.startsWith("tab", ignoreCase = true) -> "tablets"
        raw.startsWith("cap", ignoreCase = true) -> "capsules"
        raw.startsWith("pill", ignoreCase = true) -> "pills"
        raw.startsWith("sach", ignoreCase = true) -> "sachets"
        else -> null
    }

    private fun parseMonth(value: String): Int? {
        return when (value.take(3).lowercase(Locale.ROOT)) {
            "jan" -> 1
            "feb" -> 2
            "mar" -> 3
            "apr" -> 4
            "may" -> 5
            "jun" -> 6
            "jul" -> 7
            "aug" -> 8
            "sep" -> 9
            "oct" -> 10
            "nov" -> 11
            "dec" -> 12
            else -> null
        }
    }

    private fun toYmd(year: Int, month: Int, day: Int): String? =
        runCatching { LocalDate.of(year, month, day).toString() }.getOrNull()

    private fun monthOnly(year: Int, month: Int, endOfMonth: Boolean): String? =
        runCatching {
            val ym = YearMonth.of(year, month)
            (if (endOfMonth) ym.atEndOfMonth() else ym.atDay(1)).toString()
        }.getOrNull()
}

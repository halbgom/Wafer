package com.example.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SalaryCycle(
    val cycleIndex: Int, // 0 for current, -1 for last month, -2 for 2 months ago, etc.
    val startDateMs: Long,
    val endDateMs: Long,
    val labelAr: String,
    val labelEn: String,
    val label: String = labelAr,
    val cycleKey: String, // e.g. "2026-07-27"
    val payday: Int
) {
    fun getLabel(lang: String): String {
        return when (lang) {
            "ar" -> labelAr
            "en" -> labelEn
            else -> label
        }
    }
}

object SalaryCycleUtils {

    /**
     * Calculates start and end timestamps for a salary cycle given the payday of month (1-31), cycle offset, and language.
     * @param payday Day of month when salary is received (default: 27)
     * @param offsetMonths 0 for active current cycle, -1 for previous cycle, -2 for 2 cycles ago, etc.
     * @param nowMs Base reference timestamp (defaults to current system time)
     * @param lang Language code: "ar", "en", "fr", "es" (defaults to "ar")
     */
    fun getSalaryCycle(
        payday: Int = 27,
        offsetMonths: Int = 0,
        nowMs: Long = System.currentTimeMillis(),
        lang: String = "ar"
    ): SalaryCycle {
        val validPayday = payday.coerceIn(1, 31)

        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
        }

        val currentDay = cal.get(Calendar.DAY_OF_MONTH)
        val currentMonth = cal.get(Calendar.MONTH)
        val currentYear = cal.get(Calendar.YEAR)

        // Determine cycle base month and year
        var startMonth = currentMonth
        var startYear = currentYear

        if (currentDay < validPayday) {
            startMonth -= 1
            if (startMonth < 0) {
                startMonth = 11
                startYear -= 1
            }
        }

        // Apply offsetMonths
        if (offsetMonths != 0) {
            val offsetCal = Calendar.getInstance().apply {
                set(Calendar.YEAR, startYear)
                set(Calendar.MONTH, startMonth)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, offsetMonths)
            }
            startYear = offsetCal.get(Calendar.YEAR)
            startMonth = offsetCal.get(Calendar.MONTH)
        }

        // Start Cal: startYear, startMonth, payday 00:00:00
        val startCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, startYear)
            set(Calendar.MONTH, startMonth)
            val maxDaysInMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
            val actualStartPayday = validPayday.coerceAtMost(maxDaysInMonth)
            set(Calendar.DAY_OF_MONTH, actualStartPayday)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // End Cal: startYear, startMonth + 1, payday - 1 day 23:59:59
        val endCal = Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, startYear)
            set(Calendar.MONTH, startMonth)
            add(Calendar.MONTH, 1)
            val maxDaysInNextMonth = getActualMaximum(Calendar.DAY_OF_MONTH)
            val actualEndPayday = validPayday.coerceAtMost(maxDaysInNextMonth)
            set(Calendar.DAY_OF_MONTH, actualEndPayday)
            add(Calendar.DAY_OF_MONTH, -1) // 1 day before next payday
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val startDateMs = startCal.timeInMillis
        val endDateMs = endCal.timeInMillis

        val locale = Locale(lang)
        val dateFormatPattern = if (lang == "ar") "d MMMM" else "d MMM"
        val sdfLang = SimpleDateFormat(dateFormatPattern, locale)
        val yearSdfLang = SimpleDateFormat("yyyy", locale)

        val startStrLang = sdfLang.format(Date(startDateMs))
        val endStrLang = sdfLang.format(Date(endDateMs))
        val yearStrLang = yearSdfLang.format(Date(startDateMs))

        // Arabic formats for labelAr fallback
        val arSdf = SimpleDateFormat("d MMMM", Locale("ar"))
        val arYearSdf = SimpleDateFormat("yyyy", Locale("ar"))
        val startStrAr = arSdf.format(Date(startDateMs))
        val endStrAr = arSdf.format(Date(endDateMs))
        val yearStrAr = arYearSdf.format(Date(startDateMs))

        // English formats for labelEn fallback
        val enSdf = SimpleDateFormat("d MMM", Locale.ENGLISH)
        val enYearSdf = SimpleDateFormat("yyyy", Locale.ENGLISH)
        val startStrEn = enSdf.format(Date(startDateMs))
        val endStrEn = enSdf.format(Date(endDateMs))
        val yearStrEn = enYearSdf.format(Date(startDateMs))

        val labelAr = when (offsetMonths) {
            0 -> "الدورة الحالية ($startStrAr - $endStrAr $yearStrAr)"
            -1 -> "الدورة السابقة ($startStrAr - $endStrAr $yearStrAr)"
            else -> "دورة ($startStrAr - $endStrAr $yearStrAr)"
        }

        val labelEn = when (offsetMonths) {
            0 -> "Current Cycle ($startStrEn - $endStrEn ($yearStrEn))"
            -1 -> "Previous Cycle ($startStrEn - $endStrEn ($yearStrEn))"
            else -> "Cycle ($startStrEn - $endStrEn ($yearStrEn))"
        }

        val labelLang = when (lang) {
            "ar" -> labelAr
            "en" -> labelEn
            "fr" -> when (offsetMonths) {
                0 -> "Cycle actuel ($startStrLang - $endStrLang ($yearStrLang))"
                -1 -> "Cycle précédent ($startStrLang - $endStrLang ($yearStrLang))"
                else -> "Cycle ($startStrLang - $endStrLang ($yearStrLang))"
            }
            "es" -> when (offsetMonths) {
                0 -> "Ciclo actual ($startStrLang - $endStrLang ($yearStrLang))"
                -1 -> "Ciclo anterior ($startStrLang - $endStrLang ($yearStrLang))"
                else -> "Ciclo ($startStrLang - $endStrLang ($yearStrLang))"
            }
            else -> when (offsetMonths) {
                0 -> "Current Cycle ($startStrLang - $endStrLang ($yearStrLang))"
                -1 -> "Previous Cycle ($startStrLang - $endStrLang ($yearStrLang))"
                else -> "Cycle ($startStrLang - $endStrLang ($yearStrLang))"
            }
        }

        val keySdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cycleKey = keySdf.format(Date(startDateMs))

        return SalaryCycle(
            cycleIndex = offsetMonths,
            startDateMs = startDateMs,
            endDateMs = endDateMs,
            labelAr = labelAr,
            labelEn = labelEn,
            label = labelLang,
            cycleKey = cycleKey,
            payday = validPayday
        )
    }

    /**
     * Get a list of past N cycles for archive selection dropdown
     */
    fun getAvailableCycles(payday: Int = 27, count: Int = 12, lang: String = "ar"): List<SalaryCycle> {
        return (0 downTo -(count - 1)).map { offset ->
            getSalaryCycle(payday = payday, offsetMonths = offset, lang = lang)
        }
    }

    /**
     * Calculate remaining days until current cycle ends
     */
    fun getRemainingDaysInCycle(cycle: SalaryCycle, nowMs: Long = System.currentTimeMillis()): Int {
        if (nowMs > cycle.endDateMs) return 1
        val diffMs = cycle.endDateMs - nowMs
        val days = (diffMs / (1000 * 60 * 60 * 24)).toInt() + 1
        return days.coerceAtLeast(1)
    }
}

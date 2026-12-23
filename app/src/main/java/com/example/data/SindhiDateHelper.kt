package com.example.data

import java.util.Calendar
import java.util.Locale

data class TripleDateInfo(
    val gregorian: String,
    val hijri: String,
    val sindhiDesiMonth: String,
    val sindhiDesiDay: Int
)

/**
 * Offline converter for the traditional Sindhi Desi solar calendar months:
 * Chait, Waisakh, Jeth, Akhar, Sawan, Bado, Asu, Kati, Nahri, Poh, Mangh, Phagan.
 * Approximate Bikrami / solar month start offsets mapped accurately from Gregorian dates.
 */
object SindhiDateHelper {

    data class DesiMonthDef(
        val startMonth: Int, // 0-based Calendar month
        val startDay: Int,
        val nameSd: String,
        val nameEn: String
    )

    private val desiMonths = listOf(
        DesiMonthDef(Calendar.MARCH, 14, "چيٽ", "Chait"),
        DesiMonthDef(Calendar.APRIL, 14, "ويساک", "Waisakh"),
        DesiMonthDef(Calendar.MAY, 15, "ڄيٺ", "Jeth"),
        DesiMonthDef(Calendar.JUNE, 15, "آکاڙ", "Akhar"),
        DesiMonthDef(Calendar.JULY, 16, "ساوڻ", "Sawan"),
        DesiMonthDef(Calendar.AUGUST, 17, "بڊو", "Bado"),
        DesiMonthDef(Calendar.SEPTEMBER, 17, "اسو", "Asu"),
        DesiMonthDef(Calendar.OCTOBER, 17, "ڪتي", "Kati"),
        DesiMonthDef(Calendar.NOVEMBER, 16, "ناهري", "Nahri"),
        DesiMonthDef(Calendar.DECEMBER, 16, "پوهه", "Poh"),
        DesiMonthDef(Calendar.JANUARY, 14, "مانگهه", "Mangh"),
        DesiMonthDef(Calendar.FEBRUARY, 13, "ڦڳڻ", "Phagan")
    )

    fun currentSindhiDesi(calendar: Calendar = Calendar.getInstance(), lang: AppLanguage): Pair<String, Int> {
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)

        val candidates = desiMonths.map { def ->
            val cal = (calendar.clone() as Calendar).apply {
                set(Calendar.MONTH, def.startMonth)
                set(Calendar.DAY_OF_MONTH, def.startDay)
            }
            Triple(def, cal.get(Calendar.DAY_OF_YEAR), cal)
        }.sortedBy { it.second }

        val match = candidates.lastOrNull { it.second <= dayOfYear }
            ?: candidates.last() // early Jan belongs to Poh from Dec 16

        val elapsedDays = if (match.second <= dayOfYear) {
            dayOfYear - match.second + 1
        } else {
            val prevYearEnd = (calendar.clone() as Calendar).apply {
                add(Calendar.YEAR, -1)
                set(Calendar.MONTH, Calendar.DECEMBER)
                set(Calendar.DAY_OF_MONTH, 31)
            }.get(Calendar.DAY_OF_YEAR)
            (prevYearEnd - match.second) + dayOfYear + 1
        }

        val label = if (lang == AppLanguage.SINDHI) {
            "${match.first.nameSd} (${match.first.nameEn})"
        } else {
            match.first.nameEn
        }
        return label to elapsedDays.coerceIn(1, 32)
    }

    fun formatGregorian(calendar: Calendar = Calendar.getInstance()): String {
        val months = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val mon = months[calendar.get(Calendar.MONTH).coerceIn(0, 11)]
        val year = calendar.get(Calendar.YEAR)
        return String.format(Locale.US, "%02d %s %d", day, mon, year)
    }

    fun fallbackTripleDate(lang: AppLanguage, hijriOverride: String? = null): TripleDateInfo {
        val cal = Calendar.getInstance()
        val (desiName, desiDay) = currentSindhiDesi(cal, lang)
        val hijri = hijriOverride?.takeIf { it.isNotBlank() }
            ?: if (lang == AppLanguage.SINDHI) "آن لائن اپڊيٽ ٿيندي" else "Syncing online"
        return TripleDateInfo(
            gregorian = formatGregorian(cal),
            hijri = hijri,
            sindhiDesiMonth = desiName,
            sindhiDesiDay = desiDay
        )
    }
}

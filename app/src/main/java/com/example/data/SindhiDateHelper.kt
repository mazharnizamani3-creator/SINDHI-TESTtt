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
            ?: computeHijriDate(cal, lang).formatted
        return TripleDateInfo(
            gregorian = formatGregorian(cal),
            hijri = hijri,
            sindhiDesiMonth = desiName,
            sindhiDesiDay = desiDay
        )
    }

    data class HijriDateInfo(
        val day: Int,
        val monthIndex: Int, // 1..12
        val monthNameEn: String,
        val monthNameSd: String,
        val year: Int
    ) {
        val formatted: String
            get() = "$day $monthNameEn $year AH"
    }

    data class CalendarDayCell(
        val gregorianYear: Int,
        val gregorianMonth: Int, // 0-based Calendar month
        val gregorianDay: Int,
        val hijriDay: Int,
        val hijriMonthNameEn: String,
        val hijriMonthNameSd: String,
        val hijriYear: Int,
        val sindhiDay: Int,
        val sindhiMonthSd: String,
        val sindhiMonthEn: String,
        val isToday: Boolean
    )

    private val hijriMonthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Thani", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val hijriMonthsSd = listOf(
        "محرم", "صفر", "ربيع الاول", "ربيع الثاني",
        "جمادي الاول", "جمادي الثاني", "رجب", "شعبان",
        "رمضان", "شوال", "ذوالقعد", "ذوالحج"
    )

    val allSindhiMonthsSd: List<String> = listOf(
        "چيٽ", "ويساک", "جيٺ", "آکاڙ", "سانوڻ", "بڊو",
        "اسو", "ڪتي", "ناهري", "پوه", "مانگهه", "ڦڳڻ"
    )

    fun gregorianMonthLabel(year: Int, monthZeroBased: Int): String {
        val names = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
        )
        return "${names[monthZeroBased.coerceIn(0, 11)]} $year"
    }

    /**
     * Offline Gregorian -> Hijri conversion using java.time.chrono.HijrahDate on API 26+
     * and the Kuwaiti tabular algorithm fallback on API 24-25.
     */
    fun computeHijriDate(calendar: Calendar, lang: AppLanguage = AppLanguage.ENGLISH): HijriDateInfo {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            return runCatching {
                val localDate = java.time.LocalDate.of(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                    calendar.get(Calendar.DAY_OF_MONTH)
                )
                val h = java.time.chrono.HijrahDate.from(localDate)
                val hDay = h.get(java.time.temporal.ChronoField.DAY_OF_MONTH)
                val hMonth = h.get(java.time.temporal.ChronoField.MONTH_OF_YEAR).coerceIn(1, 12)
                val hYear = h.get(java.time.temporal.ChronoField.YEAR)
                HijriDateInfo(
                    day = hDay,
                    monthIndex = hMonth,
                    monthNameEn = hijriMonthsEn[hMonth - 1],
                    monthNameSd = hijriMonthsSd[hMonth - 1],
                    year = hYear
                )
            }.getOrElse { computeTabularHijri(calendar) }
        }
        return computeTabularHijri(calendar)
    }

    private fun computeTabularHijri(calendar: Calendar): HijriDateInfo {
        val y = calendar.get(Calendar.YEAR)
        val m = calendar.get(Calendar.MONTH) + 1
        val d = calendar.get(Calendar.DAY_OF_MONTH)
        val a = (14 - m) / 12
        val yy = y + 4800 - a
        val mm = m + 12 * a - 3
        val jd = d + (153 * mm + 2) / 5 + 365 * yy + yy / 4 - yy / 100 + yy / 400 - 32045
        val l0 = jd - 1948440 + 10632
        val n = (l0 - 1) / 10631
        val l1 = l0 - 10631 * n + 354
        val j = ((10985 - l1) / 5316) * ((50 * l1) / 17719) + (l1 / 5670) * ((43 * l1) / 15238)
        val l2 = l1 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = ((24 * l2) / 709).coerceIn(1, 12)
        val hd = (l2 - (709 * hm) / 24).coerceIn(1, 30)
        val hy = 30 * n + j - 30
        return HijriDateInfo(
            day = hd,
            monthIndex = hm,
            monthNameEn = hijriMonthsEn[hm - 1],
            monthNameSd = hijriMonthsSd[hm - 1],
            year = hy
        )
    }

    fun currentSindhiMonthPair(calendar: Calendar): Pair<DesiMonthDef, Int> {
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val candidates = desiMonths.map { def ->
            val cal = (calendar.clone() as Calendar).apply {
                set(Calendar.MONTH, def.startMonth)
                set(Calendar.DAY_OF_MONTH, def.startDay)
            }
            Triple(def, cal.get(Calendar.DAY_OF_YEAR), cal)
        }.sortedBy { it.second }

        val match = candidates.lastOrNull { it.second <= dayOfYear }
            ?: candidates.last()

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
        return match.first to elapsedDays.coerceIn(1, 32)
    }

    /**
     * Returns leading blank offset (0 = Sunday .. 6 = Saturday) and list of triple-date cells for the month.
     */
    fun buildMonthGrid(year: Int, monthZeroBased: Int): Pair<Int, List<CalendarDayCell>> {
        val today = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, 1)
        }
        val leadingEmpty = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val cells = buildList {
            for (day in 1..maxDay) {
                cal.set(year, monthZeroBased, day)
                val h = computeHijriDate(cal)
                val (sDef, sDay) = currentSindhiMonthPair(cal)
                val isToday = year == today.get(Calendar.YEAR) &&
                    monthZeroBased == today.get(Calendar.MONTH) &&
                    day == today.get(Calendar.DAY_OF_MONTH)
                add(
                    CalendarDayCell(
                        gregorianYear = year,
                        gregorianMonth = monthZeroBased,
                        gregorianDay = day,
                        hijriDay = h.day,
                        hijriMonthNameEn = h.monthNameEn,
                        hijriMonthNameSd = h.monthNameSd,
                        hijriYear = h.year,
                        sindhiDay = sDay,
                        sindhiMonthSd = sDef.nameSd,
                        sindhiMonthEn = sDef.nameEn,
                        isToday = isToday
                    )
                )
            }
        }
        return leadingEmpty to cells
    }
}

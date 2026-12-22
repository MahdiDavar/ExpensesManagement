package com.mahdidavar.expensesmanagement.core.common.date


import java.time.LocalDate

data class PersianWeekRange(
    val startDateNum: Int,
    val endDateNum: Int
)

object PersianWeekUtils {
    private const val PERSIAN_EPOCH = 1948320L
    private const val UNIX_EPOCH_JULIAN_DAY = 2440588L

    // دریافت بازه هفته جاری از شنبه تا جمعه
    fun currentWeekRange(
        currentDateNum: Int
    ): PersianWeekRange {
        val year = currentDateNum / 10000
        val month = (currentDateNum / 100) % 100
        val day = currentDateNum % 100

        require(year > 0 && month in 1..12 && day >= 1) {
            "Invalid Persian date: $currentDateNum"
        }
        val currentJulianDay = toJulianDay(
            year = year,
            month = month,
            day = day
        )

        // تبدیل به تاریخ میلادی فقط برای تشخیص روز هفته
        val gregorianDate = LocalDate.ofEpochDay(
            currentJulianDay - UNIX_EPOCH_JULIAN_DAY
        )

        // Java: Monday = 1 ... Sunday = 7
        // Saturday = 0 روز گذشته از شروع هفته
        val daySinceSaturday =
            (gregorianDate.dayOfWeek.value + 1) % 7

        val startJulianDay =
            currentJulianDay - daySinceSaturday

        val endJulianDay =
            startJulianDay + 6

        return PersianWeekRange(
            startDateNum = fromJulianDay(startJulianDay),
            endDateNum = fromJulianDay(endJulianDay)
        )
    }

    // تبدیل تاریخ شمسی به Julian Day
    private fun toJulianDay(
        year: Int,
        month: Int,
        day: Int
    ): Long {
        val dayBeforeYear =
            365L * (year - 1) + Math.floorDiv(
                8L * year + 21L,
                33L
            )
        val dayBeforeMonth = when {
            month <= 6 ->
                (month - 1) * 31L

            else ->
                186L + (month - 7) * 30L
        }
        return PERSIAN_EPOCH +
                dayBeforeYear +
                dayBeforeMonth +
                day - 1
    }

    // تبدیل Julian Day به تاریخ شمسی عددی
    private fun fromJulianDay(
        julianDay: Long
    ): Int {
        val dauSinceEpoch =
            julianDay - PERSIAN_EPOCH

        val year = (
                1L + Math.floorDiv(
                    33L * dauSinceEpoch + 3L,
                    12053L
                )
                ).toInt()

        val firstDayOfYear =
            365L * (year - 1) +
                    Math.floorDiv(
                        8L * year + 21L,
                        33L
                    )

        val dayOfYear =
            (dauSinceEpoch - firstDayOfYear).toInt()

        val monthIndex = if (dayOfYear < 216) {
            dayOfYear / 31
        } else {
            (dayOfYear - 6) / 30
        }

        val firstDayOfMonth = if (monthIndex < 6) {
            monthIndex * 31
        } else {
            186 + (monthIndex - 6) * 30
        }

        val month = monthIndex + 1

        val day = dayOfYear - firstDayOfMonth + 1

        return year * 10000 + month * 100 + day

    }
}
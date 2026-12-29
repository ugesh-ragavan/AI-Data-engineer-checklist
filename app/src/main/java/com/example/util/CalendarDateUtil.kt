package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Timezone-safe local calendar day helpers compatible across Android API 24–37.
 * Each epochDay corresponds to yyyy-MM-dd in the user's local timezone.
 */
object CalendarDateUtil {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun todayEpochDay(): Long {
        val cal = Calendar.getInstance()
        return calendarToLocalEpochDay(cal)
    }

    fun calendarToLocalEpochDay(cal: Calendar): Long {
        val millis = cal.timeInMillis
        val offset = cal.timeZone.getOffset(millis)
        return Math.floorDiv(millis + offset, MILLIS_PER_DAY)
    }

    private fun epochDayToCalendar(epochDay: Long): Calendar {
        val utcMillis = epochDay * MILLIS_PER_DAY
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return Calendar.getInstance().apply {
            clear()
            set(
                utcCal.get(Calendar.YEAR),
                utcCal.get(Calendar.MONTH),
                utcCal.get(Calendar.DAY_OF_MONTH),
                12,
                0,
                0
            )
        }
    }

    fun formatWeekdayShort(epochDay: Long): String =
        SimpleDateFormat("EEE", Locale.getDefault())
            .format(Date(epochDayToCalendar(epochDay).timeInMillis))
            .uppercase(Locale.getDefault())

    fun dayOfMonth(epochDay: Long): Int =
        epochDayToCalendar(epochDay).get(Calendar.DAY_OF_MONTH)

    fun formatMonthYear(epochDay: Long): String =
        SimpleDateFormat("MMMM yyyy", Locale.getDefault())
            .format(Date(epochDayToCalendar(epochDay).timeInMillis))
            .uppercase(Locale.getDefault())

    fun formatMonthDay(epochDay: Long): String =
        SimpleDateFormat("MMM d", Locale.getDefault())
            .format(Date(epochDayToCalendar(epochDay).timeInMillis))

    fun formatFullDate(epochDay: Long): String =
        SimpleDateFormat("EEE, MMM d", Locale.getDefault())
            .format(Date(epochDayToCalendar(epochDay).timeInMillis))

    fun formatWindowRangeLabel(days: List<Long>): String {
        if (days.isEmpty()) return formatMonthYear(todayEpochDay())
        val first = epochDayToCalendar(days.first())
        val last = epochDayToCalendar(days.last())
        val sameMonth = first.get(Calendar.MONTH) == last.get(Calendar.MONTH) &&
            first.get(Calendar.YEAR) == last.get(Calendar.YEAR)
        return if (sameMonth) {
            formatMonthYear(days.first())
        } else {
            val startFmt = SimpleDateFormat("MMM", Locale.getDefault()).format(first.time)
            val endFmt = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(last.time)
            "$startFmt – $endFmt".uppercase(Locale.getDefault())
        }
    }

    /**
     * Computes consecutive real-calendar streak from the set of active epochDays.
     * - Active today: counts backwards continuously from today (today + consecutive prior days).
     * - Not active today, active yesterday: streak stays alive until end of today (doesn't add +1 until today has activity).
     * - Neither today nor yesterday active: streak resets to 0.
     */
    fun computeStreak(activeDays: Set<Long>, today: Long = todayEpochDay()): Int {
        val anchor = when {
            today in activeDays -> today
            (today - 1L) in activeDays -> today - 1L
            else -> return 0
        }
        var count = 0
        var cursor = anchor
        while (cursor in activeDays) {
            count++
            cursor--
        }
        return count
    }
}

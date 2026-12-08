package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class CalendarDayCell(
    val dateKey: String?,
    val dayOfMonth: Int?
)

data class StreakStats(
    val currentStreak: Int,
    val longestStreak: Int,
    val totalDays: Int
)

object DateStreakUtils {
    private val keyPattern = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

    fun isValidDateKey(key: String): Boolean = keyPattern.matches(key)

    fun todayKey(): String = formatCalendar(Calendar.getInstance())

    fun formatCalendar(cal: Calendar): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatDisplayDate(dateKey: String): String {
        val cal = parseKey(dateKey) ?: return dateKey
        val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.US)
        return sdf.format(cal.time)
    }

    fun formatTodayHeader(): String {
        val sdf = SimpleDateFormat("EEEE, MMMM d", Locale.US)
        return sdf.format(Calendar.getInstance().time)
    }

    fun formatMonthYear(year: Int, monthZeroBased: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.US)
        return sdf.format(cal.time)
    }

    fun currentYearMonth(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun shiftMonth(year: Int, monthZeroBased: Int, delta: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    fun buildMonthCells(year: Int, monthZeroBased: Int): List<CalendarDayCell> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY // 0 = Sun
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val cells = mutableListOf<CalendarDayCell>()
        repeat(firstDayOfWeek) {
            cells.add(CalendarDayCell(null, null))
        }
        for (day in 1..maxDay) {
            cal.set(Calendar.DAY_OF_MONTH, day)
            cells.add(CalendarDayCell(formatCalendar(cal), day))
        }
        while (cells.size % 7 != 0) {
            cells.add(CalendarDayCell(null, null))
        }
        return cells
    }

    fun lastSevenDays(): List<Pair<String, String>> {
        val dayFmt = SimpleDateFormat("EEEEE", Locale.US)
        val result = mutableListOf<Pair<String, String>>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        repeat(7) {
            result.add(formatCalendar(cal) to dayFmt.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return result
    }

    fun calculateStreaks(dateKeys: Set<String>): StreakStats {
        if (dateKeys.isEmpty()) return StreakStats(0, 0, 0)

        val sortedValid = dateKeys.filter { isValidDateKey(it) }.sorted()
        if (sortedValid.isEmpty()) return StreakStats(0, 0, 0)

        // Current streak: count backwards from today (or yesterday if today not logged yet)
        val cursor = Calendar.getInstance()
        var currentStreak = 0
        if (!dateKeys.contains(formatCalendar(cursor))) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dateKeys.contains(formatCalendar(cursor))) {
            currentStreak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Longest streak across all distinct dates
        var longest = 1
        var run = 1
        for (i in 1 until sortedValid.size) {
            val prev = parseKey(sortedValid[i - 1])
            val curr = parseKey(sortedValid[i])
            if (prev != null && curr != null) {
                prev.add(Calendar.DAY_OF_YEAR, 1)
                if (formatCalendar(prev) == formatCalendar(curr)) {
                    run++
                    if (run > longest) longest = run
                } else {
                    run = 1
                }
            }
        }
        return StreakStats(
            currentStreak = currentStreak,
            longestStreak = maxOf(longest, currentStreak),
            totalDays = sortedValid.size
        )
    }

    private fun parseKey(dateKey: String): Calendar? {
        if (!isValidDateKey(dateKey)) return null
        return try {
            val parts = dateKey.split("-")
            Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[0].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }
}

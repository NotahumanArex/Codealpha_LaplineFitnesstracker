package com.arex.lapline.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayLabelFormat = SimpleDateFormat("EEE", Locale.getDefault())

    fun todayStr(date: Date = Date()): String = isoFormat.format(date)

    fun dayLabel(date: Date): String = dayLabelFormat.format(date)

    /** Returns the last 7 calendar days, oldest first, today last. */
    fun last7Days(): List<Date> {
        val days = mutableListOf<Date>()
        val cal = Calendar.getInstance()
        for (i in 6 downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            days.add(c.time)
        }
        return days
    }

    /** yyyy-MM-dd string for "today minus [daysAgo] days" — used for the Firestore range query. */
    fun dateNDaysAgo(daysAgo: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return isoFormat.format(cal.time)
    }
}

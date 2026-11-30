package com.welfare.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Helpers for displaying deadlines as "Due in 3h", "Due in 2d", or "Overdue". */
object DeadlineFormatter {
    fun shortLabel(deadlineMs: Long?, now: Long = System.currentTimeMillis()): String {
        if (deadlineMs == null) return "No deadline"
        val diff = deadlineMs - now
        if (diff <= 0) return "Overdue"
        val hours = diff / 3_600_000
        return when {
            hours < 1 -> "Due in <1h"
            hours < 24 -> "Due in ${hours}h"
            else -> "Due in ${hours / 24}d"
        }
    }

    private val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    fun absolute(ms: Long?): String = ms?.let { dateFmt.format(Date(it)) } ?: "—"
}

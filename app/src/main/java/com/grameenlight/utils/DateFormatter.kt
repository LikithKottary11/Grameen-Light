package com.grameenlight.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateFormatter {
    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    fun format(timestamp: Long): String = dateFormat.format(Date(timestamp))
}

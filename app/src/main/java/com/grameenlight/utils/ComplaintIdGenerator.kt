package com.grameenlight.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object ComplaintIdGenerator {
    fun create(): String {
        val date = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        val suffix = Random.nextInt(1000, 9999)
        return "GL-$date-$suffix"
    }
}

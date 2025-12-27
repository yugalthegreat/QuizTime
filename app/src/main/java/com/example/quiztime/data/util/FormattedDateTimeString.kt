package com.example.quiztime.data.util

// iska use hum Android only Apps ke liye karte hai..

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

fun Long.toFormattedDateTimeString(): String {
    return Instant.ofEpochMilli(this)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
}



// iska use hum KMP Apps ke liye karte hai..

//import kotlin.time.Instant
//import kotlinx.datetime.TimeZone
//import kotlinx.datetime.toLocalDateTime
//import kotlin.time.ExperimentalTime


//@OptIn(ExperimentalTime::class)
//fun Long.toFormattedDateTimeString(): String {
//
//    val instant = Instant.fromEpochMilliseconds(epochMilliseconds = this)
//    val localDateTime = instant.toLocalDateTime(timeZone = TimeZone.currentSystemDefault())
//    return "${localDateTime.date} ${localDateTime.time}"
//
//}

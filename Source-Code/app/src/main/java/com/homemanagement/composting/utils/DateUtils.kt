package com.homemanagement.composting.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val dateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.getDefault())

    private val dateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.getDefault())

    private val longDateFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.getDefault())

    fun formatDate(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(millis).atZone(zoneId).format(dateFormatter)

    fun formatDateTime(millis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String =
        Instant.ofEpochMilli(millis).atZone(zoneId).format(dateTimeFormatter)

    fun formatLongDate(
        date: LocalDate = LocalDate.now(),
        locale: Locale = Locale.getDefault()
    ): String = date.format(longDateFormatter.withLocale(locale))

    fun startOfDayMillis(
        date: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long = date.atStartOfDay(zoneId).toInstant().toEpochMilli()

    /**
     * Converts a UTC date from Material3 DatePicker (midnight UTC) into local start-of-day millis.
     */
    fun pickerUtcMillisToLocalStartOfDay(
        utcMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val date = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return startOfDayMillis(date, zoneId)
    }

    /**
     * Converts a local start-of-day millis into the UTC midnight value expected by DatePicker.
     */
    fun localStartOfDayToPickerUtcMillis(
        localMillis: Long,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val date = Instant.ofEpochMilli(localMillis).atZone(zoneId).toLocalDate()
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
}

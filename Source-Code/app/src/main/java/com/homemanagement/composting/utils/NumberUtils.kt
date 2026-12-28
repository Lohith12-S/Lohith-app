package com.homemanagement.composting.utils

import java.util.Locale

object NumberUtils {
    fun formatWeightKg(value: Double): String =
        String.format(Locale.getDefault(), "%.2f kg", value)
}

package com.homemanagement.composting.utils

/**
 * Shared input sanitization helpers used consistently across forms and ViewModels.
 */
object InputUtils {

    /**
     * Filters [input] to ASCII digits and at most one decimal point, capped at [maxLength].
     */
    fun sanitizeDecimalInput(input: String, maxLength: Int = 7): String =
        input.filter { it in '0'..'9' || it == '.' }.let { value ->
            val firstDot = value.indexOf('.')
            if (firstDot == -1) {
                value
            } else {
                value.substring(0, firstDot + 1) +
                    value.substring(firstDot + 1).filter { it != '.' }
            }
        }.take(maxLength)
}

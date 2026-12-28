package com.homemanagement.composting.model

/**
 * Lifecycle status of a logged waste entry.
 */
enum class WasteEntryStatus(val displayName: String) {
    LOGGED("Logged"),
    COMPOSTING("Composting"),
    COMPOSTED("Composted"),
    DISPOSED("Disposed"),
    ARCHIVED("Archived");

    companion object {
        fun fromStoredValue(value: String?): WasteEntryStatus =
            entries.firstOrNull { it.name == value } ?: LOGGED
    }
}

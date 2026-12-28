package com.homemanagement.composting.model

enum class SegregationCategory {
    GREENS,
    BROWNS,
    AVOID
}

data class SegregationItem(
    val name: String,
    val description: String,
    val category: SegregationCategory
)

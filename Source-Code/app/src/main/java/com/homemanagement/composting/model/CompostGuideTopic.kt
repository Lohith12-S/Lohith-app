package com.homemanagement.composting.model

/**
 * A single educational section shown on the Compost Guide screen.
 */
data class CompostGuideTopic(
    val id: String,
    val title: String,
    val summary: String,
    val tips: List<String>
)

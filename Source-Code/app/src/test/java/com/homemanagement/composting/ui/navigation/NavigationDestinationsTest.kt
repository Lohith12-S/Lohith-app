package com.homemanagement.composting.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class NavigationDestinationsTest {

    @Test
    fun `bottom navigation exposes five unique routes in order`() {
        val destinations = TopLevelDestination.entries

        assertEquals(
            listOf("home", "waste_entry", "compost_guide", "reports", "settings"),
            destinations.map { it.route }
        )
        assertEquals(destinations.size, destinations.map { it.route }.toSet().size)
    }

    @Test
    fun `fromRoute resolves every destination route`() {
        TopLevelDestination.entries.forEach { destination ->
            assertEquals(destination, TopLevelDestination.fromRoute(destination.route))
        }
    }

    @Test
    fun `fromRoute falls back to home for unknown routes`() {
        assertEquals(TopLevelDestination.HOME, TopLevelDestination.fromRoute(null))
        assertEquals(TopLevelDestination.HOME, TopLevelDestination.fromRoute("unknown"))
    }
}

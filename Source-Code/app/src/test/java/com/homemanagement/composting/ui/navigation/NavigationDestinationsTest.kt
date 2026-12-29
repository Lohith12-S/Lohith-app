package com.homemanagement.composting.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

    @Test
    fun `secondary quick access routes are unique and resolvable`() {
        val secondaryRoutes = listOf(
            Routes.SEGREGATION,
            Routes.COMPOST_SETUP,
            Routes.COMPOST_SETUP_GUIDE,
            Routes.COMPOSTING_METHODS,
            Routes.PROGRESS,
            Routes.MAINTENANCE_CHECKLIST,
            Routes.TIPS,
            Routes.WASTE_HISTORY,
            Routes.WASTE_REDUCTION,
            Routes.CHARTS,
            Routes.REMINDERS
        )

        assertEquals(secondaryRoutes.size, secondaryRoutes.toSet().size)
        secondaryRoutes.forEach { route ->
            assertTrue(!TopLevelDestination.isTopLevelRoute(route))
            assertNotNull(secondaryRouteTitleRes(route))
        }
        assertNull(secondaryRouteTitleRes("unknown"))
        assertNull(secondaryRouteTitleRes(null))
    }

    @Test
    fun `dashboard quick access routes exist in app routes`() {
        val quickAccessRoutes = listOf(
            Routes.WASTE_ENTRY,
            Routes.WASTE_HISTORY,
            Routes.SEGREGATION,
            Routes.COMPOST_SETUP_GUIDE,
            Routes.COMPOST_SETUP,
            Routes.COMPOSTING_METHODS,
            Routes.PROGRESS,
            Routes.MAINTENANCE_CHECKLIST,
            Routes.TIPS,
            Routes.WASTE_REDUCTION,
            Routes.REPORTS,
            Routes.CHARTS,
            Routes.REMINDERS,
            Routes.SETTINGS
        )

        assertEquals(14, quickAccessRoutes.toSet().size)
        assertEquals(14, quickAccessRoutes.size)
    }
}

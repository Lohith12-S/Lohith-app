package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.CompostingMethod
import com.homemanagement.composting.model.CompostingMethodsGuideBundle
import com.homemanagement.composting.model.WasteAcceptanceLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GetCompostingMethodsGuideUseCaseTest {

    @Test
    fun `methods guide covers all four required composting methods`() {
        val bundle = GetCompostingMethodsGuideUseCase()()

        assertEquals(
            CompostingMethodsGuideBundle.GUIDED_METHODS,
            bundle.guides.map { it.method }
        )
        assertEquals(4, bundle.guides.size)
    }

    @Test
    fun `every method guide includes complete educational sections`() {
        val bundle = GetCompostingMethodsGuideUseCase()()

        bundle.guides.forEach { guide ->
            assertTrue("${guide.title} title", guide.title.isNotBlank())
            assertTrue("${guide.title} tagline", guide.tagline.isNotBlank())
            assertTrue("${guide.title} description", guide.description.isNotBlank())
            assertTrue("${guide.title} spaceNeeded", guide.spaceNeeded.isNotBlank())
            assertTrue("${guide.title} effortLevel", guide.effortLevel.isNotBlank())
            assertTrue("${guide.title} scaleLabel", guide.scaleLabel.isNotBlank())
            assertTrue("${guide.title} suitableConditions", guide.suitableConditions.isNotEmpty())
            assertTrue("${guide.title} materialsNeeded", guide.materialsNeeded.isNotEmpty())
            assertTrue("${guide.title} setupSteps", guide.setupSteps.isNotEmpty())
            assertTrue("${guide.title} maintenance", guide.maintenance.isNotEmpty())
            assertTrue("${guide.title} advantages", guide.advantages.isNotEmpty())
            assertTrue("${guide.title} limitations", guide.limitations.isNotEmpty())
            assertTrue("${guide.title} suitableWaste", guide.suitableWaste.isNotEmpty())
            assertTrue("${guide.title} restrictedOrAvoidWaste", guide.restrictedOrAvoidWaste.isNotEmpty())
        }
    }

    @Test
    fun `comparison and acceptable waste matrices cover all four methods and highlight differences`() {
        val bundle = GetCompostingMethodsGuideUseCase()()
        val guided = CompostingMethodsGuideBundle.GUIDED_METHODS.toSet()

        assertTrue(bundle.comparisonRows.size >= 4)
        bundle.comparisonRows.forEach { row ->
            assertEquals(guided, row.values.keys)
            assertTrue(row.values.values.all { it.isNotBlank() })
        }

        assertTrue(bundle.acceptableWasteRows.size >= 6)
        bundle.acceptableWasteRows.forEach { row ->
            assertEquals(guided, row.ratings.keys)
            assertTrue("${row.material} explanation", row.explanation.isNotBlank())
        }

        // Verify citrus differs between microbial bin and vermicomposting
        val citrus = bundle.acceptableWasteRows.first { it.id == "citrus_onion_garlic" }
        assertEquals(WasteAcceptanceLevel.SUITABLE, citrus.ratings[CompostingMethod.COMPOST_BIN])
        assertEquals(WasteAcceptanceLevel.LIMITED, citrus.ratings[CompostingMethod.BUCKET])
        assertEquals(WasteAcceptanceLevel.AVOID, citrus.ratings[CompostingMethod.VERMICOMPOST])
        assertEquals(WasteAcceptanceLevel.SUITABLE, citrus.ratings[CompostingMethod.TERRACE])

        // Verify animal products stay AVOID across all four basic aerobic methods
        val animalProducts = bundle.acceptableWasteRows.first { it.id == "meat_fish_dairy" }
        assertTrue(animalProducts.ratings.values.all { it == WasteAcceptanceLevel.AVOID })
    }

    @Test
    fun `method guides never guarantee a fixed completion time`() {
        val bundle = GetCompostingMethodsGuideUseCase()()
        val forbidden = listOf("ready in ", "finished in ", "done in ", "takes exactly", "always takes")
        val allText = bundle.guides.flatMap { guide ->
            listOf(guide.description, guide.tagline) +
                guide.suitableConditions +
                guide.setupSteps +
                guide.maintenance +
                guide.advantages +
                guide.limitations
        } + bundle.acceptableWasteRows.map { it.explanation }

        allText.forEach { line ->
            val lower = line.lowercase()
            forbidden.forEach { phrase ->
                assertFalse("Found fixed time promise '$phrase' in: $line", lower.contains(phrase))
            }
        }
    }
}

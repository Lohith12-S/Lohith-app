package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.SetupGuideIllustration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GetCompostSetupGuideUseCaseTest {

    @Test
    fun `setup guide exposes the exact nine required steps in order`() {
        val steps = GetCompostSetupGuideUseCase()()

        assertEquals(9, steps.size)
        assertEquals((1..9).toList(), steps.map { it.stepNumber })
        assertEquals(
            listOf(
                "Select container",
                "Choose ventilated location",
                "Add dry brown layer",
                "Add kitchen green waste",
                "Add another brown layer",
                "Maintain moisture",
                "Turn compost",
                "Monitor decomposition",
                "Collect finished compost"
            ),
            steps.map { it.title }
        )
    }

    @Test
    fun `every step has unique ids, distinct illustration, tips, mistakes and checklist`() {
        val steps = GetCompostSetupGuideUseCase()()
        val allChecklistIds = steps.flatMap { step -> step.checklist.map { it.id } }

        assertEquals(steps.size, steps.map { it.id }.toSet().size)
        assertEquals(SetupGuideIllustration.entries.toSet(), steps.map { it.illustration }.toSet())
        assertEquals(allChecklistIds.size, allChecklistIds.toSet().size)

        steps.forEach { step ->
            assertTrue("${step.title} summary", step.summary.isNotBlank())
            assertTrue("${step.title} description", step.description.isNotBlank())
            assertTrue("${step.title} practicalTips", step.practicalTips.isNotEmpty())
            assertTrue("${step.title} commonMistakes", step.commonMistakes.isNotEmpty())
            assertTrue("${step.title} checklist", step.checklist.isNotEmpty())
            assertTrue(step.practicalTips.all { it.isNotBlank() })
            assertTrue(step.commonMistakes.all { it.isNotBlank() })
            assertTrue(step.checklist.all { it.label.isNotBlank() })
        }
    }

    @Test
    fun `setup guide never guarantees a fixed completion time`() {
        val steps = GetCompostSetupGuideUseCase()()
        val forbiddenPhrases = listOf(
            "ready in ",
            "finished in ",
            "done in ",
            "takes exactly",
            "always takes",
            "weeks to finish",
            "days to finish",
            "months to finish"
        )

        val allCopy = steps.flatMap { step ->
            listOf(step.title, step.summary, step.description) +
                step.practicalTips +
                step.commonMistakes +
                step.checklist.map { it.label }
        }

        allCopy.forEach { text ->
            val lower = text.lowercase()
            forbiddenPhrases.forEach { phrase ->
                assertFalse(
                    "Found fixed completion time promise '$phrase' in: $text",
                    lower.contains(phrase)
                )
            }
        }

        val monitorText = steps.first { it.id == "monitor_decomposition" }.description.lowercase()
        assertTrue(monitorText.contains("physical clues") || monitorText.contains("pace"))
    }
}

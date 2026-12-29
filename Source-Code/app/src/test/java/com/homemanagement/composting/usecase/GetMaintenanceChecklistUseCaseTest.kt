package com.homemanagement.composting.usecase

import com.homemanagement.composting.model.CompostActivityCategory
import com.homemanagement.composting.model.MaintenanceItemType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetMaintenanceChecklistUseCaseTest {

    @Test
    fun `maintenance checklist covers all eight required checks`() {
        val definitions = GetMaintenanceChecklistUseCase()()

        assertEquals(8, definitions.size)
        assertEquals(
            listOf(
                MaintenanceItemType.MOISTURE,
                MaintenanceItemType.AIRFLOW,
                MaintenanceItemType.TURNING,
                MaintenanceItemType.ADD_BROWNS,
                MaintenanceItemType.ODOURS,
                MaintenanceItemType.PESTS,
                MaintenanceItemType.DECOMPOSITION,
                MaintenanceItemType.MATURITY
            ),
            definitions.map { it.type }
        )
        assertEquals(
            CompostActivityCategory.TURNED_PILE,
            definitions.first { it.type == MaintenanceItemType.TURNING }.type.activityCategory
        )
    }

    @Test
    fun `every maintenance check has complete guidance and moisture explains wrung-out sponge`() {
        val definitions = GetMaintenanceChecklistUseCase()()

        definitions.forEach { def ->
            assertTrue("${def.title} title", def.title.isNotBlank())
            assertTrue("${def.title} summary", def.summary.isNotBlank())
            assertTrue("${def.title} guidance", def.guidance.isNotBlank())
            assertTrue("${def.title} defaultNote", def.defaultNote.isNotBlank())
        }

        val moisture = definitions.first { it.type == MaintenanceItemType.MOISTURE }
        assertTrue(moisture.summary.contains("wrung-out-sponge", ignoreCase = true))
        assertTrue(moisture.guidance.contains("dry browns", ignoreCase = true))

        val maturity = definitions.first { it.type == MaintenanceItemType.MATURITY }
        assertTrue(maturity.guidance.contains("never", ignoreCase = true))
    }
}

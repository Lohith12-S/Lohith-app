package com.homemanagement.composting.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class InputUtilsTest {

    @Test
    fun `sanitizeDecimalInput keeps digits and single dot up to maxLength`() {
        assertEquals("12.34", InputUtils.sanitizeDecimalInput("abc12.3.4xyz"))
        assertEquals("5.0", InputUtils.sanitizeDecimalInput("-5.0"))
        assertEquals("123456", InputUtils.sanitizeDecimalInput("123456789", maxLength = 6))
        assertEquals(".", InputUtils.sanitizeDecimalInput("...abc"))
        assertEquals(".5", InputUtils.sanitizeDecimalInput(".5"))
    }
}

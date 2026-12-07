package ie.setu.utils

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ValidationTest {

    @Test
    fun `a name must not be blank or longer than 100 characters`() {
        assertTrue(Validation.isValidName("Up"))
        assertTrue(Validation.isValidName("x".repeat(100)))
        assertFalse(Validation.isValidName(""))
        assertFalse(Validation.isValidName("   "))
        assertFalse(Validation.isValidName("x".repeat(101)))
    }

    @Test
    fun `a description may be empty but not longer than 200 characters`() {
        assertTrue(Validation.isValidDescription(""))
        assertTrue(Validation.isValidDescription("x".repeat(200)))
        assertFalse(Validation.isValidDescription("x".repeat(201)))
    }

    @Test
    fun `a year must be between 1888 and next year`() {
        assertFalse(Validation.isValidYear(1887, currentYear = 2026))
        assertTrue(Validation.isValidYear(1888, currentYear = 2026))
        assertTrue(Validation.isValidYear(2027, currentYear = 2026))
        assertFalse(Validation.isValidYear(2028, currentYear = 2026))
    }

    @Test
    fun `a runtime must be between 1 and 600 minutes`() {
        assertFalse(Validation.isValidRuntime(0))
        assertTrue(Validation.isValidRuntime(1))
        assertTrue(Validation.isValidRuntime(600))
        assertFalse(Validation.isValidRuntime(601))
        assertFalse(Validation.isValidRuntime(-5))
    }

    @Test
    fun `a rating must be between 1 and 10`() {
        assertFalse(Validation.isValidRating(0))
        assertTrue(Validation.isValidRating(1))
        assertTrue(Validation.isValidRating(10))
        assertFalse(Validation.isValidRating(11))
    }
}

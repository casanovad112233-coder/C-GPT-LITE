package com.cgptlite.app.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeTaskValidationTest {
    @Test
    fun trimsWhitespaceAroundTaskTitle() {
        assertEquals("Prepare proposal", HomeTaskValidation.normalizeTitle("  Prepare proposal  "))
    }

    @Test
    fun rejectsEmptyOrWhitespaceOnlyTitles() {
        assertNull(HomeTaskValidation.normalizeTitle(""))
        assertNull(HomeTaskValidation.normalizeTitle("   \n  "))
    }

    @Test
    fun acceptsMaximumLengthTitle() {
        val title = "a".repeat(HomeTaskValidation.MAX_TITLE_LENGTH)
        assertEquals(title, HomeTaskValidation.normalizeTitle(title))
    }

    @Test
    fun rejectsTitlesLongerThanMaximum() {
        val title = "a".repeat(HomeTaskValidation.MAX_TITLE_LENGTH + 1)
        assertNull(HomeTaskValidation.normalizeTitle(title))
    }
}

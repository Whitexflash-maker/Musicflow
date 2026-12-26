package com.musicflow.app.core.util

import org.junit.Assert.assertEquals
import org.junit.Test

class BlackBarsTest {
    @Test
    fun cutsMatchingBars() {
        assertEquals(12, blackBarSize(100) { it < 12 || it >= 88 })
    }

    @Test
    fun keepsPictureThatIsDarkOnOneSideOnly() {
        assertEquals(0, blackBarSize(100) { it < 30 })
    }

    @Test
    fun neverCutsMoreThanAQuarterPerSide() {
        assertEquals(25, blackBarSize(100) { true })
    }
}

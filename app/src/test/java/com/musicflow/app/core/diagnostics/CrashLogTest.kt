package com.musicflow.app.core.diagnostics

import org.junit.Assert.assertTrue
import org.junit.Test

class CrashLogTest {

    @Test
    fun formatIncludesThreadNameAndExceptionDetails() {
        val report = CrashLog.format("main", IllegalStateException("boom"))

        assertTrue(report.startsWith("Thread: main"))
        assertTrue(report.contains("IllegalStateException"))
        assertTrue(report.contains("boom"))
    }

    @Test
    fun formatIsCappedSoItFitsInADialog() {
        val report = CrashLog.format("main", RuntimeException("x".repeat(20_000)))

        assertTrue(report.length <= 4000)
    }
}

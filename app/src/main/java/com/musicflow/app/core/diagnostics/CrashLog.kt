package com.musicflow.app.core.diagnostics

import android.content.Context
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Saves the stack trace of an uncaught crash to a file so the next launch can show it.
 * Nothing is sent anywhere; the text stays on the phone until the user dismisses it.
 */
object CrashLog {
    private const val FILE_NAME = "last_crash.txt"
    private const val MAX_CHARS = 4000

    fun install(context: Context) {
        val file = File(context.applicationContext.filesDir, FILE_NAME)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                file.writeText(format(thread.name, throwable))
            } catch (_: Throwable) {
                // Never let the crash logger hide the original crash.
            }
            previous?.uncaughtException(thread, throwable)
        }
    }

    /** The saved report from the last crash, or null if there is none. */
    fun read(context: Context): String? {
        val file = File(context.applicationContext.filesDir, FILE_NAME)
        if (!file.exists()) return null
        return try {
            file.readText().takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    fun clear(context: Context) {
        File(context.applicationContext.filesDir, FILE_NAME).delete()
    }

    internal fun format(threadName: String, throwable: Throwable): String {
        val trace = StringWriter().also { throwable.printStackTrace(PrintWriter(it)) }.toString()
        return "Thread: $threadName\n$trace".take(MAX_CHARS)
    }
}

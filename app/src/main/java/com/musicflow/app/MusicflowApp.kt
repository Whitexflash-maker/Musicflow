package com.musicflow.app

import android.app.Application
import com.musicflow.app.core.diagnostics.CrashLog
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MusicflowApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
    }
}

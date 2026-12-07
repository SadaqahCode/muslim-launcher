package com.sadaqahcode.muslimlauncher

import android.app.Application
import com.sadaqahcode.muslimlauncher.service.CalendarSyncWorker
import com.sadaqahcode.muslimlauncher.service.HmacKeyManager
import com.flagodna.debugprint.DebugPrint
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MuslimLauncherApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        CalendarSyncWorker.schedule(this)

        if (HmacKeyManager.isKeyValid()) {
            DebugPrint.d("Hmac", "Native HMAC ready")
        } else {
            DebugPrint.e("Hmac", "Native HMAC unavailable")
        }
    }
}
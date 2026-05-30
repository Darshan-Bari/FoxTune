package com.example.foxtune

import android.app.Application
import com.example.foxtune.data.AppPreferences
import com.example.foxtune.engine.AdBlocker
import com.example.foxtune.engine.WebViewManager

class FoxTuneApplication : Application() {

    lateinit var preferences: AppPreferences
        private set

    lateinit var adBlocker: AdBlocker
        private set

    lateinit var webViewManager: WebViewManager
        private set

    override fun onCreate() {
        super.onCreate()
        preferences    = AppPreferences(this)
        adBlocker      = AdBlocker(this, preferences)
        webViewManager = WebViewManager(adBlocker)
    }

    override fun onTerminate() {
        super.onTerminate()
        adBlocker.flushCounter()   // Save any pending ad count to disk
    }
}

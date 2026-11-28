package com.bharat.browser.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BharatBrowserApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}

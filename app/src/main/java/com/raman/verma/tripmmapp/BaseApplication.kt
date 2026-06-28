package com.raman.verma.tripmmapp

import android.app.Application
import com.raman.verma.tripmmapp.core.utils.SharedPref
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        SharedPref.init(this)
    }
}
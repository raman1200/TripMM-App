package com.raman.verma.tripmmapp.core.utils

import android.content.Context
import android.content.SharedPreferences

object SharedPref {
    private lateinit var sharedPreference: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences("app-pref", Context.MODE_PRIVATE)
        editor = sharedPreference.edit()
    }
}
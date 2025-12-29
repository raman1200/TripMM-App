package com.raman.verma.tripmmapp.presentation.ui.navigation

import android.os.Parcelable
import androidx.navigation.NavType
import androidx.savedstate.SavedState
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

class CustomNavType<T : Parcelable>(private val serializer: KSerializer<T>) :
    NavType<T?>(isNullableAllowed = true) {

    companion object {
        private const val NULL = "null"
    }

    override fun put(bundle: SavedState, key: String, value: T?) {
        bundle.putParcelable(key, value)
    }

    override fun get(bundle: SavedState, key: String): T? {
        return bundle.getParcelable(key)
    }

    override fun parseValue(value: String): T? {
        return if (value == NULL) null else Json.decodeFromString(serializer, value)
    }

    override fun serializeAsValue(value: T?): String {
        return value?.let { Json.encodeToString(serializer, it) } ?: NULL
    }
}
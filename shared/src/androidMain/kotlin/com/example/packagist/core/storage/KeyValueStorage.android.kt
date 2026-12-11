package com.example.packagist.core.storage

import android.content.Context

actual fun createKeyValueStorage(): KeyValueStorage = object : KeyValueStorage {

    private val preferences = AndroidStore.requireContext()
        .getSharedPreferences("packagist_catalog", Context.MODE_PRIVATE)

    override fun getString(key: String): String? =
        preferences.getString(key, null)

    override fun putString(key: String, value: String) {
        preferences.edit().putString(key, value).apply()
    }
}

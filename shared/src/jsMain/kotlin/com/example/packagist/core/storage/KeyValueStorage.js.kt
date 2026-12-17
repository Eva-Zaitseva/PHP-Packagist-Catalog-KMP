package com.example.packagist.core.storage

import kotlinx.browser.localStorage

actual fun createKeyValueStorage(): KeyValueStorage = object : KeyValueStorage {

    override fun getString(key: String): String? =
        runCatching { localStorage.getItem(key) }.getOrNull()

    override fun putString(key: String, value: String) {
        runCatching { localStorage.setItem(key, value) }
    }
}

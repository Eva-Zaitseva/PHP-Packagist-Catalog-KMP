package com.example.packagist.core.storage

import kotlin.js.ExperimentalWasmJsInterop
import kotlin.js.js

actual fun createKeyValueStorage(): KeyValueStorage = object : KeyValueStorage {

    override fun getString(key: String): String? =
        runCatching { storageGet(key) }.getOrNull()

    override fun putString(key: String, value: String) {
        runCatching { storageSet(key, value) }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun storageGet(key: String): String? = js("localStorage.getItem(key)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun storageSet(key: String, value: String): Unit {
    js("localStorage.setItem(key, value)")
}

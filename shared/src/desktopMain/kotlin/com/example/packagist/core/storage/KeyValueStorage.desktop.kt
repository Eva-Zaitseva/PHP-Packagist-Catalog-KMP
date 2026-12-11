package com.example.packagist.core.storage

import java.io.File
import java.util.Properties

actual fun createKeyValueStorage(): KeyValueStorage = object : KeyValueStorage {

    private val file = File(System.getProperty("user.home"), ".packagist-catalog/storage.properties")

    private fun read(): Properties = Properties().apply {
        runCatching {
            if (file.exists()) {
                file.inputStream().use { load(it) }
            }
        }
    }

    override fun getString(key: String): String? =
        read().getProperty(key)

    override fun putString(key: String, value: String) {
        val properties = read()
        properties.setProperty(key, value)
        runCatching {
            file.parentFile?.mkdirs()
            file.outputStream().use { properties.store(it, null) }
        }
    }
}

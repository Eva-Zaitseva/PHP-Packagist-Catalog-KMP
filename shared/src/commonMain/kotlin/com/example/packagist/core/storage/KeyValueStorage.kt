package com.example.packagist.core.storage

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

expect fun createKeyValueStorage(): KeyValueStorage

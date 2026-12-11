package com.example.packagist.core.storage

import android.content.Context

object AndroidStore {

    private var applicationContext: Context? = null

    fun init(context: Context) {
        applicationContext = context.applicationContext
    }

    internal fun requireContext(): Context =
        checkNotNull(applicationContext) { "AndroidStore is not initialized" }
}

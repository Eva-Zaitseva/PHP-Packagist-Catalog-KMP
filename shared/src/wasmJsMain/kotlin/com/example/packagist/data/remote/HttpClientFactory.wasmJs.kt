package com.example.packagist.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.js.Js

internal actual fun createHttpClient(
    config: HttpClientConfig<*>.() -> Unit
): HttpClient = HttpClient(Js, config)

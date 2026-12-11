package com.example.packagist.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

internal expect fun createHttpClient(
    config: HttpClientConfig<*>.() -> Unit
): HttpClient

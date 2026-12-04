package com.example.packagist.data.remote

import com.example.packagist.data.remote.dto.ExploreResponseDto
import com.example.packagist.data.remote.dto.PackageResponseDto
import com.example.packagist.data.remote.dto.SearchResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class PackagistApi(
    private val client: HttpClient
) {

    suspend fun search(query: String, page: Int): SearchResponseDto =
        client.get("search.json") {
            parameter("q", query)
            parameter("page", page)
            parameter("per_page", PAGE_SIZE)
        }.body()

    suspend fun popular(page: Int): ExploreResponseDto =
        client.get("explore/popular.json") {
            parameter("page", page)
            parameter("per_page", PAGE_SIZE)
        }.body()

    suspend fun packageDetails(name: String): PackageResponseDto? {
        val response = client.get("packages/$name.json")
        return if (response.status == HttpStatusCode.NotFound) {
            null
        } else {
            response.body()
        }
    }

    companion object {
        private const val BASE_URL = "https://packagist.org/"
        private const val PAGE_SIZE = 20
        private const val REQUEST_TIMEOUT_MS = 30_000L

        fun client(): HttpClient = createHttpClient {
            defaultRequest {
                url(BASE_URL)
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                    }
                )
            }
            install(HttpTimeout) {
                requestTimeoutMillis = REQUEST_TIMEOUT_MS
                connectTimeoutMillis = REQUEST_TIMEOUT_MS
                socketTimeoutMillis = REQUEST_TIMEOUT_MS
            }
        }
    }
}

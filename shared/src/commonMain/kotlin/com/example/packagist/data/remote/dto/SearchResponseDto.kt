package com.example.packagist.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchResponseDto(
    val results: List<SearchResultDto> = emptyList(),
    val total: Int = 0,
    val next: String? = null
)

@Serializable
data class SearchResultDto(
    val name: String,
    val description: String? = null,
    val url: String? = null,
    val repository: String? = null,
    val downloads: Long = 0,
    val favers: Int = 0
)

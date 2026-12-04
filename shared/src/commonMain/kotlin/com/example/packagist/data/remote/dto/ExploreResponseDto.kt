package com.example.packagist.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ExploreResponseDto(
    val packages: List<SearchResultDto> = emptyList(),
    val total: Int = 0,
    val next: String? = null
)

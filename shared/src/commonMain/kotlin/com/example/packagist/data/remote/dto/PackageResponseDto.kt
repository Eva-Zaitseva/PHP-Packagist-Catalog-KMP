package com.example.packagist.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PackageResponseDto(
    @SerialName("package")
    val packageInfo: PackageDto
)

@Serializable
data class PackageDto(
    val name: String,
    val description: String? = null,
    val versions: Map<String, PackageVersionDto> = emptyMap(),
    val downloads: DownloadsDto? = null,
    val favers: Int = 0,
    @SerialName("github_stars")
    val githubStars: Int = 0
)

@Serializable
data class DownloadsDto(
    val total: Long = 0,
    val monthly: Long = 0,
    val daily: Long = 0
)

@Serializable
data class PackageVersionDto(
    val name: String = "",
    val description: String? = null,
    val version: String = "",
    val require: Map<String, String> = emptyMap()
)

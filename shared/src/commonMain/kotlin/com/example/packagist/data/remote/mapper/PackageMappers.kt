package com.example.packagist.data.remote.mapper

import com.example.packagist.data.remote.dto.PackageDto
import com.example.packagist.data.remote.dto.PackageVersionDto
import com.example.packagist.data.remote.dto.SearchResultDto
import com.example.packagist.model.PhpPackage

fun SearchResultDto.toDomain(): PhpPackage = PhpPackage(
    name = name,
    description = description.orEmpty(),
    version = "",
    downloads = downloads.toString(),
    stars = favers
)

fun PackageDto.toDomain(): PhpPackage {
    val latest = latestVersion()
    return PhpPackage(
        name = name,
        description = latest?.description ?: description.orEmpty(),
        version = latest?.version.orEmpty(),
        downloads = downloads?.total?.toString().orEmpty(),
        stars = githubStars.takeIf { it > 0 } ?: favers,
        require = latest?.require.orEmpty()
    )
}

private fun PackageDto.latestVersion(): PackageVersionDto? =
    versions.values
        .mapNotNull { version -> version.stableParts()?.let { parts -> version to parts } }
        .maxWithOrNull(compareBy({ it.second[0] }, { it.second[1] }, { it.second[2] }))
        ?.first

private fun PackageVersionDto.stableParts(): List<Int>? =
    STABLE_VERSION.matchEntire(version)
        ?.groupValues
        ?.drop(1)
        ?.mapNotNull(String::toIntOrNull)
        ?.takeIf { it.size == 3 }

private val STABLE_VERSION = Regex("""^v?(\d+)\.(\d+)\.(\d+)$""")

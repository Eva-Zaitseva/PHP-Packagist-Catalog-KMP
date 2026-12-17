package com.example.packagist.presentation.model

import com.example.packagist.model.PhpPackage
import kotlinx.serialization.Serializable

@Serializable
data class PackageUiModel(
    val name: String,
    val description: String,
    val version: String,
    val downloads: String,
    val stars: Int
)

fun PhpPackage.toUiModel(): PackageUiModel = PackageUiModel(
    name = name,
    description = description,
    version = version,
    downloads = downloads,
    stars = stars
)

package com.example.packagist.domain.repository

import com.example.packagist.model.PackagePage
import com.example.packagist.model.PhpPackage

interface PackageRepository {
    suspend fun loadPage(query: String, page: Int): PackagePage
    suspend fun packageDetails(packageName: String): PhpPackage?
}

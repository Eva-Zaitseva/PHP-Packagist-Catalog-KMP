package com.example.packagist.domain.datasource

import com.example.packagist.model.PackagePage
import com.example.packagist.model.PhpPackage

interface PackageDataSource {
    suspend fun loadPage(query: String, page: Int): PackagePage
    suspend fun packageDetails(packageName: String): PhpPackage?
}

package com.example.packagist.data.repository

import com.example.packagist.domain.datasource.PackageDataSource
import com.example.packagist.domain.repository.PackageRepository
import com.example.packagist.model.PackagePage
import com.example.packagist.model.PhpPackage

class DefaultPackageRepository(
    private val dataSource: PackageDataSource
) : PackageRepository {

    override suspend fun loadPage(query: String, page: Int): PackagePage {
        return dataSource.loadPage(query, page)
    }

    override suspend fun packageDetails(packageName: String): PhpPackage? {
        return dataSource.packageDetails(packageName)
    }
}

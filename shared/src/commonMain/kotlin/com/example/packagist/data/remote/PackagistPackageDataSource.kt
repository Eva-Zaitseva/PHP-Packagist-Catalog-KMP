package com.example.packagist.data.remote

import com.example.packagist.data.remote.mapper.toDomain
import com.example.packagist.domain.datasource.PackageDataSource
import com.example.packagist.model.PackagePage
import com.example.packagist.model.PhpPackage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class PackagistPackageDataSource(
    private val api: PackagistApi
) : PackageDataSource {

    private val cacheMutex = Mutex()
    private val packagesCache = mutableMapOf<String, PhpPackage>()

    override suspend fun loadPage(query: String, page: Int): PackagePage {
        val results: List<PhpPackage>
        val total: Int

        if (query.isBlank()) {
            val response = api.popular(page)
            results = withContext(Dispatchers.Default) { response.packages.map { it.toDomain() } }
            total = response.total
        } else {
            val response = api.search(query, page)
            results = withContext(Dispatchers.Default) { response.results.map { it.toDomain() } }
            total = response.total
        }

        cacheMutex.withLock {
            results.forEach { packagesCache[it.name] = it }
        }
        return PackagePage(items = results, total = total)
    }

    override suspend fun packageDetails(packageName: String): PhpPackage? {
        cacheMutex.withLock {
            packagesCache[packageName]?.takeIf { it.version.isNotEmpty() }?.let { return it }
        }

        val response = api.packageDetails(packageName) ?: return null

        val packageInfo = withContext(Dispatchers.Default) {
            response.packageInfo.toDomain()
        }

        cacheMutex.withLock {
            packagesCache[packageName] = packageInfo
        }
        return packageInfo
    }
}

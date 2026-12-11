package com.example.packagist.presentation.catalog

import com.example.packagist.presentation.model.PackageUiModel
import kotlinx.serialization.Serializable

sealed interface CatalogUiState {

    data object Loading : CatalogUiState

    data object Error : CatalogUiState

    data class Success(
        val query: String,
        val items: List<PackageUiModel>,
        val total: Int,
        val hasMore: Boolean,
        val isLoadingMore: Boolean = false,
        val loadMoreFailed: Boolean = false,
        val isFromCache: Boolean = false,
        val hasError: Boolean = false,
        val favoritePackageNames: Set<String> = emptySet()
    ) : CatalogUiState {

        fun isFavorite(packageName: String): Boolean =
            packageName in favoritePackageNames
    }
}

@Serializable
data class CatalogCache(
    val query: String,
    val items: List<PackageUiModel>,
    val total: Int
)

package com.example.packagist.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.packagist.core.storage.KeyValueStorage
import com.example.packagist.core.storage.StorageKeys
import com.example.packagist.core.suspendRunCatching
import com.example.packagist.domain.repository.PackageRepository
import com.example.packagist.presentation.model.PackageUiModel
import com.example.packagist.presentation.model.toUiModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.serialization.json.Json

class CatalogViewModel(
    private val packageRepository: PackageRepository,
    private val storage: KeyValueStorage
) : ViewModel() {

    private val json = Json { ignoreUnknownKeys = true }

    private val favorites = MutableStateFlow(loadFavorites().map { it.name }.toSet())
    private val loadMoreMutex = Mutex()
    private val nextPage = MutableStateFlow(FIRST_PAGE)
    private val hasMore = MutableStateFlow(true)

    private val _state = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _favoriteItems = MutableStateFlow(loadFavorites())
    val favoriteItems: StateFlow<List<PackageUiModel>> = _favoriteItems.asStateFlow()

    val favoriteNames: StateFlow<Set<String>> = favorites.asStateFlow()

    init {
        observeSearch()
        viewModelScope.launch {
            favorites.collect { names ->
                updateSuccess { it.copy(favoritePackageNames = names) }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .collectLatest { value -> loadFirstPage(value) }
        }
    }

    fun onSearchQueryChange(value: String) {
        _searchQuery.value = value
    }

    fun retry() {
        val current = _state.value
        val value = (current as? CatalogUiState.Success)?.query ?: _searchQuery.value
        viewModelScope.launch { loadFirstPage(value) }
    }

    fun loadMore() {
        viewModelScope.launch {
            if (!loadMoreMutex.tryLock()) return@launch
            try {
                val current = _state.value as? CatalogUiState.Success ?: return@launch
                if (!current.hasMore || current.isLoadingMore) return@launch

                _state.value = current.copy(isLoadingMore = true, loadMoreFailed = false)

                val page = nextPage.value
                suspendRunCatching { packageRepository.loadPage(current.query, page) }
                    .onSuccess { packagePage ->
                        if (packagePage.items.isEmpty()) {
                            hasMore.value = false
                        } else {
                            nextPage.value = page + 1
                        }
                        updateSuccess {
                            it.copy(
                                items = it.items +
                                        packagePage.items.map { packageInfo -> packageInfo.toUiModel() },
                                total = packagePage.total,
                                hasMore = hasMore.value,
                                isLoadingMore = false,
                                loadMoreFailed = false
                            )
                        }
                    }
                    .onFailure {
                        updateSuccess { it.copy(isLoadingMore = false, loadMoreFailed = true) }
                    }
            } finally {
                loadMoreMutex.unlock()
            }
        }
    }

    fun onFavoriteClick(packageInfo: PackageUiModel) {
        val current = favorites.value
        if (packageInfo.name in current) {
            favorites.value = current - packageInfo.name
            _favoriteItems.value = _favoriteItems.value.filterNot { it.name == packageInfo.name }
        } else {
            favorites.value = current + packageInfo.name
            _favoriteItems.value = _favoriteItems.value + packageInfo
        }
        saveFavorites()
    }

    private fun loadFavorites(): List<PackageUiModel> =
        runCatching {
            storage.getString(StorageKeys.FAVORITES)
                ?.let { json.decodeFromString<List<PackageUiModel>>(it) }
        }.getOrNull().orEmpty()

    private fun saveFavorites() {
        runCatching {
            storage.putString(
                StorageKeys.FAVORITES,
                json.encodeToString(_favoriteItems.value)
            )
        }
    }

    private fun updateSuccess(transform: (CatalogUiState.Success) -> CatalogUiState.Success) {
        val current = _state.value as? CatalogUiState.Success ?: return
        _state.value = transform(current)
    }

    private suspend fun loadFirstPage(value: String) {
        _state.value = CatalogUiState.Loading
        suspendRunCatching { packageRepository.loadPage(value, FIRST_PAGE) }
            .onSuccess { packagePage ->
                nextPage.value = FIRST_PAGE + 1
                hasMore.value = packagePage.items.isNotEmpty()
                _state.value = CatalogUiState.Success(
                    query = value,
                    items = packagePage.items.map { packageInfo -> packageInfo.toUiModel() },
                    total = packagePage.total,
                    hasMore = hasMore.value,
                    favoritePackageNames = favorites.value
                )
            }
            .onFailure {
                _state.value = CatalogUiState.Error
            }
    }

    private companion object {
        const val FIRST_PAGE = 1
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}

package com.example.packagist.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.packagist.core.suspendRunCatching
import com.example.packagist.domain.repository.PackageRepository
import com.example.packagist.presentation.model.PackageUiModel
import com.example.packagist.presentation.model.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {

    data object Loading : DetailUiState

    data class Error(val message: String) : DetailUiState

    data class Success(
        val packageInfo: PackageUiModel,
        val dependencies: List<DependencyUiModel>,
        val isFavorite: Boolean
    ) : DetailUiState
}

data class DependencyUiModel(
    val name: String,
    val constraint: String
)

class DetailViewModel(
    private val packageRepository: PackageRepository,
    private val packageName: String
) : ViewModel() {

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    private var loadedPackage: com.example.packagist.model.PhpPackage? = null

    init {
        load()
    }

    fun load() {
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            suspendRunCatching { packageRepository.packageDetails(packageName) }
                .onSuccess { packageInfo ->
                    if (packageInfo == null) {
                        _state.value = DetailUiState.Error(nullResultMessage)
                        return@onSuccess
                    }
                    loadedPackage = packageInfo
                    _state.value = DetailUiState.Success(
                        packageInfo = packageInfo.toUiModel(),
                        dependencies = packageInfo.require
                            .filterKeys { it != PHP_PLATFORM_DEPENDENCY }
                            .map { (name, constraint) -> DependencyUiModel(name, constraint) },
                        isFavorite = isFavorite
                    )
                }
                .onFailure { error ->
                    _state.value = DetailUiState.Error(error.message.orEmpty())
                }
        }
    }

    fun setFavorite(isFavorite: Boolean) {
        this.isFavorite = isFavorite
        val current = _state.value as? DetailUiState.Success ?: return
        _state.value = current.copy(isFavorite = isFavorite)
    }

    private var isFavorite: Boolean = false

    private companion object {
        const val PHP_PLATFORM_DEPENDENCY = "php"
        const val nullResultMessage = "Package not found"
    }
}

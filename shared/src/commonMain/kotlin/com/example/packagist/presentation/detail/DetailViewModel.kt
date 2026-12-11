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

    data class Error(val error: DetailError) : DetailUiState

    data class Success(
        val packageInfo: PackageUiModel,
        val dependencies: List<DependencyUiModel>
    ) : DetailUiState
}

enum class DetailError {
    NOT_FOUND,
    LOAD_FAILED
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

    init {
        load()
    }

    fun load() {
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            suspendRunCatching { packageRepository.packageDetails(packageName) }
                .onSuccess { packageInfo ->
                    if (packageInfo == null) {
                        _state.value = DetailUiState.Error(DetailError.NOT_FOUND)
                        return@onSuccess
                    }
                    _state.value = DetailUiState.Success(
                        packageInfo = packageInfo.toUiModel(),
                        dependencies = packageInfo.require
                            .filterKeys { it != PHP_PLATFORM_DEPENDENCY }
                            .map { (name, constraint) -> DependencyUiModel(name, constraint) }
                    )
                }
                .onFailure {
                    _state.value = DetailUiState.Error(DetailError.LOAD_FAILED)
                }
        }
    }

    private companion object {
        const val PHP_PLATFORM_DEPENDENCY = "php"
    }
}

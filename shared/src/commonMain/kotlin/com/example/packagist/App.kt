
package com.example.packagist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.packagist.core.storage.KeyValueStorage
import com.example.packagist.core.storage.StorageKeys
import com.example.packagist.core.storage.createKeyValueStorage
import com.example.packagist.data.remote.PackagistApi
import com.example.packagist.data.remote.PackagistPackageDataSource
import com.example.packagist.data.repository.DefaultPackageRepository
import com.example.packagist.domain.repository.PackageRepository
import com.example.packagist.environment.AppEnvironment
import com.example.packagist.environment.LocalAppLocale
import com.example.packagist.presentation.catalog.CatalogScreen
import com.example.packagist.presentation.catalog.CatalogUiState
import com.example.packagist.presentation.catalog.CatalogViewModel
import com.example.packagist.presentation.detail.DetailScreen
import com.example.packagist.presentation.detail.DetailUiState
import com.example.packagist.presentation.detail.DetailViewModel
import com.example.packagist.presentation.favorites.FavoritesScreen
import com.example.packagist.presentation.navigation.ListDetailSceneStrategy
import com.example.packagist.presentation.navigation.PackageRoute
import com.example.packagist.presentation.theme.AppTheme
import com.example.packagist.resources.Res
import com.example.packagist.resources.language_english
import com.example.packagist.resources.language_russian
import com.example.packagist.resources.language_setting
import com.example.packagist.resources.theme_dark
import com.example.packagist.resources.theme_light
import com.example.packagist.resources.theme_setting
import com.example.packagist.resources.theme_system
import org.jetbrains.compose.resources.stringResource

private enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

private enum class AppLanguage(val localeTag: String) {
    RUSSIAN("ru"),
    ENGLISH("en");

    companion object {
        fun fromSystemLocale(locale: String): AppLanguage {
            return if (locale.startsWith("ru", ignoreCase = true)) {
                RUSSIAN
            } else {
                ENGLISH
            }
        }
    }
}

@Composable
@Preview
fun App(
    browserHistory: @Composable (SnapshotStateList<PackageRoute>) -> Unit = {}
) {
    val systemLocale = LocalAppLocale.current

    val storage = remember { createKeyValueStorage() }
    val packageRepository = remember { createPackageRepository() }

    val catalogViewModel: CatalogViewModel = viewModel(
        factory = viewModelFactory {
            initializer { CatalogViewModel(packageRepository, storage) }
        }
    )

    val backStack = remember {
        mutableStateListOf<PackageRoute>(
            PackageRoute.Catalog
        )
    }

    var themeMode by remember {
        mutableStateOf(readThemeMode(storage))
    }

    var appLanguage by remember {
        mutableStateOf(readAppLanguage(storage, systemLocale))
    }

    browserHistory(backStack)

    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> null
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    AppEnvironment(locale = appLanguage.localeTag) {
        AppTheme(darkTheme = darkTheme) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
            ) {
                SettingsBar(
                    themeMode = themeMode,
                    appLanguage = appLanguage,
                    onThemeClick = {
                        themeMode = when (themeMode) {
                            ThemeMode.SYSTEM -> ThemeMode.LIGHT
                            ThemeMode.LIGHT -> ThemeMode.DARK
                            ThemeMode.DARK -> ThemeMode.SYSTEM
                        }
                        saveThemeMode(storage, themeMode)
                    },
                    onLanguageClick = {
                        appLanguage = when (appLanguage) {
                            AppLanguage.RUSSIAN -> AppLanguage.ENGLISH
                            AppLanguage.ENGLISH -> AppLanguage.RUSSIAN
                        }
                        saveAppLanguage(storage, appLanguage)
                    }
                )

                Box(modifier = Modifier.weight(1f)) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isWide = maxWidth >= WIDE_LAYOUT_MIN_WIDTH
                        val sceneStrategies = remember(isWide) {
                            if (isWide) {
                                listOf(ListDetailSceneStrategy<PackageRoute>())
                            } else {
                                emptyList()
                            }
                        }

                        NavDisplay(
                            backStack = backStack,
                            sceneStrategies = sceneStrategies,
                            onBack = {
                                if (backStack.size > 1) {
                                    backStack.removeAt(backStack.lastIndex)
                                }
                            },
                            entryProvider = entryProvider {

                            entry<PackageRoute.Catalog>(
                                metadata = mapOf(
                                    ListDetailSceneStrategy.PANE_KEY to
                                            ListDetailSceneStrategy.LIST_PANE
                                )
                            ) {
                                val currentState by catalogViewModel.state.collectAsStateWithLifecycle()
                                val currentQuery by catalogViewModel.searchQuery.collectAsStateWithLifecycle()

                                CatalogScreen(
                                    state = currentState,
                                    searchQuery = currentQuery,
                                    onSearchQueryChange = catalogViewModel::onSearchQueryChange,
                                    onPackageClick = { packageInfo ->
                                        backStack.add(
                                            PackageRoute.Details(packageName = packageInfo.name)
                                        )
                                    },
                                    onFavoriteClick = catalogViewModel::onFavoriteClick,
                                    onFavoritesClick = {
                                        backStack.add(PackageRoute.Favorites)
                                    },
                                    onLoadMore = catalogViewModel::loadMore,
                                    onRetry = catalogViewModel::retry
                                )
                            }

                            entry<PackageRoute.Favorites> {
                                val favoriteItems by catalogViewModel.favoriteItems.collectAsStateWithLifecycle()

                                FavoritesScreen(
                                    favoritePackages = favoriteItems,
                                    onBackClick = {
                                        if (backStack.size > 1) {
                                            backStack.removeAt(backStack.lastIndex)
                                        }
                                    },
                                    onPackageClick = { packageInfo ->
                                        backStack.add(
                                            PackageRoute.Details(packageName = packageInfo.name)
                                        )
                                    },
                                    onFavoriteClick = catalogViewModel::onFavoriteClick
                                )
                            }

                            entry<PackageRoute.Details>(
                                metadata = mapOf(
                                    ListDetailSceneStrategy.PANE_KEY to
                                            ListDetailSceneStrategy.DETAIL_PANE
                                )
                            ) { route ->
                                val currentState by catalogViewModel.state.collectAsStateWithLifecycle()
                                val favoriteNames by catalogViewModel.favoriteNames.collectAsStateWithLifecycle()
                                val detailViewModel: DetailViewModel = viewModel(
                                    key = route.packageName,
                                    factory = viewModelFactory {
                                        initializer {
                                            DetailViewModel(packageRepository, route.packageName)
                                        }
                                    }
                                )
                                val detailState by detailViewModel.state.collectAsStateWithLifecycle()

                                DetailScreen(
                                    state = detailState,
                                    isFavorite = route.packageName in favoriteNames,
                                    availableDependencies = availableDependencies(currentState),
                                    onBackClick = {
                                        if (backStack.size > 1) {
                                            backStack.removeAt(backStack.lastIndex)
                                        }
                                    },
                                    onFavoriteClick = {
                                        val packageInfo = (detailState as? DetailUiState.Success)
                                            ?.packageInfo
                                        if (packageInfo != null) {
                                            catalogViewModel.onFavoriteClick(packageInfo)
                                        }
                                    },
                                    onDependencyClick = { dependencyName ->
                                        backStack.add(
                                            PackageRoute.Details(packageName = dependencyName)
                                        )
                                    },
                                    onRetry = detailViewModel::load
                                )
                            }
                        }
                    )
                    }
                }
            }
        }
    }
}

private fun createPackageRepository(): PackageRepository {
    val api = PackagistApi(PackagistApi.client())
    return DefaultPackageRepository(PackagistPackageDataSource(api))
}

private fun readThemeMode(storage: KeyValueStorage): ThemeMode =
    runCatching {
        storage.getString(StorageKeys.THEME)?.let { ThemeMode.valueOf(it) }
    }.getOrNull() ?: ThemeMode.SYSTEM

private fun saveThemeMode(storage: KeyValueStorage, themeMode: ThemeMode) {
    runCatching { storage.putString(StorageKeys.THEME, themeMode.name) }
}

private fun readAppLanguage(storage: KeyValueStorage, systemLocale: String): AppLanguage =
    runCatching {
        storage.getString(StorageKeys.LANGUAGE)
            ?.let { saved -> AppLanguage.entries.firstOrNull { it.localeTag == saved } }
    }.getOrNull() ?: AppLanguage.fromSystemLocale(systemLocale)

private fun saveAppLanguage(storage: KeyValueStorage, language: AppLanguage) {
    runCatching { storage.putString(StorageKeys.LANGUAGE, language.localeTag) }
}

private fun availableDependencies(state: CatalogUiState): Set<String> =
    (state as? CatalogUiState.Success)
        ?.items
        ?.map { it.name }
        ?.toSet()
        .orEmpty()

private val WIDE_LAYOUT_MIN_WIDTH = 840.dp

@Composable
private fun SettingsBar(
    themeMode: ThemeMode,
    appLanguage: AppLanguage,
    onThemeClick: () -> Unit,
    onLanguageClick: () -> Unit
) {
    val themeLabel = when (themeMode) {
        ThemeMode.SYSTEM -> Res.string.theme_system
        ThemeMode.LIGHT -> Res.string.theme_light
        ThemeMode.DARK -> Res.string.theme_dark
    }

    val languageLabel = when (appLanguage) {
        AppLanguage.RUSSIAN -> Res.string.language_russian
        AppLanguage.ENGLISH -> Res.string.language_english
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TextButton(onClick = onThemeClick) {
            Text(
                text = "${stringResource(Res.string.theme_setting)}: " +
                        stringResource(themeLabel),
                style = MaterialTheme.typography.labelLarge
            )
        }

        TextButton(onClick = onLanguageClick) {
            Text(
                text = "${stringResource(Res.string.language_setting)}: " +
                        stringResource(languageLabel),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

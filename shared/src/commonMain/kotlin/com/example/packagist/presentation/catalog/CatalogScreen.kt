package com.example.packagist.presentation.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packagist.presentation.components.PackageCard
import com.example.packagist.presentation.model.PackageUiModel
import com.example.packagist.resources.Res
import com.example.packagist.resources.catalog_title
import com.example.packagist.resources.cached_data
import com.example.packagist.resources.favorites
import com.example.packagist.resources.load_error
import com.example.packagist.resources.nothing_found
import com.example.packagist.resources.package_count
import com.example.packagist.resources.refresh_failed
import com.example.packagist.resources.retry
import com.example.packagist.resources.search_hint
import com.example.packagist.resources.search_packages
import org.jetbrains.compose.resources.stringResource

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onPackageClick: (PackageUiModel) -> Unit,
    onFavoriteClick: (PackageUiModel) -> Unit,
    onFavoritesClick: () -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .safeContentPadding()
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.catalog_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f)
            )

            TextButton(onClick = onFavoritesClick) {
                Text(stringResource(Res.string.favorites))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = {
                Text(stringResource(Res.string.search_packages))
            },
            placeholder = {
                Text(stringResource(Res.string.search_hint))
            },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            CatalogUiState.Loading -> LoadingContent()

            CatalogUiState.Error -> ErrorContent(
                onRetry = onRetry
            )

            is CatalogUiState.Success -> SuccessContent(
                state = state,
                listState = listState,
                onPackageClick = onPackageClick,
                onFavoriteClick = onFavoriteClick,
                onLoadMore = onLoadMore
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(Res.string.load_error),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = onRetry) {
            Text(stringResource(Res.string.retry))
        }
    }
}

@Composable
private fun SuccessContent(
    state: CatalogUiState.Success,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onPackageClick: (PackageUiModel) -> Unit,
    onFavoriteClick: (PackageUiModel) -> Unit,
    onLoadMore: () -> Unit
) {
    Text(
        text = stringResource(Res.string.package_count, state.total),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground
    )

    if (state.isFromCache) {
        Text(
            text = stringResource(Res.string.cached_data),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (state.hasError) {
        Text(
            text = stringResource(Res.string.refresh_failed),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    if (state.items.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(Res.string.nothing_found),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    val lastVisibleIndex by remember(listState) {
        derivedStateOf {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        }
    }

    LaunchedEffect(state.items.size) {
        snapshotFlow { lastVisibleIndex }
            .collect { index ->
                if (state.hasMore && index >= state.items.size - LOAD_MORE_THRESHOLD) {
                    onLoadMore()
                }
            }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(
            items = state.items,
            key = { it.name }
        ) { packageInfo ->
            PackageCard(
                packageInfo = packageInfo,
                isFavorite = state.isFavorite(packageInfo.name),
                onPackageClick = { onPackageClick(packageInfo) },
                onFavoriteClick = { onFavoriteClick(packageInfo) }
            )
        }

        item(key = LOAD_MORE_ITEM_KEY) {
            LoadMoreIndicator(
                isLoadingMore = state.isLoadingMore,
                loadMoreFailed = state.loadMoreFailed,
                onRetry = onLoadMore
            )
        }
    }
}

@Composable
private fun LoadMoreIndicator(
    isLoadingMore: Boolean,
    loadMoreFailed: Boolean,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            isLoadingMore -> CircularProgressIndicator()

            loadMoreFailed -> TextButton(onClick = onRetry) {
                Text(stringResource(Res.string.retry))
            }
        }
    }
}

private const val LOAD_MORE_THRESHOLD = 3
private const val LOAD_MORE_ITEM_KEY = "load_more"

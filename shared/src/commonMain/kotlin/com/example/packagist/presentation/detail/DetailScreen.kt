package com.example.packagist.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packagist.resources.Res
import com.example.packagist.resources.add_favorite
import com.example.packagist.resources.back_to_catalog
import com.example.packagist.resources.dependencies
import com.example.packagist.resources.downloads
import com.example.packagist.resources.no_dependencies
import com.example.packagist.resources.open_package
import com.example.packagist.resources.package_information
import com.example.packagist.resources.package_details_not_found
import com.example.packagist.resources.load_error
import com.example.packagist.resources.remove_favorite
import com.example.packagist.resources.retry
import com.example.packagist.resources.stars
import com.example.packagist.resources.version
import org.jetbrains.compose.resources.stringResource

@Composable
fun DetailScreen(
    state: DetailUiState,
    isFavorite: Boolean,
    availableDependencies: Set<String>,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDependencyClick: (String) -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .safeContentPadding()
            .padding(16.dp)
    ) {
        TextButton(
            onClick = onBackClick,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(stringResource(Res.string.back_to_catalog))
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            DetailUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is DetailUiState.Error -> Column {
                Text(
                    text = stringResource(
                        when (state.error) {
                            DetailError.NOT_FOUND -> Res.string.package_details_not_found
                            DetailError.LOAD_FAILED -> Res.string.load_error
                        }
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (state.error == DetailError.LOAD_FAILED) {
                    TextButton(onClick = onRetry) {
                        Text(stringResource(Res.string.retry))
                    }
                }
            }

            is DetailUiState.Success -> SuccessContent(
                state = state,
                isFavorite = isFavorite,
                availableDependencies = availableDependencies,
                onFavoriteClick = onFavoriteClick,
                onDependencyClick = onDependencyClick
            )
        }
    }
}

@Composable
private fun SuccessContent(
    state: DetailUiState.Success,
    isFavorite: Boolean,
    availableDependencies: Set<String>,
    onFavoriteClick: () -> Unit,
    onDependencyClick: (String) -> Unit
) {
    val packageInfo = state.packageInfo

    Text(
        text = packageInfo.name,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground
    )

    TextButton(onClick = onFavoriteClick) {
        Text(
            text = stringResource(
                if (isFavorite) {
                    Res.string.remove_favorite
                } else {
                    Res.string.add_favorite
                }
            )
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = packageInfo.description,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(20.dp))

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(Res.string.package_information),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = stringResource(Res.string.version, packageInfo.version),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(Res.string.downloads, packageInfo.downloads),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(Res.string.stars, packageInfo.stars),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Text(
        text = stringResource(Res.string.dependencies),
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground
    )

    Spacer(modifier = Modifier.height(8.dp))

    if (state.dependencies.isEmpty()) {
        Text(
            text = stringResource(Res.string.no_dependencies),
            color = MaterialTheme.colorScheme.onBackground
        )
    } else {
        state.dependencies.forEach { dependency ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = dependency.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = stringResource(Res.string.version, dependency.constraint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (dependency.name in availableDependencies) {
                        Button(
                            onClick = { onDependencyClick(dependency.name) }
                        ) {
                            Text(stringResource(Res.string.open_package))
                        }
                    }
                }
            }
        }
    }
}

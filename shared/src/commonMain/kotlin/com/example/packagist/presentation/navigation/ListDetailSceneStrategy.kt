package com.example.packagist.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.example.packagist.resources.Res
import com.example.packagist.resources.select_package
import org.jetbrains.compose.resources.stringResource

class ListDetailSceneStrategy<T : Any> : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val topEntry = entries.lastOrNull() ?: return null
        val topPane = topEntry.metadata[PANE_KEY]
        if (topPane != LIST_PANE && topPane != DETAIL_PANE) return null

        val listEntry = entries.firstOrNull { it.metadata[PANE_KEY] == LIST_PANE } ?: return null
        val detailEntry = if (topPane == DETAIL_PANE) topEntry else null

        return ListDetailScene(
            listEntry = listEntry,
            detailEntry = detailEntry,
            previousEntries = entries.dropLast(1)
        )
    }

    companion object {
        const val PANE_KEY = "pane"
        const val LIST_PANE = "list"
        const val DETAIL_PANE = "detail"
    }
}

private data class ListDetailScene<T : Any>(
    private val listEntry: NavEntry<T>,
    private val detailEntry: NavEntry<T>?,
    override val previousEntries: List<NavEntry<T>>
) : Scene<T> {

    override val key: Any = detailEntry?.contentKey ?: listEntry.contentKey

    override val entries: List<NavEntry<T>> = listOfNotNull(listEntry, detailEntry)

    override val content: @Composable () -> Unit = {
        Row(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.weight(LIST_WEIGHT)) {
                listEntry.Content()
            }

            Box(modifier = Modifier.weight(DETAIL_WEIGHT)) {
                if (detailEntry != null) {
                    detailEntry.Content()
                } else {
                    EmptyDetailPane()
                }
            }
        }
    }
}

@Composable
private fun EmptyDetailPane() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.select_package),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private const val LIST_WEIGHT = 1f
private const val DETAIL_WEIGHT = 1.2f

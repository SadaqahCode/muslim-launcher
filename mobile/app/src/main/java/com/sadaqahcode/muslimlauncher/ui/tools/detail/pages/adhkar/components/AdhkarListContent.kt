package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.displayTitle
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.AdhkarUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components.LibraryRow
import androidx.compose.ui.res.pluralStringResource
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun AdhkarListContent(
    toolTitle: String,
    state: AdhkarUiState,
    language: String,
    onPick: (Int) -> Unit,
    onSelectTimeSlot: (AdhkarTimeSlot) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    expanded: Boolean,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    colors: ColorScheme,
    glassColors: ColorScheme,
) {
    val scrollbar = rememberSoftScrollbarSettings()
    val listState = rememberLazyListState()

    val display = state.displayList
    val selectedId = state.selected?.id

    Surface(
        modifier = modifier,
        color = if (expanded) colors.background else Color.Transparent,
        contentColor = colors.onBackground,
    ) {
        Column(Modifier.fillMaxSize()) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (expanded) 16.dp else 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!expanded) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
                            contentDescription = stringResource(R.string.location_setup_back),
                            tint = colors.onBackground,
                        )
                    }
                }

                Text(
                    text = toolTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!expanded) {
                    AdhkarRefreshButton(language, state.isRefreshing, onRefresh, colors)
                }
            }

            LazyColumnScrollbar(
                state = listState,
                settings = scrollbar,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 8.dp,
                        bottom = 20.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "library-slot-selector") {
                        AdhkarTimeSlotSelector(
                            selected = state.timeSlot,
                            morningCount = state.morningCount,
                            eveningCount = state.eveningCount,
                            language = language,
                            onSelect = onSelectTimeSlot,
                            colors = glassColors,
                        )
                    }

                    item(key = "library-filter") {
                        LibraryFilterRow(
                            count = display.size,
                            favoritesOnly = state.showingFavoritesOnly,
                            language = language,
                            onToggleFavoritesOnly =
                                onToggleFavoritesOnly,
                            colors = colors,
                        )
                    }

                    if (display.isEmpty()) {
                        item(key = "library-empty") {
                            Text(
                                text = if (
                                    state.showingFavoritesOnly
                                ) {
                                    stringResource(R.string.adhkar_no_favorites_yet)
                                } else {
                                    stringResource(R.string.adhkar_no_remembrance_available)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            )
                        }
                    }

                    items(
                        items = display,
                        key = { it.id },
                        contentType = { "adhkar-library-row" },
                    ) { item ->
                        val favorite = item.id in state.favorites

                        LibraryRow(
                            title = item.displayTitle(language),
                            subtitle = item.reference.orEmpty(),
                            badge = null,
                            selected = item.id == selectedId,
                            favorite = favorite,
                            favLabel = if (favorite) {
                                stringResource(R.string.adhkar_remove_from_favorites)
                            } else {
                                stringResource(R.string.adhkar_add_to_favorites)
                            },
                            onClick = {
                                onPick(item.id)
                            },
                            onToggleFavorite = {
                                onToggleFavorite(item.id)
                            },
                            scheme = glassColors,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryFilterRow(
    count: Int,
    favoritesOnly: Boolean,
    language: String,
    onToggleFavoritesOnly: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = pluralStringResource(R.plurals.adhkar_item_count, count, count),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        TextButton(onClick = onToggleFavoritesOnly) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (favoritesOnly) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = null,
                    tint = if (favoritesOnly) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                )

                Text(
                    text = if (favoritesOnly) {
                        stringResource(R.string.adhkar_all)
                    } else {
                        stringResource(R.string.adhkar_favorites)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (favoritesOnly) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                )
            }
        }
    }
}
package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.title
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.SalawatUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components.LibraryRow
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun SalawatListContent(
    toolTitle: String,
    state: SalawatUiState,
    language: String,
    expanded: Boolean,
    onPick: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    val colors = if (expanded) {
        defaultColors
    } else {
        lcColors
    }

    val scrollbar = rememberSoftScrollbarSettings()
    val listState = rememberLazyListState()

    val selectedId = state.selected?.id
    val display = state.displayList

    Column(modifier) {
        SalawatCatalogueHeader(
            toolTitle = toolTitle,
            language = language,
            expanded = expanded,
            favoritesOnly = state.showingFavoritesOnly,
            onToggleFavoritesOnly = onToggleFavoritesOnly,
            onClose = onClose,
            colors = colors,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (display.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (state.showingFavoritesOnly) {
                            tr(
                                language,
                                "Tidak ada favorit",
                                "No favorites yet",
                            )
                        } else {
                            tr(
                                language,
                                "Tidak ada shalawat",
                                "No salawat available",
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumnScrollbar(
                    state = listState,
                    settings = scrollbar,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 12.dp,
                            top = 8.dp,
                            end = 12.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp),
                    ) {
                        items(
                            items = display,
                            key = { it.id },
                        ) { item ->

                            val favorite =
                                item.id in state.favorites

                            LibraryRow(
                                title = item.title(language),

                                subtitle =
                                    item.reference.orEmpty(),

                                badge = null,

                                selected = expanded &&
                                        item.id == selectedId,

                                favorite = favorite,

                                favLabel = if (favorite) {
                                    tr(
                                        language,
                                        "Hapus dari favorit",
                                        "Remove from favorites",
                                    )
                                } else {
                                    tr(
                                        language,
                                        "Tambah ke favorit",
                                        "Add to favorites",
                                    )
                                },

                                onClick = {
                                    onPick(item.id)
                                },

                                onToggleFavorite = {
                                    onToggleFavorite(item.id)
                                },

                                scheme = defaultColors,
                            )
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Catalogue header
// ──────────────────────────────────────────────

@Composable
private fun SalawatCatalogueHeader(
    toolTitle: String,
    language: String,
    expanded: Boolean,
    favoritesOnly: Boolean,
    onToggleFavoritesOnly: () -> Unit,
    onClose: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (expanded) {
            Text(
                text = toolTitle,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PageHeader(
                    language = language,
                    onClose = onClose,
                    showSidebar = false,
                    scheme = colors,
                ) {
                    Text(
                        text = toolTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        TextButton(
            onClick = onToggleFavoritesOnly,
        ) {
            Text(
                text = if (favoritesOnly) {
                    tr(language, "Semua", "All")
                } else {
                    tr(language, "Favorit", "Favorites")
                },
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurface,
            )
        }
    }
}
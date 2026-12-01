package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.displayTitle
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components.LibraryRow
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun DuaListContent(
    toolTitle: String,
    state: DuaUiState,
    language: String,
    actions: DuaActions,
    expanded: Boolean,
    compact: Boolean,
    onPick: (String) -> Unit,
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

    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()

    val display = remember(
        state.items,
        state.favorites,
        state.searchQuery,
        state.showingFavoritesOnly,
        language,
    ) {
        state.displayList(language)
    }

    val horizontalPadding =
        if (compact || expanded) 12.dp else 16.dp

    Column(modifier) {

        // Only the header is fixed.
        DuaCatalogueHeader(
            toolTitle = toolTitle,
            language = language,
            expanded = expanded,
            refreshing = state.isCatalogueRefreshing,
            onRefresh = actions.onRefreshCatalogue,
            onClose = onClose,
            colors = colors,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                state.isCatalogueInitialLoading -> {
                    DuaLoading(
                        language = language,
                        colors = colors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                state.hasCatalogueError -> {
                    DuaError(
                        message = state.catalogueError,
                        language = language,
                        refreshing = state.isCatalogueRefreshing,
                        onRetry = actions.onRefreshCatalogue,
                        colors = colors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                else -> {
                    LazyColumnScrollbar(
                        state = listState,
                        settings = scrollbar,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = 4.dp,
                                bottom = if (compact) 12.dp else 24.dp,
                            ),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp),
                        ) {
                            item(
                                key = "dua-search",
                                contentType = "search",
                            ) {
                                DuaSearchField(
                                    query = state.searchQuery,
                                    language = language,
                                    onQueryChange =
                                        actions.onSearchQueryChange,
                                    onClear = actions.onClearSearch,
                                    colors = defaultColors,
                                )
                            }

                            item(
                                key = "dua-filter",
                                contentType = "filter",
                            ) {
                                DuaCatalogueFilter(
                                    count = display.size,
                                    favoritesOnly =
                                        state.showingFavoritesOnly,
                                    language = language,
                                    onToggleFavoritesOnly =
                                        actions.onToggleFavoritesOnly,
                                    colors = colors,
                                    glassColors = defaultColors,
                                )
                            }

                            if (
                                state.catalogueError != null &&
                                state.items.isNotEmpty()
                            ) {
                                item(key = "catalogue-notice") {
                                    DuaContentNotice(
                                        language = language,
                                        fallback =
                                            state.isCatalogueFallback,
                                        refreshing =
                                            state.isCatalogueRefreshing,
                                        onRetry =
                                            actions.onRefreshCatalogue,
                                        colors = colors,
                                    )
                                }
                            }

                            if (display.isEmpty()) {
                                item(key = "catalogue-empty") {
                                    val message = when {
                                        state.isSearching -> tr(
                                            language = language,
                                            en = "No matching supplications",
                                            id = "Tidak ada doa yang cocok",
                                            ar = "لا توجد أدعية مطابقة",
                                            ms = "Tiada doa yang sepadan",
                                            ur = "کوئی متعلقہ دعا نہیں ملی",
                                            hi = "कोई मेल खाने वाली दुआ नहीं मिली",
                                        )

                                        state.showingFavoritesOnly -> tr(
                                            language = language,
                                            en = "No favorites yet",
                                            id = "Belum ada favorit",
                                            ar = "لا توجد مفضلات بعد",
                                            ms = "Belum ada kegemaran",
                                            ur = "ابھی کوئی پسندیدہ دعا نہیں",
                                            hi = "अभी कोई पसंदीदा दुआ नहीं है",
                                        )

                                        else -> tr(
                                            language = language,
                                            en = "No supplications available",
                                            id = "Tidak ada doa tersedia",
                                            ar = "لا توجد أدعية متاحة",
                                            ms = "Tiada doa tersedia",
                                            ur = "کوئی دعا دستیاب نہیں",
                                            hi = "कोई दुआ उपलब्ध नहीं है",
                                        )
                                    }

                                    DuaEmpty(
                                        message = message,
                                        colors = colors,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp),
                                    )
                                }
                            }

                            items(
                                items = display,
                                key = { it.id },
                                contentType = {
                                    "dua-catalogue-item"
                                },
                            ) { item ->

                                val favorite =
                                    item.id in state.favorites

                                LibraryRow(
                                    title =
                                        item.displayTitle(language),

                                    subtitle = duaReadingCountLabel(
                                        count = item.count,
                                        language = language,
                                    ),

                                    badge = null,

                                    selected = expanded &&
                                            item.slug == state.selectedSlug,

                                    favorite = favorite,

                                    favLabel = duaFavoriteLabel(
                                        favorite = favorite,
                                        language = language,
                                    ),

                                    onClick = {
                                        onPick(item.slug)
                                    },

                                    onToggleFavorite = {
                                        actions.onToggleFavorite(item.id)
                                    },

                                    scheme = defaultColors,
                                )
                            }
                        }
                    }
                }
            }

            // Independent catalogue refresh overlay.
            if (
                state.isCatalogueRefreshing &&
                state.items.isNotEmpty()
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(2.dp),
                    color = colors.primary,
                    trackColor = colors.primary.copy(
                        alpha = 0.12f,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DuaCatalogueHeader(
    toolTitle: String,
    language: String,
    expanded: Boolean,
    refreshing: Boolean,
    onRefresh: () -> Unit,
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

        IconButton(
            onClick = onRefresh,
            enabled = !refreshing,
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription =
                    duaRefreshLabel(language),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DuaCatalogueFilter(
    count: Int,
    favoritesOnly: Boolean,
    language: String,
    onToggleFavoritesOnly: () -> Unit,
    colors: ColorScheme,
    glassColors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = duaGroupCountLabel(
                count = count,
                language = language,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        Row(
            modifier = Modifier
                .glass(
                    shape = RoundedCornerShape(24.dp),
                    emphasis = if (favoritesOnly) {
                        GlassEmphasis.Selected
                    } else {
                        GlassEmphasis.Regular
                    },
                )
                .selectable(
                    selected = favoritesOnly,
                    onClick = onToggleFavoritesOnly,
                    role = Role.Checkbox,
                )
                .padding(
                    horizontal = 12.dp,
                    vertical = 14.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val color = if (favoritesOnly) {
                glassColors.primary
            } else {
                glassColors.onSurfaceVariant
            }

            Icon(
                imageVector = if (favoritesOnly) {
                    Icons.Default.Favorite
                } else {
                    Icons.Outlined.FavoriteBorder
                },
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp),
            )

            Text(
                text = tr(
                    language = language,
                    en = "Favorites",
                    id = "Favorit",
                    ar = "المفضلة",
                    ms = "Kegemaran",
                    ur = "پسندیدہ",
                    hi = "पसंदीदा",
                ),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (favoritesOnly) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                },
                color = color,
            )
        }
    }
}
package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaUiState
import my.nanihadesuka.compose.LazyVerticalGridScrollbar

@Composable
fun AsmaulHusnaGrid(
    toolTitle: String,
    state: AsmaulHusnaUiState,
    language: String,
    actions: AsmaulHusnaActions,
    expanded: Boolean,
    onPick: (Int) -> Unit,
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

    val gridState = rememberLazyGridState()

    val scrollbar = rememberSoftScrollbarSettings()

    val display = remember(
        state.items,
        state.searchQuery,
        language,
    ) {
        state.displayList(language)
    }

    val horizontalPadding =
        if (expanded) 8.dp else 16.dp

    val verticalSpacing =
        if (expanded) 4.dp else 10.dp

    val gridColumns = if (expanded) {
        GridCells.Fixed(1)
    } else {
        GridCells.Adaptive(minSize = 156.dp)
    }

    Column(modifier) {

        AsmaulHusnaGridHeader(
            toolTitle = toolTitle,
            language = language,
            expanded = expanded,
            onClose = onClose,
            colors = colors,
        )

        LazyVerticalGridScrollbar(
            state = gridState,
            settings = scrollbar,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {

            LazyVerticalGrid(
                columns = gridColumns,
                state = gridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 8.dp,
                    bottom = 24.dp,
                ),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp),
                verticalArrangement =
                    Arrangement.spacedBy(verticalSpacing),
            ) {

                // Full-width search field.
                item(
                    key = "asmaul-husna-search",
                    span = {
                        GridItemSpan(maxLineSpan)
                    },
                    contentType = "search",
                ) {
                    AsmaulHusnaSearchField(
                        query = state.searchQuery,
                        language = language,
                        onQueryChange = actions.onSearchQueryChange,
                        onClear = actions.onClearSearch,
                        colors = defaultColors,
                    )
                }

                // Full-width result count.
                item(
                    key = "asmaul-husna-count",
                    span = {
                        GridItemSpan(maxLineSpan)
                    },
                    contentType = "count",
                ) {
                    Text(
                        text = if (state.isSearching) {
                            asmaulHusnaResultCountLabel(
                                count = display.size,
                                total = state.totalCount,
                                language = language,
                            )
                        } else {
                            asmaulHusnaCountLabel(
                                count = state.totalCount,
                                language = language,
                            )
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(
                            horizontal = 4.dp,
                            vertical = 4.dp,
                        ),
                    )
                }

                // Empty catalogue or search results.
                if (display.isEmpty()) {

                    item(
                        key = "asmaul-husna-empty",
                        span = {
                            GridItemSpan(maxLineSpan)
                        },
                        contentType = "empty",
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = asmaulHusnaEmptyLabel(
                                    searching = state.isSearching,
                                    language = language,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Adaptive catalogue items.
                items(
                    items = display,
                    key = {
                        it.id
                    },
                    contentType = {
                        if (expanded) {
                            "asmaul-husna-row"
                        } else {
                            "asmaul-husna-card"
                        }
                    },
                ) { item ->

                    if (expanded) {

                        // Compact navigation row for permanent sidebar.
                        AsmaulHusnaSidebarRow(
                            item = item,
                            language = language,
                            selected = state.selectedId == item.id,
                            onClick = {
                                onPick(item.id)
                            },
                            colors = defaultColors,
                        )

                    } else {

                        // Full visual card for standalone catalogue.
                        AsmaulHusnaCard(
                            item = item,
                            language = language,
                            selected = false,
                            compact = false,
                            onClick = {
                                onPick(item.id)
                            },
                            colors = defaultColors,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AsmaulHusnaGridHeader(
    toolTitle: String,
    language: String,
    expanded: Boolean,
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
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = 12.dp,
                        vertical = 16.dp,
                    ),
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
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}
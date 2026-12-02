package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.context
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.text
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.title
import com.sadaqahcode.muslimlauncher.domain.model.tools.salawat.transliteration
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.SalawatUiState
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun SalawatDetailPane(
    toolTitle: String,
    state: SalawatUiState,
    language: String,
    showSidebar: Boolean,
    onToggleFavorite: (Int) -> Unit,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    split: Boolean,
    compact: Boolean = false,
) {
    key(state.selected?.id) {
        SalawatDetailContent(
            toolTitle = toolTitle,
            state = state,
            language = language,
            showSidebar = showSidebar,
            onToggleFavorite = onToggleFavorite,
            onRefresh = onRefresh,
            onClose = onClose,
            modifier = modifier,
            lcColors = lcColors,
            defaultColors = defaultColors,
            compact = compact,
        )
    }
}

@Composable
private fun SalawatDetailContent(
    toolTitle: String,
    state: SalawatUiState,
    language: String,
    showSidebar: Boolean,
    onToggleFavorite: (Int) -> Unit,
    onRefresh: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    compact: Boolean,
) {
    val scrollbar = rememberSoftScrollbarSettings()
    val listState = rememberLazyListState()

    val selected = state.selected

    val favorite = selected?.id?.let {
        it in state.favorites
    } ?: false

    val horizontalPadding =
        if (compact) 12.dp else 16.dp

    Column(modifier) {
        SalawatHeader(
            language = language,
            toolTitle = toolTitle,
            selectedTitle = selected?.title(language),
            favorite = favorite,
            refreshing = state.isRefreshing,
            showSidebar = showSidebar,
            onToggleFavorite = {
                selected?.id?.let(onToggleFavorite)
            },
            onRefresh = onRefresh,
            onClose = onClose,
            colors = lcColors,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (selected == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tr(
                            language,
                            "Pilih shalawat",
                            "Choose a salawat",
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = lcColors.onSurfaceVariant,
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
                            start = horizontalPadding,
                            end = horizontalPadding,
                            top = 4.dp,
                            bottom = if (compact) 12.dp else 24.dp,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                if (compact) 10.dp else 16.dp,
                            ),
                    ) {
                        item(
                            key = "salawat-reading-${selected.id}",
                            contentType = "salawat-reading-card",
                        ) {
                            SalawatReadingCard(
                                title = selected.title(language),
                                arabic = selected.arabic,
                                transliteration =
                                    selected.transliteration(language),
                                meaning = selected.text(language),
                                context = selected.context(language),
                                reference = selected.reference,
                                language = language,
                                compact = compact,
                                colors = defaultColors,
                            )
                        }
                    }
                }
            }
        }
    }
}
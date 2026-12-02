package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.Color
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.displayTitle
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaUiState
import kotlinx.coroutines.launch

@Composable
fun AsmaulHusnaDetailPane(
    toolTitle: String,
    state: AsmaulHusnaUiState,
    language: String,
    actions: AsmaulHusnaActions,
    expanded: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    // Reset reader state when the selected name changes.
    key(state.selectedId) {
        val selected = state.selectedItem

        val listState = remember {
            LazyListState()
        }

        val scope = rememberCoroutineScope()

        val title = selected?.displayTitle(language)
            ?: toolTitle

        val showToolbarTitle by remember(
            listState,
            selected != null,
        ) {
            derivedStateOf {
                selected == null ||
                        listState.firstVisibleItemIndex > 0 ||
                        listState.firstVisibleItemScrollOffset > 0
            }
        }

        BoxWithConstraints(
            modifier = modifier,
        ) {
            val compact = maxHeight < 400.dp

            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                ) {
                    if (state.detailResult is Result.Loading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxSize(),
                            color = lcColors.primary,
                            trackColor = Color.Transparent,
                        )
                    }
                }
                AsmaulHusnaDetailHeader(
                    title = title,
                    position = state.selectedPosition,
                    total = state.totalCount,
                    language = language,
                    expanded = expanded,
                    showTitle = showToolbarTitle,
                    hasPrevious = state.hasPrevious,
                    hasNext = state.hasNext,
                    hasSelection = state.hasSelection,
                    onPrevious = actions.onPrevious,
                    onNext = actions.onNext,
                    onClose = onClose,
                    onScrollToTop = {
                        if (selected != null) {
                            scope.launch {
                                listState.animateScrollToItem(0)
                            }
                        }
                    },
                    colors = lcColors,
                )

                AsmaulHusnaDetailContent(
                    item = selected,
                    detailResult = state.detailResult,
                    language = language,
                    compact = compact,
                    listState = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    lcColors = lcColors,
                    defaultColors = defaultColors,
                )
            }
        }
    }
}

@Composable
private fun AsmaulHusnaDetailHeader(
    title: String,
    position: Int,
    total: Int,
    language: String,
    expanded: Boolean,
    showTitle: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    hasSelection: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onScrollToTop: () -> Unit,
    colors: ColorScheme,
) {
    val titleAlpha by animateFloatAsState(
        targetValue = if (showTitle) 1f else 0f,
        animationSpec = tween(
            durationMillis = 180,
        ),
        label = "asmaulHusnaToolbarTitle",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PageHeader(
                language = language,
                onClose = onClose,
                showSidebar = expanded,
                scheme = colors,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (showTitle || titleAlpha > 0f) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(titleAlpha)
                                .clickable(
                                    enabled = showTitle && hasSelection,
                                    onClickLabel =
                                        asmaulHusnaScrollTopLabel(language),
                                    onClick = onScrollToTop,
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 10.dp,
                                ),
                        )
                    }
                }
            }
        }

        if (hasSelection) {
            AsmaulHusnaNavigation(
                position = position,
                total = total,
                language = language,
                hasPrevious = hasPrevious,
                hasNext = hasNext,
                onPrevious = onPrevious,
                onNext = onNext,
                colors = colors,
            )
        }
    }
}

@Composable
private fun AsmaulHusnaNavigation(
    position: Int,
    total: Int,
    language: String,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onPrevious,
            enabled = hasPrevious,
        ) {
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription =
                    asmaulHusnaPreviousLabel(language),
                tint = colors.onSurface.copy(
                    alpha = if (hasPrevious) 1f else 0.3f,
                ),
            )
        }

        Text(
            text = "${position.toString().padStart(2, '0')} / $total",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )

        IconButton(
            onClick = onNext,
            enabled = hasNext,
        ) {
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription =
                    asmaulHusnaNextLabel(language),
                tint = colors.onSurface.copy(
                    alpha = if (hasNext) 1f else 0.3f,
                ),
            )
        }
    }
}
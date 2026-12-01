package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.DuaItem
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.description
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.displayTitle
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.DuaUiState
import com.sadaqahcode.muslimlauncher.util.tr
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun DuaDetailPane(
    toolTitle: String,
    state: DuaUiState,
    language: String,
    actions: DuaActions,
    expanded: Boolean,
    compact: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    // A different group receives a new reader state.
    key(state.selectedSlug) {
        DuaDetailContent(
            toolTitle = toolTitle,
            state = state,
            language = language,
            actions = actions,
            expanded = expanded,
            compact = compact,
            onClose = onClose,
            modifier = modifier,
            lcColors = lcColors,
            defaultColors = defaultColors,
        )
    }
}

@Composable
private fun DuaDetailContent(
    toolTitle: String,
    state: DuaUiState,
    language: String,
    actions: DuaActions,
    expanded: Boolean,
    compact: Boolean,
    onClose: () -> Unit,
    modifier: Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    val listState = remember {
        LazyListState(
            firstVisibleItemIndex = 0,
            firstVisibleItemScrollOffset = 0,
        )
    }
    val scrollbar = rememberSoftScrollbarSettings()
    val scope = rememberCoroutineScope()

    val detail = state.selectedDetail
    val selectedItem = detail?.duaItem ?: state.selectedItem

    val favorite =
        selectedItem?.id?.let {
            it in state.favorites
        } ?: false

    val title =
        selectedItem?.displayTitle(language)
            ?: toolTitle

    var headerBottom by remember {
        mutableStateOf<Float?>(null)
    }

    var groupTitleBottom by remember {
        mutableStateOf<Float?>(null)
    }

    val showToolbarTitle by remember(listState, detail != null) {
        derivedStateOf {
            when {
                // No readable content.
                detail == null -> true

                // The entire group heading has left the viewport.
                listState.firstVisibleItemIndex > 0 -> true

                // The main title has passed the toolbar.
                else -> {
                    val header = headerBottom
                    val groupTitle = groupTitleBottom

                    header != null &&
                            groupTitle != null &&
                            groupTitle <= header
                }
            }
        }
    }

    val horizontalPadding =
        if (compact) 12.dp else 16.dp

    Column(modifier) {

        DuaDetailHeader(
            title = title,

            showTitle = showToolbarTitle,

            modifier = Modifier.onGloballyPositioned {
                headerBottom =
                    it.positionInRoot().y + it.size.height
            },

            language = language,
            favorite = favorite,
            hasSelection = selectedItem != null,
            refreshing = state.isDetailRefreshing,
            expanded = expanded,

            onToggleFavorite = {
                selectedItem?.id?.let(
                    actions.onToggleFavorite
                )
            },

            onRefresh = actions.onRefreshDetail,

            onScrollToTop = {
                if (detail != null) {
                    scope.launch {
                        listState.animateScrollToItem(0)
                    }
                }
            },

            onClose = onClose,
            colors = lcColors,
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            when {
                !state.hasSelection -> {
                    DuaEmpty(
                        message = tr(
                            language = language,
                            en = "Choose a supplication",
                            id = "Pilih kelompok doa",
                            ar = "اختر دعاءً",
                            ms = "Pilih kumpulan doa",
                            ur = "دعا منتخب کریں",
                            hi = "दुआ चुनें",
                        ),
                        colors = lcColors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                detail == null &&
                        state.isDetailRefreshing -> {

                    DuaLoading(
                        language = language,
                        colors = lcColors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                detail == null &&
                        state.hasDetailError -> {

                    DuaError(
                        message = state.detailError,
                        language = language,
                        refreshing = state.isDetailRefreshing,
                        onRetry = actions.onRefreshDetail,
                        colors = lcColors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                detail == null &&
                        state.isDetailInitialLoading -> {

                    DuaLoading(
                        language = language,
                        colors = lcColors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                detail != null -> {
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
                                    if (compact) 10.dp else 16.dp
                                ),
                        ) {
                            item(
                                key = "group-${detail.slug}",
                                contentType = "group-heading",
                            ) {
                                DuaGroupHeading(
                                    item = detail.duaItem,
                                    count = detail.count,
                                    language = language,
                                    compact = compact,
                                    colors = lcColors,
                                    onTitlePositionChanged = { bottom ->
                                        groupTitleBottom = bottom
                                    },
                                )
                            }

                            if (state.detailError != null) {
                                item(key = "detail-notice") {
                                    DuaContentNotice(
                                        language = language,
                                        fallback =
                                            state.isDetailFallback,
                                        refreshing =
                                            state.isDetailRefreshing,
                                        onRetry =
                                            actions.onRefreshDetail,
                                        colors = lcColors,
                                    )
                                }
                            }

                            itemsIndexed(
                                items = detail.duas,
                                key = { _, dua ->
                                    dua.id
                                },
                                contentType = { _, _ ->
                                    "dua-reading-card"
                                },
                            ) { index, dua ->

                                DuaReadingCard(
                                    dua = dua,
                                    position = index + 1,
                                    total = detail.count,
                                    language = language,
                                    compact = compact,
                                    colors = defaultColors,
                                )
                            }
                        }
                    }
                }

                else -> {
                    DuaEmpty(
                        message = tr(
                            language = language,
                            en = "No supplication content",
                            id = "Bacaan doa belum tersedia",
                            ar = "محتوى الدعاء غير متاح",
                            ms = "Bacaan doa belum tersedia",
                            ur = "دعا کا مواد دستیاب نہیں",
                            hi = "दुआ की सामग्री उपलब्ध नहीं है",
                        ),
                        colors = lcColors,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Refresh does not hide readable content.
            if (
                state.isDetailRefreshing &&
                detail != null
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(2.dp),
                    color = lcColors.primary,
                    trackColor = lcColors.primary.copy(
                        alpha = 0.12f,
                    ),
                )
            }
        }
    }
}

@Composable
private fun DuaDetailHeader(
    title: String,
    language: String,
    favorite: Boolean,
    hasSelection: Boolean,
    refreshing: Boolean,
    expanded: Boolean,
    onToggleFavorite: () -> Unit,
    onRefresh: () -> Unit,
    onScrollToTop: () -> Unit,
    onClose: () -> Unit,
    colors: ColorScheme,
    showTitle: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val titleAlpha by animateFloatAsState(
        targetValue = if (showTitle) 1f else 0f,
        animationSpec = tween(
            durationMillis = 180,
        ),
        label = "duaToolbarTitleAlpha",
    )

    Row(
        modifier = modifier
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
                                    enabled = showTitle,
                                    onClickLabel = tr(
                                        language = language,
                                        en = "Scroll to top",
                                        id = "Kembali ke atas",
                                        ar = "العودة إلى الأعلى",
                                        ms = "Kembali ke atas",
                                        ur = "اوپر جائیں",
                                        hi = "ऊपर जाएँ",
                                    ),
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

        IconButton(
            onClick = onToggleFavorite,
            enabled = hasSelection,
        ) {
            Icon(
                imageVector = if (favorite) {
                    Icons.Default.Favorite
                } else {
                    Icons.Outlined.FavoriteBorder
                },
                contentDescription = duaFavoriteLabel(
                    favorite = favorite,
                    language = language,
                ),
                tint = if (favorite) {
                    colors.primary
                } else {
                    colors.onSurfaceVariant
                },
            )
        }

        IconButton(
            onClick = onRefresh,
            enabled = hasSelection && !refreshing,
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
private fun DuaGroupHeading(
    item: DuaItem,
    count: Int,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
    onTitlePositionChanged: (Float) -> Unit = {},
) {
    val description = item.description(language)
        ?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 4.dp,
                vertical = if (compact) 4.dp else 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        DuaCoverImage(
            image = item.image,
            compact = compact,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        Text(
            text = item.displayTitle(language),
            style = if (compact) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.headlineSmall
            },
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.onGloballyPositioned {
                onTitlePositionChanged(
                    it.positionInRoot().y + it.size.height
                )
            },
        )

        Text(
            text = duaReadingCountLabel(
                count = count,
                language = language,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )

        if (description != null) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDirection = TextDirection.Content,
                ),
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DuaCoverImage(
    image: String?,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val imageUrl = image
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?: return

    val context = LocalContext.current

    var loadFailed by remember(imageUrl) {
        mutableStateOf(false)
    }

    if (loadFailed) return

    val request = remember(context, imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .build()
    }

    AsyncImage(
        model = request,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        onError = {
            loadFailed = true
        },
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(
                if (compact) 3f else 16f / 9f
            )
            .clip(RoundedCornerShape(24.dp)),
    )
}
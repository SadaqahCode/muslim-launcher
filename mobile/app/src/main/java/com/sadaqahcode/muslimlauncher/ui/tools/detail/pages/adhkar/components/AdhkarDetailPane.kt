package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.AdhkarUiState
import com.sadaqahcode.muslimlauncher.util.tr
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
internal fun AdhkarDetailPane(
    toolTitle: String,
    state: AdhkarUiState,
    language: String,
    showSidebar: Boolean,
    scrollRequest: AdhkarScrollRequest?,
    onScrollRequestConsumed: (AdhkarScrollRequest) -> Unit,
    onSelectTimeSlot: (AdhkarTimeSlot) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenList: (() -> Unit)?,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    BoxWithConstraints(modifier) {
        val compact = maxHeight < 400.dp

        key(state.timeSlot) {
            AdhkarReaderContent(
                toolTitle = toolTitle,
                state = state,
                language = language,
                compact = compact,
                showSidebar = showSidebar,
                scrollRequest = scrollRequest,
                onScrollRequestConsumed = onScrollRequestConsumed,
                onSelectTimeSlot = onSelectTimeSlot,
                onToggleFavorite = onToggleFavorite,
                onRefresh = onRefresh,
                onOpenList = onOpenList,
                onClose = onClose,
                lcColors = lcColors,
                defaultColors = defaultColors,
            )
        }
    }
}

@Composable
private fun AdhkarReaderContent(
    toolTitle: String,
    state: AdhkarUiState,
    language: String,
    compact: Boolean,
    showSidebar: Boolean,
    scrollRequest: AdhkarScrollRequest?,
    onScrollRequestConsumed: (AdhkarScrollRequest) -> Unit,
    onSelectTimeSlot: (AdhkarTimeSlot) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onRefresh: () -> Unit,
    onOpenList: (() -> Unit)?,
    onClose: () -> Unit,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()
    val scope = rememberCoroutineScope()

    // Always preserve backend reading order.
    // Favorites only affect the sidebar.
    val items = state.activeItems

    val showSelector = !showSidebar

    val showOfflineNotice =
        state.error != null && state.items.isNotEmpty()

    // Additional lazy items before the reading cards.
    val leadingItems =
        (if (showSelector) 1 else 0) +
                (if (showOfflineNotice) 1 else 0)

    // Explicit sidebar navigation.
    LaunchedEffect(
        scrollRequest,
        items,
        leadingItems,
    ) {
        val request = scrollRequest
            ?: return@LaunchedEffect

        if (request.timeSlot != state.timeSlot) {
            onScrollRequestConsumed(request)
            return@LaunchedEffect
        }

        val index = items.indexOfFirst {
            it.id == request.id
        }

        if (index >= 0) {
            listState.scrollToItem(
                index = index + leadingItems,
            )
        }

        onScrollRequestConsumed(request)
    }

    val horizontalPadding =
        if (compact) 12.dp else 16.dp

    val itemSpacing =
        if (compact) 10.dp else 16.dp

    Column(Modifier.fillMaxSize()) {

        AdhkarHeader(
            toolTitle = toolTitle,
            slotLabel = state.timeSlot.label(language),
            language = language,
            refreshing = state.isRefreshing,
            showSidebar = showSidebar,
            onRefresh = onRefresh,
            onOpenList = onOpenList,
            onScrollToTop = {
                scope.launch {
                    listState.scrollToItem(0)
                }
            },
            onClose = onClose,
            colors = lcColors,
            compact = compact,
        )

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
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 4.dp,
                    bottom = if (compact) 12.dp else 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(
                    itemSpacing,
                ),
            ) {

                // Scrollable time slot selector.
                if (showSelector) {
                    item(
                        key = "time-slot-selector",
                        contentType = "selector",
                    ) {
                        AdhkarTimeSlotSelector(
                            selected = state.timeSlot,
                            morningCount = state.morningCount,
                            eveningCount = state.eveningCount,
                            language = language,
                            onSelect = onSelectTimeSlot,
                            colors = defaultColors,
                        )
                    }
                }

                // Notice is also scrollable, not fixed.
                if (showOfflineNotice) {
                    item(
                        key = "offline-notice",
                        contentType = "notice",
                    ) {
                        AdhkarOfflineNotice(
                            language = language,
                            refreshing = state.isRefreshing,
                            onRetry = onRefresh,
                            colors = lcColors,
                        )
                    }
                }

                if (items.isEmpty()) {
                    item(key = "empty-content") {
                        Box(
                            modifier = Modifier
                                .fillParentMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = tr(
                                    language = language,
                                    en = "No remembrance available",
                                    id = "Tidak ada bacaan zikir",
                                    ar = "لا توجد أذكار متاحة",
                                    ms = "Tiada bacaan zikir",
                                    ur = "کوئی ذکر دستیاب نہیں",
                                    hi = "कोई ज़िक्र उपलब्ध नहीं है",
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = lcColors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                // Entire active morning or evening catalogue.
                itemsIndexed(
                    items = items,
                    key = { _, item -> item.id },
                    contentType = { _, _ -> "adhkar-reading" },
                ) { index, item ->

                    AdhkarReadingCard(
                        item = item,
                        position = index + 1,
                        language = language,
                        favorite = item.id in state.favorites,
                        onToggleFavorite = {
                            onToggleFavorite(item.id)
                        },
                        colors = defaultColors,
                        compact = compact,
                    )
                }
            }
        }
    }
}

@Composable
private fun AdhkarOfflineNotice(
    language: String,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = tr(
                language = language,
                en = "Showing available offline content",
                id = "Menampilkan bacaan offline",
                ar = "عرض المحتوى المتاح دون اتصال",
                ms = "Memaparkan bacaan luar talian",
                ur = "آف لائن مواد دکھایا جا رہا ہے",
                hi = "ऑफ़लाइन सामग्री दिखाई जा रही है",
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        TextButton(
            onClick = onRetry,
            enabled = !refreshing,
        ) {
            Text(
                text = tr(
                    language = language,
                    en = "Retry",
                    id = "Coba lagi",
                    ar = "إعادة المحاولة",
                    ms = "Cuba lagi",
                    ur = "دوبارہ کوشش کریں",
                    hi = "फिर कोशिश करें",
                ),
                color = colors.primary,
            )
        }
    }
}
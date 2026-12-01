package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.countdown.CountdownEvent
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthLargeScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarLayout
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.CountdownActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.countdown.CountdownUiState
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun CountdownBody(
    toolTitle: String,
    state: CountdownUiState,
    language: String,
    actions: CountdownActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    var selectedEventId by rememberSaveable(
        state.selectedCalendarId,
    ) {
        mutableStateOf<String?>(null)
    }

    var pastExpanded by rememberSaveable {
        mutableStateOf(true)
    }

    val selectedEvent = state.events.firstOrNull {
        it.id == selectedEventId
    }

    val onEventClick: (CountdownEvent) -> Unit = {
        selectedEventId = it.id
    }

    val isTablet = screen.isTablet

    val permanentSidebar =
        isTablet && screen.isLargeLandscape

    val contentMaxWidth = if (screen.isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    val onTogglePast: () -> Unit = {
        pastExpanded = !pastExpanded
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize(),
        ) {
            if (permanentSidebar) {
                AdaptiveSidebarLayout(
                    isTablet = isTablet,
                    permanentSidebar = permanentSidebar,
                    drawerOpen = false,
                    onDrawerClose = {},
                    gesturesEnabled = false,
                    sidebarWidth = 320.dp,
                    sidebarWindowInsets = WindowInsets.systemBars,
                    contentWindowInsets = WindowInsets(0),

                    sidebarContent = {
                        CountdownSidebar(
                            state = state,
                            language = language,
                            actions = actions,
                            onEventClick = onEventClick,
                            colors = defaultColors,
                            modifier = Modifier.fillMaxSize(),
                        )
                    },

                    content = {
                        CountdownContentPane(
                            toolTitle = toolTitle,
                            state = state,
                            language = language,
                            actions = actions,
                            onClose = onClose,
                            screen = screen,
                            permanentSidebar = true,
                            pastExpanded = pastExpanded,
                            onTogglePast = onTogglePast,
                            onEventClick = onEventClick,
                            lcColors = lcColors,
                            defaultColors = defaultColors,
                            modifier = Modifier
                                .fillMaxSize()
                                .safeDrawingPadding(),
                        )
                    },
                )
            } else {
                CountdownContentPane(
                    toolTitle = toolTitle,
                    state = state,
                    language = language,
                    actions = actions,
                    onClose = onClose,
                    screen = screen,
                    permanentSidebar = false,
                    pastExpanded = pastExpanded,
                    onTogglePast = onTogglePast,
                    onEventClick = onEventClick,
                    lcColors = lcColors,
                    defaultColors = defaultColors,
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                )
            }
        }
    }

    selectedEvent?.let { event ->
        CountdownEventInfo(
            event = event,
            calendar = state.selectedCalendar,
            state = state,
            language = language,
            onDismiss = {
                selectedEventId = null
            },
            colors = defaultColors,
        )
    }
}

// ──────────────────────────────────────────────
// Permanent sidebar
// ──────────────────────────────────────────────

@Composable
private fun CountdownSidebar(
    state: CountdownUiState,
    language: String,
    actions: CountdownActions,
    onEventClick: (CountdownEvent) -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val compact = maxHeight < 400.dp

        val horizontalPadding =
            if (compact) 12.dp else 16.dp

        CountdownScroll(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = horizontalPadding,
                ),
            compact = compact,
        ) {
            if (state.calendars.isNotEmpty()) {
                item(key = "calendar") {
                    CountdownCalendarSelector(
                        calendars = state.calendars,
                        selectedCalendar = state.selectedCalendar,
                        language = language,
                        compact = compact,
                        onSelect = actions.onSelectCalendar,
                        colors = colors,
                    )
                }
            }

            if (state.detail != null) {
                item(key = "hero") {
                    CountdownHero(
                        state = state,
                        language = language,
                        compact = compact,
                        onEventClick = onEventClick,
                        colors = colors,
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Main content pane
// ──────────────────────────────────────────────

@Composable
private fun CountdownContentPane(
    toolTitle: String,
    state: CountdownUiState,
    language: String,
    actions: CountdownActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    permanentSidebar: Boolean,
    pastExpanded: Boolean,
    onTogglePast: () -> Unit,
    onEventClick: (CountdownEvent) -> Unit,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val mobileLandscape =
            !screen.isTablet && maxWidth > maxHeight

        val compact =
            maxHeight < 400.dp

        val horizontalPadding =
            if (compact) 12.dp else 16.dp

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            CountdownHeader(
                toolTitle = toolTitle,
                language = language,
                refreshing = state.isRefreshing,
                onRefresh = actions.onRefresh,
                onClose = onClose,
                colors = lcColors,
                showSidebar = permanentSidebar,
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {

                    // ──────────────────────────────
                    // Calendar loading / error
                    // ──────────────────────────────

                    state.calendars.isEmpty() -> {
                        if (state.isCalendarsLoading) {
                            CountdownLoading(
                                colors = lcColors,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            CountdownError(
                                message = state.calendarsError
                                    ?: tr(
                                        language = language,
                                        en = "No calendars available",
                                        id = "Belum ada kalender tersedia",
                                        ar = "لا توجد تقاويم متاحة",
                                        ms = "Tiada kalendar tersedia",
                                        ur = "کوئی کیلنڈر دستیاب نہیں",
                                        hi = "कोई कैलेंडर उपलब्ध नहीं है",
                                    ),
                                language = language,
                                refreshing = state.isRefreshing,
                                onRetry = actions.onRetryCalendars,
                                colors = lcColors,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    // ──────────────────────────────
                    // Detail loading / error
                    // ──────────────────────────────

                    state.detail == null -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = horizontalPadding,
                                ),
                        ) {
                            if (!permanentSidebar) {
                                CountdownCalendarSelector(
                                    calendars = state.calendars,
                                    selectedCalendar =
                                        state.selectedCalendar,
                                    language = language,
                                    compact = compact,
                                    onSelect =
                                        actions.onSelectCalendar,
                                    colors = defaultColors,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                if (state.isDetailLoading) {
                                    CountdownLoading(
                                        colors = lcColors,
                                        modifier =
                                            Modifier.fillMaxSize(),
                                    )
                                } else {
                                    CountdownError(
                                        message = state.detailError
                                            ?: tr(
                                                language = language,
                                                en = "Countdown events are unavailable",
                                                id = "Data hitung mundur belum tersedia",
                                                ar = "بيانات العد التنازلي غير متاحة",
                                                ms = "Data kira detik belum tersedia",
                                                ur = "الٹی گنتی کی معلومات دستیاب نہیں",
                                                hi = "काउंटडाउन की जानकारी उपलब्ध नहीं है",
                                            ),
                                        language = language,
                                        refreshing = state.isRefreshing,
                                        onRetry = actions.onRetryDetail,
                                        colors = lcColors,
                                        modifier =
                                            Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }

                    // ──────────────────────────────
                    // Tablet large
                    // ──────────────────────────────

                    permanentSidebar -> {
                        CountdownScroll(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = horizontalPadding,
                                ),
                            compact = compact,
                        ) {
                            item(key = "events") {
                                CountdownEventList(
                                    state = state,
                                    language = language,
                                    compact = compact,
                                    pastExpanded = pastExpanded,
                                    onTogglePast = onTogglePast,
                                    onEventClick = onEventClick,
                                    lcColors = lcColors,
                                    defaultColors = defaultColors,
                                )
                            }
                        }
                    }

                    // ──────────────────────────────
                    // Mobile landscape
                    // ──────────────────────────────

                    mobileLandscape -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = horizontalPadding,
                                ),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp),
                        ) {
                            CountdownCalendarSelector(
                                calendars = state.calendars,
                                selectedCalendar =
                                    state.selectedCalendar,
                                language = language,
                                compact = true,
                                onSelect =
                                    actions.onSelectCalendar,
                                colors = defaultColors,
                            )

                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.spacedBy(16.dp),
                            ) {
                                CountdownScroll(
                                    modifier = Modifier.weight(1f),
                                    compact = true,
                                ) {
                                    item(key = "hero") {
                                        CountdownHero(
                                            state = state,
                                            language = language,
                                            compact = true,
                                            onEventClick = onEventClick,
                                            colors = lcColors,
                                        )
                                    }
                                }

                                CountdownScroll(
                                    modifier = Modifier.weight(1f),
                                    compact = true,
                                ) {
                                    item(key = "events") {
                                        CountdownEventList(
                                            state = state,
                                            language = language,
                                            compact = true,
                                            pastExpanded = pastExpanded,
                                            onTogglePast = onTogglePast,
                                            onEventClick = onEventClick,
                                            lcColors = lcColors,
                                            defaultColors = defaultColors,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ──────────────────────────────
                    // Portrait
                    // ──────────────────────────────

                    else -> {
                        CountdownScroll(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = horizontalPadding,
                                ),
                            compact = compact,
                        ) {
                            item(key = "calendar") {
                                CountdownCalendarSelector(
                                    calendars = state.calendars,
                                    selectedCalendar =
                                        state.selectedCalendar,
                                    language = language,
                                    compact = compact,
                                    onSelect =
                                        actions.onSelectCalendar,
                                    colors = defaultColors,
                                )
                            }

                            item(key = "hero") {
                                CountdownHero(
                                    state = state,
                                    language = language,
                                    compact = compact,
                                    onEventClick = onEventClick,
                                    colors = lcColors,
                                )
                            }

                            item(key = "events") {
                                CountdownEventList(
                                    state = state,
                                    language = language,
                                    compact = compact,
                                    pastExpanded = pastExpanded,
                                    onTogglePast = onTogglePast,
                                    onEventClick = onEventClick,
                                    lcColors = lcColors,
                                    defaultColors = defaultColors,
                                )
                            }
                        }
                    }
                }

                // Preserve existing content during refresh.

                if (
                    state.isRefreshing &&
                    state.calendars.isNotEmpty()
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
}

// ──────────────────────────────────────────────
// Scrolling
// ──────────────────────────────────────────────

@Composable
private fun CountdownScroll(
    compact: Boolean,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()

    LazyColumnScrollbar(
        state = listState,
        settings = scrollbar,
        modifier = modifier,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = if (compact) 12.dp else 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 10.dp else 16.dp,
            ),
            content = content,
        )
    }
}

// ──────────────────────────────────────────────
// Loading and error
// ──────────────────────────────────────────────

@Composable
private fun CountdownLoading(
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = colors.primary,
        )
    }
}

@Composable
private fun CountdownError(
    message: String,
    language: String,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            TextButton(
                onClick = onRetry,
                enabled = !refreshing,
            ) {
                Text(
                    text = tr(
                        language = language,
                        en = "Try again",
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
}
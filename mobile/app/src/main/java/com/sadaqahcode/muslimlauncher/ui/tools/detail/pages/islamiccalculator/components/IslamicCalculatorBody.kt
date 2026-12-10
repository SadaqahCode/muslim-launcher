package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthLargeScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarLayout
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarMode
import com.sadaqahcode.muslimlauncher.ui.components.AdaptiveSidebarRoute
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState

@Composable
fun IslamicCalculatorBody(
    toolTitle: String,
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    onClose: () -> Unit,
    screen: ScreenLayout,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    var detailEntryId by rememberSaveable {
        mutableIntStateOf(0)
    }

    var route by rememberSaveable {
        mutableStateOf(AdaptiveSidebarRoute.List)
    }

    val focusManager = LocalFocusManager.current

    val keyboardController =
        LocalSoftwareKeyboardController.current

    var showCurrencyPicker by rememberSaveable { mutableStateOf(false) }
    val currencyAction: @Composable () -> Unit = {
        CalculatorCurrencyAction(
            currency = state.currency,
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                showCurrencyPicker = true
            },
            colors = lcColors,
        )
    }

    val expanded =
        screen.isTablet && screen.isLargeLandscape

    val contentMaxWidth = if (screen.isLargeLandscape) {
        PageMaxWidthLargeScreen
    } else {
        PageMaxWidthScreen
    }

    // ──────────────────────────────────────────────
    // Initial selection
    // ──────────────────────────────────────────────

    LaunchedEffect(expanded, state.selectedType, route) {

        if (state.selectedType == null) {

            if (expanded) {

                actions.onSelectFirst()

            } else if (route == AdaptiveSidebarRoute.Detail) {

                route = AdaptiveSidebarRoute.List
            }
        }
    }

    // ──────────────────────────────────────────────
    // Navigation
    // ──────────────────────────────────────────────

    val onPick: (IslamicCalculatorType) -> Unit = { type ->

        focusManager.clearFocus()
        keyboardController?.hide()

        // Reset detail scroll on a new navigation entry.
        if (!expanded || state.selectedType != type) {
            detailEntryId++
        }

        actions.onSelect(type)

        route = AdaptiveSidebarRoute.Detail
    }

    val onDetailBack: () -> Unit = {

        focusManager.clearFocus()
        keyboardController?.hide()

        if (expanded) {

            onClose()

        } else {

            route = AdaptiveSidebarRoute.List
        }
    }

    // ──────────────────────────────────────────────
    // Content
    // ──────────────────────────────────────────────

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = contentMaxWidth)
                .fillMaxSize(),
        ) {
            AdaptiveSidebarLayout(
                isTablet = screen.isTablet,
                permanentSidebar = expanded,

                // Not used in ListDetail mode.
                drawerOpen = false,
                onDrawerClose = {},
                gesturesEnabled = false,

                mode = AdaptiveSidebarMode.ListDetail,
                route = route,
                onRouteChange = { newRoute ->

                    if (newRoute == AdaptiveSidebarRoute.List) {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }

                    route = newRoute
                },

                sidebarWidth = 320.dp,

                sidebarWindowInsets = WindowInsets.safeDrawing,

                contentWindowInsets = WindowInsets(0),

                sidebarContent = {

                    IslamicCalculatorGrid(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        expanded = expanded,
                        onPick = onPick,
                        onClose = onClose,
                        modifier = Modifier.fillMaxSize(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                        currencyAction = currencyAction,
                    )
                },

                content = {

                    IslamicCalculatorDetailPane(
                        toolTitle = toolTitle,
                        state = state,
                        language = language,
                        actions = actions,
                        expanded = expanded,
                        detailEntryId = detailEntryId,
                        onClose = onDetailBack,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .imePadding(),
                        lcColors = lcColors,
                        defaultColors = defaultColors,
                        currencyAction = currencyAction,
                    )
                },
            )
        }
    }

    CalculatorCurrencyPicker(
        visible = showCurrencyPicker,
        currency = state.currency,
        defaultCurrency = state.defaultCurrency,
        hasCurrencyOverride = state.preferences.currency != null,
        onDismiss = { showCurrencyPicker = false },
        onCurrencyChange = actions.onCurrencyChange,
        language = language,
        colors = defaultColors,
    )
}
package com.sadaqahcode.muslimlauncher.ui.calendar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.ui.common.layout.AppBarPage
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenTopPadding
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.ScrimBottomSheet
import com.sadaqahcode.muslimlauncher.ui.components.SetupFeedbackFooter
import com.sadaqahcode.muslimlauncher.ui.components.SetupPreferenceField
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.theme.ProvideLegibleColors
import com.sadaqahcode.muslimlauncher.util.AppLinks
import com.sadaqahcode.muslimlauncher.util.AppUtils
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonPrimitive
import my.nanihadesuka.compose.LazyColumnScrollbar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarSetupScreen(
    onBack: () -> Unit,
    onOpenLocation: () -> Unit,
    viewModel: CalendarSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle(initialValue = UserSettings())
    val textScale = userSettings.textSize
    val languageCode = userSettings.language.code
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val screen = rememberScreenLayout()
    val showFooterSurface = screen.widthDp.dp <= PageMaxWidthScreen
    val title = stringResource(
        if (viewModel.kind == CalendarKind.Salat) R.string.calendar_salat else R.string.calendar_hijri,
    )
    val activeSource by viewModel.activeSource.collectAsStateWithLifecycle()
    var selectingProvider by rememberSaveable { mutableStateOf(false) }
    var selectingOption by rememberSaveable { mutableStateOf<String?>(null) }
    val provider = state.provider
    val locationReady = state.location?.countryCode != null && state.year != null

    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()
    val snackbarHost = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val linkError = stringResource(R.string.error_open_link)
    CalendarSetupNotices(viewModel, snackbarHost, onOpenLocation)

    fun openProviderFeedback() {
        val baseUrl = if (viewModel.kind == CalendarKind.Salat) {
            AppLinks.CONTRIBUTE_SALAT
        } else {
            AppLinks.CONTRIBUTE_HIJRI
        }

        val finalUrl = "$baseUrl?lang=$languageCode"

        if (!AppUtils.openLink(context, finalUrl)) {
            scope.launch {
                snackbarHost.showLauncherSnackbar(linkError, LauncherSnackbarType.Error)
            }
        }
    }

    BackHandler(enabled = state.isApplying) {}
    ProvideLegibleColors(wallpaperIsDark = false, adaptToWallpaper = false, needsHalo = false) {
        AppBarPage(
            title = {
                Text(
                    text = title,
                    style = textScale.scaled(typography.titleLarge),
                    color = colors.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack, enabled = !state.isApplying) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBackIos,
                        contentDescription = stringResource(R.string.location_setup_back),
                    )
                }
            },
            useCollapsingBar = !screen.isLandscape || screen.isLargeLandscape,
            paddingTop = ScreenTopPadding.resolve(screen),
            paddingTopEnabled = userSettings.paddingTopEnabled,
            wrapperModifier = Modifier.background(colors.background),
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
            snackbarHost = { LauncherSnackbarHost(snackbarHost) },
            bottomBar = {
                if (provider != null) {
                    Surface(
                        color = if (showFooterSurface) colors.surface else Color.Transparent,
                        tonalElevation = if (showFooterSurface) 2.dp else 0.dp,
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Button(
                                onClick = viewModel::apply,
                                enabled = state.canApply,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(
                                        if (state.isApplying) R.string.calendar_loading else R.string.calendar_apply,
                                    ),
                                    style = textScale.scaled(typography.labelLarge),
                                )
                            }
                        }
                    }
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumnScrollbar(state = listState, settings = scrollbar) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (state.isLoading && state.location == null) return@LazyColumn
                        item {
                            SetupPreferenceField(
                                icon = Icons.Outlined.Place,
                                label = stringResource(R.string.location_setup_title),
                                value = state.location?.name ?: state.location?.countryCode,
                                supportingText = state.location?.timezone,
                                textScale = textScale,
                                enabled = !state.isApplying,
                                onClick = onOpenLocation,
                            )
                        }
                        activeSource?.let { source ->
                            item {
                                Text(
                                    text = source.localizedLabel(),
                                    style = textScale.scaled(typography.bodySmall),
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                        if (!locationReady) {
                            item {
                                Text(
                                    text = stringResource(R.string.calendar_location_required),
                                    style = textScale.scaled(typography.bodyMedium),
                                    color = colors.onSurface,
                                )
                            }
                        }
                        when {
                            state.isLoading -> Unit
                            state.providerLoadFailed -> item {
                                TextButton(onClick = viewModel::retryProviders) {
                                    Text(
                                        text = stringResource(R.string.location_setup_retry),
                                        style = textScale.scaled(typography.labelLarge),
                                    )
                                }
                            }
                            state.providers.isEmpty() && locationReady -> item {
                                Text(
                                    text = stringResource(R.string.calendar_no_providers),
                                    style = textScale.scaled(typography.bodyMedium),
                                    color = colors.onSurface,
                                )
                            }
                            state.providers.isNotEmpty() -> {
                                item {
                                    SetupPreferenceField(
                                        icon = Icons.Outlined.Storage,
                                        label = stringResource(R.string.calendar_provider),
                                        value = provider?.name,
                                        supportingText = provider?.description,
                                        textScale = textScale,
                                        enabled = !state.isApplying,
                                        onClick = { selectingProvider = true },
                                    )
                                }
                                provider?.options?.forEach { (key, options) ->
                                    item(key = key) {
                                        val value = state.configuration[key]
                                        val chosen = options.firstOrNull { it.id == value }
                                        val supported = state.year?.let { year -> options.any { it.supports(year) } } == true
                                        SetupPreferenceField(
                                            icon = Icons.Outlined.Tune,
                                            label = optionLabel(key),
                                            value = chosen?.name ?: (value as? JsonPrimitive)?.content,
                                            supportingText = if (state.year?.let { chosen?.supports(it) } == false) {
                                                stringResource(R.string.calendar_rule_unavailable)
                                            } else null,
                                            textScale = textScale,
                                            enabled = supported && !state.isApplying,
                                            onClick = { selectingOption = key },
                                        )
                                    }
                                }
                            }
                        }
                        state.coverage?.let { coverage ->
                            item {
                                Text(
                                    stringResource(
                                        if (coverage.complete) R.string.calendar_cached else R.string.calendar_partial,
                                        coverage.start.toString(),
                                        coverage.end.toString(),
                                    ),
                                    style = textScale.scaled(typography.bodyMedium),
                                    color = colors.onSurface,
                                )
                            }
                        }
                        item(key = "calendar_provider_feedback") {
                            CalendarProviderFooter(
                                kind = viewModel.kind,
                                textScale = textScale,
                                enabled = !state.isApplying,
                                onFeedback = ::openProviderFeedback,
                            )
                        }
                    }
                }
                if (state.isLoading) {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
            }
        }
    }

    if (selectingProvider && state.providers.isNotEmpty()) {
        ScrimBottomSheet(onDismiss = { selectingProvider = false }, heightFraction = 0.75f) {
            Text(
                stringResource(R.string.calendar_provider),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = textScale.scaled(typography.titleLarge),
                color = colors.onSurface,
            )
            val providerListState = rememberLazyListState()
            LazyColumnScrollbar(
                state = providerListState,
                settings = scrollbar,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                LazyColumn(state = providerListState, modifier = Modifier.fillMaxSize()) {
                    items(state.providers, key = { it.id }) { option ->
                        CalendarOptionRow(
                            title = option.name,
                            detail = option.description,
                            selected = option.id == provider?.id,
                            textScale = textScale,
                        ) {
                            viewModel.selectProvider(option)
                            selectingProvider = false
                        }
                    }
                }
            }
        }
    }

    val optionKey = selectingOption
    val year = state.year
    if (optionKey != null && provider != null && year != null) {
        val options = provider.options[optionKey].orEmpty().filter { it.supports(year) }
        ScrimBottomSheet(onDismiss = { selectingOption = null }, heightFraction = 0.75f) {
            Text(
                optionLabel(optionKey),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = textScale.scaled(typography.titleLarge),
                color = colors.onSurface,
            )
            val optionListState = rememberLazyListState()
            LazyColumnScrollbar(
                state = optionListState,
                settings = scrollbar,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
                LazyColumn(state = optionListState, modifier = Modifier.fillMaxSize()) {
                    items(options) { option ->
                        CalendarOptionRow(
                            title = option.name,
                            detail = null,
                            selected = option.id == state.configuration[optionKey],
                            textScale = textScale,
                        ) {
                            viewModel.selectOption(optionKey, option.id)
                            selectingOption = null
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarProviderFooter(
    kind: CalendarKind,
    textScale: AppTextSize,
    enabled: Boolean,
    onFeedback: () -> Unit,
) {
    SetupFeedbackFooter(
        description = stringResource(
            when (kind) {
                CalendarKind.Salat -> R.string.calendar_feedback_salat
                CalendarKind.Hijri -> R.string.calendar_feedback_hijri
            },
        ),
        actionLabel = stringResource(R.string.calendar_feedback_action),
        textScale = textScale,
        enabled = enabled,
        onFeedback = onFeedback,
    )
}

@Composable
private fun CalendarSetupNotices(
    viewModel: CalendarSetupViewModel,
    snackbarHost: SnackbarHostState,
    onOpenLocation: () -> Unit,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val resources by rememberUpdatedState(LocalResources.current)
    val openLocation by rememberUpdatedState(onOpenLocation)
    val isSalat = viewModel.kind == CalendarKind.Salat
    LaunchedEffect(lifecycle, viewModel, snackbarHost) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.notices.collect { notice ->
                val (message, type, action) = when (notice) {
                    CalendarSetupNotice.ProviderLoadFailed -> Triple(
                        R.string.calendar_provider_error, LauncherSnackbarType.Error, viewModel::retryProviders,
                    )
                    CalendarSetupNotice.CachedProviders -> Triple(
                        R.string.calendar_provider_cached_warning, LauncherSnackbarType.Warning, viewModel::retryProviders,
                    )
                    CalendarSetupNotice.ApplyFailed -> Triple(
                        if (isSalat) R.string.calendar_salat_apply_error else R.string.calendar_apply_error,
                        LauncherSnackbarType.Error,
                        viewModel::apply,
                    )
                    CalendarSetupNotice.SalatLocationNotResolved -> Triple(
                        R.string.calendar_salat_location_not_resolved,
                        LauncherSnackbarType.Error,
                        openLocation,
                    )
                    CalendarSetupNotice.Saved -> Triple(
                        if (isSalat) R.string.calendar_salat_saved_notice else R.string.calendar_saved_notice,
                        LauncherSnackbarType.Success,
                        null,
                    )
                    CalendarSetupNotice.PartialSaved -> Triple(
                        if (isSalat) R.string.calendar_salat_partial_notice else R.string.calendar_partial_notice,
                        LauncherSnackbarType.Warning,
                        null,
                    )
                }
                snackbarHost.showLauncherSnackbar(
                    message = resources.getString(message),
                    type = type,
                    actionLabel = when {
                        action == null -> null
                        notice == CalendarSetupNotice.SalatLocationNotResolved ->
                            resources.getString(R.string.location_setup_title)
                        else -> resources.getString(R.string.location_setup_retry)
                    },
                    onAction = action,
                )
            }
        }
    }
}

@Composable
private fun optionLabel(key: String): String = when (key) {
    "method", "calculationMethod" -> stringResource(R.string.calendar_method)
    "asrMethod" -> stringResource(R.string.calendar_asr)
    "highLatitudeRule" -> stringResource(R.string.calendar_high_latitude)
    "timezone" -> stringResource(R.string.calendar_timezone)
    else -> key
}

@Composable
private fun CalendarOptionRow(
    title: String,
    detail: String?,
    selected: Boolean,
    textScale: AppTextSize,
    onClick: () -> Unit,
) {
    val typography = MaterialTheme.typography
    ListItem(
        headlineContent = { Text(title, style = textScale.scaled(typography.bodyLarge)) },
        supportingContent = detail?.let {
            { Text(it, style = textScale.scaled(typography.bodyMedium)) }
        },
        trailingContent = { RadioButton(selected, onClick = null) },
        modifier = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
    )
}

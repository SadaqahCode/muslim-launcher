package com.sadaqahcode.muslimlauncher.ui.calendar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarKind
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.ScrimBottomSheet
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import kotlinx.serialization.json.JsonPrimitive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CalendarSetupScreen(
    onBack: () -> Unit,
    onOpenLocation: () -> Unit,
    viewModel: CalendarSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activeSource by viewModel.activeSource.collectAsStateWithLifecycle()
    var selectingProvider by rememberSaveable { mutableStateOf(false) }
    var selectingOption by rememberSaveable { mutableStateOf<String?>(null) }
    val provider = state.provider
    val locationReady = state.location?.countryCode != null && state.year != null

    val snackbarHost = remember { SnackbarHostState() }
    CalendarSetupNotices(viewModel, snackbarHost)

    BackHandler(enabled = state.isApplying) {}
    Scaffold(
        snackbarHost = { LauncherSnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (viewModel.kind == CalendarKind.Salat) R.string.calendar_salat else R.string.calendar_hijri))
                },
                navigationIcon = {
                    IconButton(onClick = onBack, enabled = !state.isApplying) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.location_setup_back))
                    }
                },
            )
        },
        bottomBar = {
            if (provider != null) {
                Surface(tonalElevation = 2.dp) {
                    Box(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Button(
                            onClick = viewModel::apply,
                            enabled = state.canApply,
                            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                        ) {
                            Text(stringResource(if (state.isApplying) R.string.calendar_loading else R.string.calendar_apply))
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
            LazyColumn(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isLoading && state.location == null) return@LazyColumn
                item {
                    CalendarPreferenceField(
                        label = stringResource(R.string.location_setup_title),
                        value = state.location?.name ?: state.location?.countryCode,
                        supportingText = state.location?.timezone,
                        enabled = !state.isApplying,
                        onClick = onOpenLocation,
                    )
                }
                activeSource?.let { source ->
                    item {
                        Text(source.localizedLabel(), style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (!locationReady) {
                    item { Text(stringResource(R.string.calendar_location_required)) }
                }
                when {
                    state.isLoading -> Unit
                    state.providerLoadFailed -> item {
                        TextButton(onClick = viewModel::retryProviders) {
                            Text(stringResource(R.string.location_setup_retry))
                        }
                    }
                    state.providers.isEmpty() && locationReady -> item {
                        Text(stringResource(R.string.calendar_no_providers))
                    }
                    state.providers.isNotEmpty() -> {
                        item {
                            CalendarPreferenceField(
                                label = stringResource(R.string.calendar_provider),
                                value = provider?.name,
                                supportingText = provider?.description,
                                enabled = !state.isApplying,
                                onClick = { selectingProvider = true },
                            )
                        }
                        provider?.options?.forEach { (key, options) ->
                            item(key = key) {
                                val value = state.configuration[key]
                                val chosen = options.firstOrNull { it.id == value }
                                val supported = state.year?.let { year -> options.any { it.supports(year) } } == true
                                CalendarPreferenceField(
                                    label = optionLabel(key),
                                    value = chosen?.name ?: (value as? JsonPrimitive)?.content,
                                    supportingText = if (state.year?.let { chosen?.supports(it) } == false) {
                                        stringResource(R.string.calendar_rule_unavailable)
                                    } else null,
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
                        )
                    }
                }
            }
            if (state.isLoading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }

    if (selectingProvider && state.providers.isNotEmpty()) {
        ScrimBottomSheet(onDismiss = { selectingProvider = false }, heightFraction = 0.75f) {
            Text(
                stringResource(R.string.calendar_provider),
                modifier = Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleLarge,
            )
            LazyColumn(Modifier.weight(1f)) {
                items(state.providers, key = { it.id }) { option ->
                    CalendarOptionRow(option.name, option.description, option.id == provider?.id) {
                        viewModel.selectProvider(option)
                        selectingProvider = false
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
                style = MaterialTheme.typography.titleLarge,
            )
            LazyColumn(Modifier.weight(1f)) {
                items(options) { option ->
                    CalendarOptionRow(option.name, null, option.id == state.configuration[optionKey]) {
                        viewModel.selectOption(optionKey, option.id)
                        selectingOption = null
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarSetupNotices(viewModel: CalendarSetupViewModel, snackbarHost: SnackbarHostState) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val resources by rememberUpdatedState(LocalResources.current)
    LaunchedEffect(lifecycle, viewModel, snackbarHost) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.notices.collect { notice ->
                val (message, type, retry) = when (notice) {
                    CalendarSetupNotice.ProviderLoadFailed -> Triple(
                        R.string.calendar_provider_error, LauncherSnackbarType.Error, viewModel::retryProviders,
                    )
                    CalendarSetupNotice.CachedProviders -> Triple(
                        R.string.calendar_provider_cached_warning, LauncherSnackbarType.Warning, viewModel::retryProviders,
                    )
                    CalendarSetupNotice.ApplyFailed -> Triple(
                        R.string.calendar_apply_error, LauncherSnackbarType.Error, viewModel::apply,
                    )
                    CalendarSetupNotice.Saved -> Triple(
                        R.string.calendar_saved_notice, LauncherSnackbarType.Success, null,
                    )
                    CalendarSetupNotice.PartialSaved -> Triple(
                        R.string.calendar_partial_notice, LauncherSnackbarType.Warning, null,
                    )
                }
                snackbarHost.showLauncherSnackbar(
                    message = resources.getString(message),
                    type = type,
                    actionLabel = retry?.let { resources.getString(R.string.location_setup_retry) },
                    onAction = retry,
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
private fun CalendarPreferenceField(
    label: String,
    value: String?,
    supportingText: String?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    OutlinedCard(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        ListItem(
            overlineContent = value?.let { { Text(label) } },
            headlineContent = { Text(value ?: label) },
            supportingContent = supportingText?.let { { Text(it) } },
            trailingContent = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        )
    }
}

@Composable
private fun CalendarOptionRow(title: String, detail: String?, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = detail?.let { { Text(it) } },
        trailingContent = { RadioButton(selected, onClick = null) },
        modifier = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
    )
}

package com.sadaqahcode.muslimlauncher.ui.location.setup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
import com.sadaqahcode.muslimlauncher.ui.components.ScrimBottomSheet

private enum class ManualPicker { Country, City }

private val defaultCountryByLanguage = mapOf(
    "id" to "ID",
    "ms" to "MY",
    "en" to "US",
    "ar" to "SA",
    "ur" to "PK",
    "hi" to "IN",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LocationSetupScreen(
    state: LocationSetupUiState,
    onBack: () -> Unit,
    onSelectGps: () -> Unit,
    onSelectManual: () -> Unit,
    onGpsAction: () -> Unit,
    permissionBlocked: Boolean,
    onRetryReverseLocation: () -> Unit,
    onSelectCountry: (String) -> Unit,
    onRetryDirectory: () -> Unit,
    onSelectLocation: (DirectoryLocation) -> Unit,
    onSave: () -> Unit,
) {
    val method = state.method ?: LocationSetupMethod.Manual

    BackHandler(enabled = state.isSaving) {}
    LaunchedEffect(state.isRestoringLocation, state.method) {
        if (!state.isRestoringLocation && state.method == null) onSelectManual()
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.location_setup_title)) },
                    navigationIcon = {
                        IconButton(enabled = !state.isSaving, onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.location_setup_back))
                        }
                    },
                )
                SecondaryTabRow(selectedTabIndex = if (method == LocationSetupMethod.Manual) 0 else 1) {
                    val enabled = !state.isRestoringLocation && !state.isSaving
                    Tab(
                        selected = method == LocationSetupMethod.Manual,
                        onClick = onSelectManual,
                        enabled = enabled,
                        text = { Text(stringResource(R.string.location_setup_manual)) },
                    )
                    Tab(
                        selected = method == LocationSetupMethod.Gps,
                        onClick = { if (method != LocationSetupMethod.Gps) onSelectGps() },
                        enabled = enabled,
                        text = { Text(stringResource(R.string.location_setup_gps)) },
                    )
                }
            }
        },
        bottomBar = {
            if (state.selection != null) LocationSaveBar(state, onSave)
        },
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isRestoringLocation) {
                    LoadingStatus(stringResource(R.string.location_setup_restoring_location))
                } else {
                    when (method) {
                        LocationSetupMethod.Manual -> ManualSelection(
                            state = state,
                            onSelectCountry = onSelectCountry,
                            onRetryDirectory = onRetryDirectory,
                            onSelectLocation = onSelectLocation,
                        )

                        LocationSetupMethod.Gps -> GpsSelection(
                            state,
                            permissionBlocked,
                            onGpsAction,
                            onRetryReverseLocation,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualSelection(
    state: LocationSetupUiState,
    onSelectCountry: (String) -> Unit,
    onRetryDirectory: () -> Unit,
    onSelectLocation: (DirectoryLocation) -> Unit,
) {
    var picker by rememberSaveable { mutableStateOf<ManualPicker?>(null) }
    val language = LocalResources.current.configuration.locales[0].language
    val countries = remember(state.countries, language) {
        val priority = listOfNotNull(defaultCountryByLanguage[language])
            .plus(defaultCountryByLanguage.values)
            .distinct()
        state.countries.sortedBy { country ->
            priority.indexOf(country.code).takeIf { it >= 0 } ?: priority.size
        }
    }
    val directory = state.directory
    val countryCode = state.selectedCountryCode
    val selectedCountry = countries.firstOrNull { it.code == countryCode }
    val selection = state.selection?.takeIf { it.method == LocationSetupMethod.Manual }
    val countryLabel = stringResource(R.string.location_setup_country)
    val cityLabel = stringResource(R.string.location_setup_city)

    LocationSelectField(
        label = countryLabel,
        value = selectedCountry?.name ?: countryCode,
        enabled = !state.isSaving && state.method != null && countries.isNotEmpty(),
        onClick = { picker = ManualPicker.Country },
    )
    LocationSelectField(
        label = cityLabel,
        value = selection?.name,
        supportingText = selection?.region,
        enabled = !state.isSaving && directory != null,
        onClick = { picker = ManualPicker.City },
    )

    if (state.isDirectoryLoading && directory == null) {
        LoadingStatus(stringResource(R.string.location_setup_loading_cities))
    }
    if (state.directoryLoadFailed) {
        Column {
            Text(stringResource(R.string.location_setup_directory_error))
            TextButton(onClick = onRetryDirectory, enabled = !state.isDirectoryLoading) {
                Text(stringResource(R.string.location_setup_retry))
            }
        }
    }

    when (picker) {
        ManualPicker.Country -> LocationPickerSheet(
            title = countryLabel,
            searchLabel = stringResource(R.string.location_setup_find_country),
            emptyMessage = stringResource(R.string.location_setup_no_countries),
            options = countries,
            matches = { country, query ->
                country.name.contains(query, ignoreCase = true) || country.code.contains(query, ignoreCase = true)
            },
            onDismiss = { picker = null },
        ) { country ->
            LocationOption(country.name, country.code, country.code == countryCode) {
                onSelectCountry(country.code)
                picker = null
            }
        }

        ManualPicker.City -> if (directory != null) {
            LocationPickerSheet(
                title = cityLabel,
                searchLabel = stringResource(R.string.location_setup_find_city),
                emptyMessage = stringResource(
                    if (directory.locations.isEmpty()) R.string.location_setup_empty_directory
                    else R.string.location_setup_no_cities,
                ),
                options = directory.locations,
                matches = { location, query ->
                    location.name.contains(query, ignoreCase = true) || location.region.contains(query, ignoreCase = true)
                },
                onDismiss = { picker = null },
            ) { location ->
                LocationOption(location.name, location.region, location.toPreference(directory.countryCode) == selection) {
                    onSelectLocation(location)
                    picker = null
                }
            }
        }

        null -> Unit
    }
}

@Composable
private fun LocationSelectField(
    label: String,
    value: String?,
    onClick: () -> Unit,
    enabled: Boolean,
    supportingText: String? = null,
) {
    OutlinedCard(onClick = onClick, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    label,
                    style = if (value == null) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.labelMedium,
                )
                if (value != null) Text(value, style = MaterialTheme.typography.bodyLarge)
                if (!supportingText.isNullOrBlank()) {
                    Text(supportingText, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> LocationPickerSheet(
    title: String,
    searchLabel: String,
    emptyMessage: String,
    options: List<T>,
    matches: (T, String) -> Boolean,
    onDismiss: () -> Unit,
    option: @Composable (T) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filter = query.trim()
    val visible = options.filter { matches(it, filter) }

    ScrimBottomSheet(onDismiss = onDismiss, heightFraction = 0.85f) {
        Text(
            title,
            modifier = Modifier.padding(horizontal = 20.dp),
            style = MaterialTheme.typography.titleLarge,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(searchLabel) },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            singleLine = true,
        )
        LazyColumn(
            modifier = Modifier.weight(1f).imePadding(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
        ) {
            if (visible.isEmpty()) {
                item { Text(emptyMessage, modifier = Modifier.padding(8.dp)) }
            }
            items(visible) { option(it) }
        }
    }
}

@Composable
private fun LocationSaveBar(state: LocationSetupUiState, onSave: () -> Unit) {
    Surface(tonalElevation = 2.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (state.saveFailed) {
                Text(
                    text = stringResource(R.string.location_setup_save_error),
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            ) {
                Text(
                    stringResource(
                        when {
                            state.isSaving -> R.string.location_setup_saving
                            state.isSelectionSaved -> R.string.location_setup_saved
                            else -> R.string.location_setup_save
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun GpsSelection(
    state: LocationSetupUiState,
    permissionBlocked: Boolean,
    onAction: () -> Unit,
    onRetryReverseLocation: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.isGpsLoading) {
            LoadingStatus(stringResource(R.string.location_setup_finding_device))
        }

        val selection = state.selection?.takeIf { it.method == LocationSetupMethod.Gps }
        if (selection != null) {
            val coordinates = stringResource(
                R.string.location_setup_coordinates,
                selection.point.lat,
                selection.point.lon,
            )
            val area = listOfNotNull(selection.region, selection.countryName)
                .filter { it.isNotBlank() && it != selection.name }
                .distinct()
                .joinToString(", ")
            LocationSummary(
                title = selection.name ?: coordinates,
                area = area,
                timezone = selection.timezone,
            )
            if (state.isReverseLocationLoading) {
                LoadingStatus(stringResource(R.string.location_setup_resolving_place))
            } else if (state.reverseLocationLoadFailed) {
                Text(stringResource(R.string.location_setup_reverse_error))
                TextButton(onClick = onRetryReverseLocation) {
                    Text(stringResource(R.string.location_setup_retry))
                }
            } else if (selection.timezone == null) {
                Text(stringResource(R.string.location_setup_missing_timezone))
            }
        }

        val issue = state.gpsIssue
        if (issue != null) {
            val message = when (issue) {
                GpsLocationIssue.PermissionRequired -> R.string.location_setup_permission_rationale
                GpsLocationIssue.LocationDisabled -> R.string.location_setup_location_disabled
                GpsLocationIssue.Unavailable -> R.string.location_setup_gps_error
            }
            val action = when (issue) {
                GpsLocationIssue.PermissionRequired ->
                    if (permissionBlocked) R.string.location_setup_open_settings else R.string.location_setup_allow_location
                GpsLocationIssue.LocationDisabled -> R.string.location_setup_open_settings
                GpsLocationIssue.Unavailable -> R.string.location_setup_retry
            }
            Text(stringResource(message))
            TextButton(onClick = onAction) { Text(stringResource(action)) }
        } else if (selection != null && !state.isGpsLoading && !state.isReverseLocationLoading) {
            TextButton(onClick = onAction) { Text(stringResource(R.string.location_setup_refresh_gps)) }
        }
    }
}

@Composable
private fun LocationOption(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title) },
        supportingContent = { Text(subtitle) },
        trailingContent = { RadioButton(selected, onClick = null) },
        modifier = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
    )
}

@Composable
private fun LocationSummary(title: String, area: String, timezone: String?) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (area.isNotBlank()) Text(area, style = MaterialTheme.typography.bodyMedium)
            if (timezone != null) Text(timezone, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LoadingStatus(message: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            12.dp,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.dp,
        )
        Text(message, style = MaterialTheme.typography.bodyMedium)
    }
}
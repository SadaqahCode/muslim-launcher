package com.sadaqahcode.muslimlauncher.ui.location.setup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.domain.model.location.DirectoryLocation
import com.sadaqahcode.muslimlauncher.domain.model.location.LocationSetupMethod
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
import my.nanihadesuka.compose.LazyColumnScrollbar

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
    userSettings: UserSettings,
    snackbarHost: SnackbarHostState,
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
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val textScale = userSettings.textSize
    val screen = rememberScreenLayout()
    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val linkError = stringResource(R.string.error_open_link)

    fun openLocationFeedback() {
        val baseUrl = when (method) {
            LocationSetupMethod.Manual -> AppLinks.CONTRIBUTE_LOCATION_MANUAL
            LocationSetupMethod.Gps -> AppLinks.CONTRIBUTE_LOCATION_GPS
        }
        val url = "$baseUrl?lang=${userSettings.language.code}"
        if (!AppUtils.openLink(context, url)) {
            scope.launch {
                snackbarHost.showLauncherSnackbar(linkError, LauncherSnackbarType.Error)
            }
        }
    }

    BackHandler(enabled = state.isSaving) {}
    LaunchedEffect(state.isRestoringLocation, state.method) {
        if (!state.isRestoringLocation && state.method == null) onSelectManual()
    }

    ProvideLegibleColors(wallpaperIsDark = false, adaptToWallpaper = false, needsHalo = false) {
        AppBarPage(
            title = {
                Text(
                    text = stringResource(R.string.location_setup_title),
                    style = textScale.scaled(typography.titleLarge),
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                )
            },
            navigationIcon = {
                IconButton(enabled = !state.isSaving, onClick = onBack) {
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
                if (state.selection != null) {
                    LocationSaveBar(
                        state = state,
                        textScale = textScale,
                        showSurface = screen.widthDp.dp <= PageMaxWidthScreen,
                        onSave = onSave,
                    )
                }
            },
        ) { padding ->
            LazyColumnScrollbar(
                state = listState,
                settings = scrollbar,
                modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    stickyHeader(key = "location_method") {
                        SecondaryTabRow(
                            selectedTabIndex = if (method == LocationSetupMethod.Manual) 0 else 1,
                            containerColor = colors.background,
                            contentColor = colors.onSurface,
                        ) {
                            val enabled = !state.isRestoringLocation && !state.isSaving
                            Tab(
                                selected = method == LocationSetupMethod.Manual,
                                onClick = onSelectManual,
                                enabled = enabled,
                                text = {
                                    Text(
                                        stringResource(R.string.location_setup_manual),
                                        style = textScale.scaled(typography.labelLarge),
                                    )
                                },
                            )
                            Tab(
                                selected = method == LocationSetupMethod.Gps,
                                onClick = { if (method != LocationSetupMethod.Gps) onSelectGps() },
                                enabled = enabled,
                                text = {
                                    Text(
                                        stringResource(R.string.location_setup_gps),
                                        style = textScale.scaled(typography.labelLarge),
                                    )
                                },
                            )
                        }
                    }

                    if (state.isRestoringLocation) {
                        item {
                            LoadingStatus(stringResource(R.string.location_setup_restoring_location), textScale)
                        }
                    } else {
                        item(key = "location_form") {
                            when (method) {
                                LocationSetupMethod.Manual -> ManualSelection(
                                    state = state,
                                    textScale = textScale,
                                    language = userSettings.language.code,
                                    onSelectCountry = onSelectCountry,
                                    onRetryDirectory = onRetryDirectory,
                                    onSelectLocation = onSelectLocation,
                                )

                                LocationSetupMethod.Gps -> GpsSelection(
                                    state = state,
                                    textScale = textScale,
                                    permissionBlocked = permissionBlocked,
                                    onAction = onGpsAction,
                                    onRetryReverseLocation = onRetryReverseLocation,
                                    onSelectManual = onSelectManual,
                                )
                            }
                        }
                        item(key = "location_feedback") {
                            SetupFeedbackFooter(
                                description = stringResource(
                                    when (method) {
                                        LocationSetupMethod.Manual -> R.string.location_setup_feedback_manual
                                        LocationSetupMethod.Gps -> R.string.location_setup_feedback_gps
                                    },
                                ),
                                actionLabel = stringResource(R.string.location_setup_feedback_action),
                                textScale = textScale,
                                enabled = !state.isSaving,
                                onFeedback = ::openLocationFeedback,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualSelection(
    state: LocationSetupUiState,
    textScale: AppTextSize,
    language: String,
    onSelectCountry: (String) -> Unit,
    onRetryDirectory: () -> Unit,
    onSelectLocation: (DirectoryLocation) -> Unit,
) {
    var picker by rememberSaveable { mutableStateOf<ManualPicker?>(null) }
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

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SetupPreferenceField(
            icon = Icons.Outlined.Public,
            label = countryLabel,
            supportingText = null,
            textScale = textScale,
            value = selectedCountry?.name ?: countryCode,
            enabled = !state.isSaving && state.method != null && countries.isNotEmpty(),
            onClick = { picker = ManualPicker.Country },
        )
        SetupPreferenceField(
            icon = Icons.Outlined.Place,
            label = cityLabel,
            textScale = textScale,
            value = selection?.name,
            supportingText = selection?.region,
            enabled = !state.isSaving && directory != null,
            onClick = { picker = ManualPicker.City },
        )

        if (state.isDirectoryLoading && directory == null) {
            LoadingStatus(stringResource(R.string.location_setup_loading_cities), textScale)
        }
        if (state.directoryLoadFailed) {
            Column {
                LocationMessage(stringResource(R.string.location_setup_directory_error), textScale)
                LocationAction(
                    text = stringResource(R.string.location_setup_retry),
                    textScale = textScale,
                    enabled = !state.isDirectoryLoading,
                    onClick = onRetryDirectory,
                )
            }
        }
    }

    when (picker) {
        ManualPicker.Country -> LocationPickerSheet(
            title = countryLabel,
            textScale = textScale,
            searchLabel = stringResource(R.string.location_setup_find_country),
            emptyMessage = stringResource(R.string.location_setup_no_countries),
            options = countries,
            matches = { country, query ->
                country.name.contains(query, ignoreCase = true) || country.code.contains(query, ignoreCase = true)
            },
            onDismiss = { picker = null },
        ) { country ->
            LocationOption(country.name, country.code, country.code == countryCode, textScale) {
                onSelectCountry(country.code)
                picker = null
            }
        }

        ManualPicker.City -> if (directory != null) {
            LocationPickerSheet(
                title = cityLabel,
                textScale = textScale,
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
                LocationOption(
                    title = location.name,
                    subtitle = location.region,
                    selected = location.toPreference(directory.countryCode) == selection,
                    textScale = textScale,
                ) {
                    onSelectLocation(location)
                    picker = null
                }
            }
        }

        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> LocationPickerSheet(
    title: String,
    textScale: AppTextSize,
    searchLabel: String,
    emptyMessage: String,
    options: List<T>,
    matches: (T, String) -> Boolean,
    onDismiss: () -> Unit,
    option: @Composable (T) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val filter = query.trim()
    val visible = remember(options, filter) { options.filter { matches(it, filter) } }
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()

    ScrimBottomSheet(onDismiss = onDismiss, heightFraction = 0.85f) {
        Text(
            title,
            modifier = Modifier.padding(horizontal = 20.dp),
            style = textScale.scaled(typography.titleLarge),
            color = colors.onSurface,
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text(searchLabel, style = textScale.scaled(typography.bodyMedium)) },
            textStyle = textScale.scaled(typography.bodyLarge),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            singleLine = true,
        )
        LazyColumnScrollbar(
            state = listState,
            settings = scrollbar,
            modifier = Modifier.weight(1f).fillMaxWidth().imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
            ) {
                if (visible.isEmpty()) {
                    item { LocationMessage(emptyMessage, textScale, Modifier.padding(8.dp)) }
                }
                items(visible) { option(it) }
            }
        }
    }
}

@Composable
private fun LocationSaveBar(
    state: LocationSetupUiState,
    textScale: AppTextSize,
    showSurface: Boolean,
    onSave: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (showSurface) colors.surface else Color.Transparent,
        tonalElevation = if (showSurface) 2.dp else 0.dp,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Button(
                onClick = onSave,
                enabled = state.canSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(
                        when {
                            state.isSaving -> R.string.location_setup_saving
                            state.isSelectionSaved -> R.string.location_setup_saved
                            else -> R.string.location_setup_save
                        },
                    ),
                    style = textScale.scaled(MaterialTheme.typography.labelLarge),
                )
            }
        }
    }
}

@Composable
private fun LocationOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    textScale: AppTextSize,
    onClick: () -> Unit,
) {
    val typography = MaterialTheme.typography
    ListItem(
        headlineContent = { Text(title, style = textScale.scaled(typography.bodyLarge)) },
        supportingContent = { Text(subtitle, style = textScale.scaled(typography.bodyMedium)) },
        trailingContent = { RadioButton(selected, onClick = null) },
        modifier = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
    )
}

@Composable
private fun LocationMessage(text: String, textScale: AppTextSize, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = textScale.scaled(MaterialTheme.typography.bodyMedium),
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
private fun LocationAction(text: String, textScale: AppTextSize, enabled: Boolean = true, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled) {
        Text(text, style = textScale.scaled(MaterialTheme.typography.labelLarge))
    }
}

@Composable
private fun LoadingStatus(message: String, textScale: AppTextSize) {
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
        LocationMessage(message, textScale)
    }
}
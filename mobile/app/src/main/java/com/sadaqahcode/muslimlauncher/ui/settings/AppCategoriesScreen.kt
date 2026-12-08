package com.sadaqahcode.muslimlauncher.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.common.layout.AppBarPage
import com.sadaqahcode.muslimlauncher.ui.common.layout.ScreenTopPadding
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarType
import com.sadaqahcode.muslimlauncher.ui.components.showLauncherSnackbar
import com.sadaqahcode.muslimlauncher.ui.components.localizedLabel
import com.sadaqahcode.muslimlauncher.ui.theme.ProvideLegibleColors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
internal fun AppCategoriesScreen(
    apps: List<LauncherApp>,
    loading: Boolean,
    settings: UserSettings,
    onBack: () -> Unit,
    onMoveApps: suspend (List<LauncherApp>, AppCategory) -> Unit,
) {
    val screen = rememberScreenLayout()
    val listState = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val successMessage = stringResource(R.string.app_categories_saved)
    val errorMessage = stringResource(R.string.app_opening_settings_failed)
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val textScale = settings.textSize
    var query by rememberSaveable { mutableStateOf("") }
    var selectedKeys by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var categoryMenuOpen by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    val catalogue = remember(apps) {
        apps.distinctBy { it.categoryKey }.sortedBy { it.label.lowercase() }
    }
    val visibleApps = remember(catalogue, query) {
        val filter = query.trim()
        catalogue.filter { it.label.contains(filter, ignoreCase = true) }
    }
    val selectedApps = remember(catalogue, selectedKeys) {
        val keys = selectedKeys.toSet()
        catalogue.filter { it.categoryKey in keys }
    }

    ProvideLegibleColors(wallpaperIsDark = false, adaptToWallpaper = false, needsHalo = false) {
        AppBarPage(
            modifier = Modifier.imePadding(),
            title = {
                Text(
                    stringResource(R.string.app_categories_title),
                    style = textScale.scaled(typography.titleLarge),
                    color = colors.onSurface,
                )
            },
            navigationIcon = { AppCategoryBackButton(onBack) },
            useCollapsingBar = !screen.isLandscape || screen.isLargeLandscape,
            paddingTop = ScreenTopPadding.resolve(screen),
            paddingTopEnabled = settings.paddingTopEnabled,
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
            snackbarHost = { LauncherSnackbarHost(snackbar) },
            bottomBar = {
                Surface(color = colors.background) {
                    Row(
                        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.app_categories_selected, selectedApps.size),
                            style = textScale.scaled(typography.bodyMedium),
                            modifier = Modifier.weight(1f),
                        )
                        Box {
                            Button(
                                enabled = selectedApps.isNotEmpty() && !saving,
                                onClick = { categoryMenuOpen = true },
                            ) {
                                Text(
                                    stringResource(R.string.app_categories_move),
                                    style = textScale.scaled(typography.labelLarge),
                                )
                            }
                            DropdownMenu(
                                expanded = categoryMenuOpen,
                                onDismissRequest = { categoryMenuOpen = false },
                            ) {
                                AppCategory.entries.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category.localizedLabel()) },
                                        onClick = {
                                            categoryMenuOpen = false
                                            saving = true
                                            scope.launch {
                                                val saved = try {
                                                    onMoveApps(selectedApps, category)
                                                    selectedKeys = emptyList()
                                                    true
                                                } catch (error: CancellationException) {
                                                    throw error
                                                } catch (_: Exception) {
                                                    false
                                                } finally {
                                                    saving = false
                                                }
                                                snackbar.currentSnackbarData?.dismiss()
                                                snackbar.showLauncherSnackbar(
                                                    if (saved) successMessage else errorMessage,
                                                    if (saved) LauncherSnackbarType.Info else LauncherSnackbarType.Error,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text(stringResource(R.string.app_categories_search)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                )

                if (visibleApps.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        if (loading) CircularProgressIndicator()
                        else Text(
                            text = stringResource(R.string.app_categories_empty),
                            style = textScale.scaled(typography.bodyMedium),
                            color = colors.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumnScrollbar(state = listState, settings = scrollbar) {
                        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 12.dp)) {
                            items(visibleApps, key = { it.categoryKey }) { app ->
                                val key = app.categoryKey
                                val selected = key in selectedKeys
                                Row(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp)
                                        .toggleable(
                                            value = selected,
                                            enabled = !saving,
                                            role = Role.Checkbox,
                                            onValueChange = { checked ->
                                                selectedKeys = if (checked) selectedKeys + key else selectedKeys - key
                                            },
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(app.icon, contentDescription = null, modifier = Modifier.size(36.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(app.label, style = textScale.scaled(typography.bodyLarge))
                                        val category = app.category.localizedLabel()
                                        Text(
                                            text = if (app.isWork) {
                                                stringResource(R.string.app_categories_profile, category)
                                            } else category,
                                            style = textScale.scaled(typography.bodySmall),
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    Checkbox(checked = selected, onCheckedChange = null, enabled = !saving)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private val LauncherApp.categoryKey: String
    get() = "$packageName|$userId"

@Composable
private fun AppCategoryBackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBackIos,
            contentDescription = stringResource(R.string.location_setup_back),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}

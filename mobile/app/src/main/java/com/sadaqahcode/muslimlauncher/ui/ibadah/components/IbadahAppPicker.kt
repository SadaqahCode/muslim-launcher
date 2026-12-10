package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.components.ScrimBottomSheet

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun IbadahAppPicker(
    apps: List<LauncherApp>,
    appKeys: Set<String>,
    selectedCount: Int,
    appLimit: Int,
    textScale: AppTextSize,
    onToggleApp: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val typography = MaterialTheme.typography
    val context = LocalContext.current
    val limitMessage = stringResource(R.string.ibadah_mode_app_limit_reached, appLimit)
    val screen = rememberScreenLayout()
    val listState = rememberLazyListState()
    var query by rememberSaveable { mutableStateOf("") }
    val filteredApps = remember(apps, query) {
        val search = query.trim()
        if (search.isEmpty()) apps
        else apps.filter {
            it.label.contains(search, ignoreCase = true) ||
                it.packageName.contains(search, ignoreCase = true)
        }
    }
    val updateQuery: (String) -> Unit = {
        query = it
        listState.requestScrollToItem(0)
    }

    ScrimBottomSheet(
        onDismiss = onDismiss,
        modifier = Modifier.padding(top = screen.topTransparent),
    ) {
        val focusManager = LocalFocusManager.current
        val keyboard = LocalSoftwareKeyboardController.current
        val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        var searchFocused by remember { mutableStateOf(false) }
        var wasImeVisible by remember { mutableStateOf(false) }

        LaunchedEffect(imeVisible) {
            if (wasImeVisible && !imeVisible && searchFocused) focusManager.clearFocus()
            wasImeVisible = imeVisible
        }

        Column(Modifier.fillMaxSize().imePadding()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.ibadah_mode_edit_apps),
                        modifier = Modifier.weight(1f),
                        style = textScale.scaled(typography.titleLarge),
                    )
                    TextButton(onClick = {
                        focusManager.clearFocus()
                        keyboard?.hide()
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.commons_done))
                    }
                }
                Text(
                    text = stringResource(R.string.ibadah_mode_app_capacity, selectedCount, appLimit),
                    style = textScale.scaled(typography.bodyMedium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = updateQuery,
                    modifier = Modifier.fillMaxWidth().onFocusChanged { searchFocused = it.isFocused },
                    label = { Text(stringResource(R.string.drawer_search)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { updateQuery("") }) {
                                Icon(Icons.Default.Close, stringResource(R.string.drawer_clear_search))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    textStyle = textScale.scaled(typography.bodyLarge),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focusManager.clearFocus()
                        keyboard?.hide()
                    }),
                )
            }

            if (filteredApps.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.ibadah_mode_no_apps_found),
                        style = textScale.scaled(typography.bodyMedium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp),
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp),
                ) {
                    items(filteredApps, key = { it.key }) { app ->
                        val selected = app.key in appKeys
                        val canToggle = selected || selectedCount < appLimit
                        ListItem(
                            modifier = Modifier.toggleable(
                                value = selected,
                                role = Role.Checkbox,
                                onValueChange = {
                                    if (canToggle) {
                                        onToggleApp(app.key)
                                    } else {
                                        Toast.makeText(context, limitMessage, Toast.LENGTH_SHORT).show()
                                    }
                                },
                            ),
                            headlineContent = {
                                Text(app.label, style = textScale.scaled(typography.bodyLarge))
                            },
                            leadingContent = {
                                Image(app.icon, contentDescription = null, modifier = Modifier.size(32.dp))
                            },
                            trailingContent = {
                                Checkbox(checked = selected, enabled = canToggle, onCheckedChange = null)
                            },
                        )
                    }
                }
            }
        }
    }
}

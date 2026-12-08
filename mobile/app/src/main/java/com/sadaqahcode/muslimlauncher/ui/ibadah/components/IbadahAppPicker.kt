package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.ui.components.ScrimBottomSheet

@OptIn(ExperimentalMaterial3Api::class)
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
    ScrimBottomSheet(onDismiss = onDismiss, heightFraction = 0.75f) {
        Text(
            stringResource(R.string.ibadah_mode_edit_apps),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            style = textScale.scaled(typography.titleLarge),
        )
        Text(
            stringResource(R.string.ibadah_mode_app_capacity, selectedCount, appLimit),
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            style = textScale.scaled(typography.bodyMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(apps, key = { it.key }) { app ->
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

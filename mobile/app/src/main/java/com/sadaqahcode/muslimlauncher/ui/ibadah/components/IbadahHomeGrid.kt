package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp

private const val IbadahAppColumns = 4
internal const val IbadahAppLimit = IbadahAppColumns * 2

@Composable
internal fun IbadahHomeGrid(
    apps: List<LauncherApp>,
    textScale: AppTextSize,
    onOpenTools: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onEditApps: () -> Unit,
    toolsModifier: Modifier = Modifier,
    editAppsModifier: Modifier = Modifier,
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val spacing = if (maxWidth < 480.dp) 8.dp else 12.dp
        val tileWidth = minOf(136.dp, (maxWidth - spacing * (IbadahAppColumns - 1)) / IbadahAppColumns)
            .coerceAtLeast(0.dp)
        val compactTiles = tileWidth < 110.dp
        val tileHeight = ibadahTileHeight(textScale, compactTiles)
        val tileSize = Modifier.width(tileWidth).height(tileHeight)

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            apps.take(IbadahAppLimit).chunked(IbadahAppColumns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
                    row.forEach { app ->
                        IbadahTile(
                            label = app.label,
                            textScale = textScale,
                            onClick = { onLaunchApp(app) },
                            modifier = tileSize,
                            compact = compactTiles,
                        ) {
                            Image(
                                app.icon,
                                contentDescription = null,
                                modifier = Modifier.size(ibadahTileIconSize(compactTiles)),
                            )
                        }
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            ) {
                val labelStyle = textScale.scaled(MaterialTheme.typography.labelLarge)
                TextButton(onClick = onOpenTools, modifier = toolsModifier) {
                    IbadahIcon(Icons.Outlined.Apps, size = 18.dp)
                    Text(stringResource(R.string.ibadah_mode_tools), modifier = Modifier.padding(start = 6.dp), style = labelStyle)
                }
                TextButton(onClick = onEditApps, modifier = editAppsModifier) {
                    IbadahIcon(Icons.Outlined.Add, size = 18.dp)
                    Text(stringResource(R.string.ibadah_mode_edit_apps), modifier = Modifier.padding(start = 6.dp), style = labelStyle)
                }
            }
        }
    }
}

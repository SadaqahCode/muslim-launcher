package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import com.sadaqahcode.muslimlauncher.ui.components.LauncherSnackbarHost
import com.sadaqahcode.muslimlauncher.ui.theme.glass

internal val IbadahDetailBottomPadding = 32.dp

internal fun ibadahDetailTopPadding(heightDp: Int): Dp =
    (heightDp * 0.1f).coerceIn(24f, 120f).dp

@Composable
internal fun IbadahSurface(
    snackbarHostState: SnackbarHostState? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = PageMaxWidthScreen).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content,
            )
            if (snackbarHostState != null) {
                LauncherSnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

@Composable
internal fun IbadahTile(
    label: String,
    textScale: AppTextSize,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    icon: @Composable () -> Unit,
) {
    Column(
        modifier = modifier.glass()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (compact) 4.dp else 8.dp, vertical = ibadahTileVerticalPadding(compact)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(ibadahTileSpacing(compact), Alignment.CenterVertically),
    ) {
        icon()
        Text(
            label,
            style = ibadahTileLabelStyle(textScale, compact),
            maxLines = ibadahTileLabelLines(compact),
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ibadahTileHeight(textScale: AppTextSize, compact: Boolean = false): Dp {
    val label = ibadahTileLabelStyle(textScale, compact)
    val line = if (label.lineHeight.isSp) label.lineHeight else label.fontSize
    return with(LocalDensity.current) { line.toDp() } * ibadahTileLabelLines(compact) +
        ibadahTileIconSize(compact) + ibadahTileSpacing(compact) + ibadahTileVerticalPadding(compact) * 2
}

@Composable
private fun ibadahTileLabelStyle(textScale: AppTextSize, compact: Boolean) =
    textScale.scaled(if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)

private fun ibadahTileLabelLines(compact: Boolean) = if (compact) 2 else 3

private fun ibadahTileVerticalPadding(compact: Boolean) = if (compact) 8.dp else 12.dp

private fun ibadahTileSpacing(compact: Boolean) = if (compact) 4.dp else 8.dp

internal fun ibadahTileIconSize(compact: Boolean) = if (compact) 28.dp else 32.dp

@Composable
internal fun IbadahIcon(icon: ImageVector, size: Dp = 32.dp) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(size), tint = MaterialTheme.colorScheme.primary)
}

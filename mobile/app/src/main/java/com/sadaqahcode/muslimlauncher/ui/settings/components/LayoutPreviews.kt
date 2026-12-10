package com.sadaqahcode.muslimlauncher.ui.settings.components

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.data.local.icon.shapeFor
import com.sadaqahcode.muslimlauncher.data.local.icon.toShapedBitmap
import com.sadaqahcode.muslimlauncher.domain.model.AppItemLayout
import com.sadaqahcode.muslimlauncher.domain.model.DrawerLayout
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.util.getDefaultPhonePackage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun DrawerLayoutPreview(
    layout: DrawerLayout,
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter),
        verticalArrangement =
            Arrangement.spacedBy(12.dp),
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surfaceContainer)
                .padding(16.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            when (layout) {

                DrawerLayout.List -> {

                    repeat(3) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(12.dp),
                        ) {

                            PreviewAppIcon()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.55f)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        colors.onSurfaceVariant.copy(
                                            alpha = 0.2f,
                                        ),
                                    ),
                            )
                        }
                    }
                }

                DrawerLayout.Grid -> {

                    repeat(2) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceEvenly,
                        ) {

                            repeat(3) {

                                Column(
                                    horizontalAlignment =
                                        Alignment.CenterHorizontally,
                                    verticalArrangement =
                                        Arrangement.spacedBy(6.dp),
                                ) {

                                    PreviewAppIcon()

                                    Box(
                                        modifier = Modifier
                                            .width(30.dp)
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(
                                                colors.onSurfaceVariant.copy(
                                                    alpha = 0.2f,
                                                ),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                DrawerLayout.HorizontalScroll -> {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceEvenly,
                    ) {

                        repeat(3) {
                            PreviewAppIcon()
                        }

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Text(
            text = layout.settingsLabel(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// ──────────────────────────────────────────────
// App label illustration
// ──────────────────────────────────────────────

@Composable
internal fun AppLabelPreview(settings: UserSettings) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current.applicationContext
    val density = LocalDensity.current
    val iconSize = settings.iconSize.dp
    val sizePx = with(density) { iconSize.roundToPx() }
    val shape = shapeFor(settings.iconShape)
    val sample by produceState<PreviewApp?>(null, context, density, settings.iconShape, sizePx) {
        value = withContext(Dispatchers.IO) {
            getDefaultPhonePackage(context)?.let { context.loadPreviewApp(it, sizePx, shape, density) }
                ?: context.loadPreviewApp(context.packageName, sizePx, shape, density)
        }
    }
    val label = sample?.label ?: stringResource(R.string.app_name)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(RowGutter)
            .heightIn(min = 140.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surfaceContainer)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        val icon: @Composable () -> Unit = {
            val bitmap = sample?.icon
            if (bitmap == null) {
                PreviewAppIcon(modifier = Modifier.size(iconSize), shape = shape)
            } else {
                Image(
                    bitmap = bitmap,
                    contentDescription = label.takeIf { settings.itemLayout == AppItemLayout.IconOnly },
                    modifier = Modifier.size(iconSize),
                )
            }
        }

        when (settings.itemLayout) {
            AppItemLayout.TextBelow -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = settings.textSize.sp),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }

            AppItemLayout.TextBeside -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                icon()
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = settings.textSize.sp),
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AppItemLayout.IconOnly -> icon()
        }
    }
}

private data class PreviewApp(val label: String, val icon: ImageBitmap)

@Suppress("DEPRECATION")
private fun Context.loadPreviewApp(packageName: String, sizePx: Int, shape: Shape, density: Density): PreviewApp? =
    runCatching {
        val info = packageManager.getApplicationInfo(packageName, 0)
        PreviewApp(
            label = info.loadLabel(packageManager).toString(),
            icon = info.loadIcon(packageManager).toShapedBitmap(sizePx, shape, density),
        )
    }.getOrNull()

@Composable
private fun PreviewAppIcon(
    modifier: Modifier = Modifier.size(40.dp),
    shape: Shape = RoundedCornerShape(12.dp),
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .clip(shape)
            .background(colors.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {

        Icon(
            imageVector = Icons.Outlined.Apps,
            contentDescription = null,
            tint = colors.onPrimaryContainer,
            modifier = Modifier.size(20.dp),
        )
    }
}

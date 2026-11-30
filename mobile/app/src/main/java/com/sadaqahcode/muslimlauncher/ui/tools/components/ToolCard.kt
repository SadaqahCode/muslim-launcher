package com.sadaqahcode.muslimlauncher.ui.tools.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass

private val CARD_HEIGHT = 176.dp
private val CARD_RADIUS = 24.dp
private val CARD_PADDING = 16.dp

private val ICON_SIZE = 24.dp
private val ICON_CONTAINER_SIZE = 40.dp
private val ICON_CONTAINER_RADIUS = 12.dp

@Composable
internal fun ToolCard(
    icon: ImageVector,
    title: String,
    liveValue: String,
    context: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onClickLabel: String? = null,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    val isDark = colors.surface.luminance() < 0.5f

    val fontScale = LocalDensity.current.fontScale
    val cardHeight = CARD_HEIGHT +
            100.dp * (fontScale - 1f).coerceAtLeast(0f)

    val shape = RoundedCornerShape(CARD_RADIUS)
    val iconShape = RoundedCornerShape(ICON_CONTAINER_RADIUS)

    val interaction = remember {
        MutableInteractionSource()
    }

    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "toolCardPress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(cardHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .glass(shape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = onClickLabel,
                onClick = onClick,
            ),
    ) {
        Column(
            modifier = Modifier
                .matchParentSize()
                .padding(CARD_PADDING),
        ) {

            // Tool icon

            Box(
                modifier = Modifier
                    .size(ICON_CONTAINER_SIZE)
                    .background(
                        color = accentColor.copy(
                            alpha = if (isDark) 0.18f else 0.12f,
                        ),
                        shape = iconShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(ICON_SIZE),
                )
            }

            Spacer(Modifier.height(8.dp))

            // Title: always reserve two lines.

            Text(
                text = title,
                style = typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.weight(2f))

            Text(
                text = liveValue,
                style = typography.labelLarge.copy(
                    fontFeatureSettings = "tnum",
                ),
                fontWeight = FontWeight.Medium,
                color = colors.onSurface,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(1.dp))

            // Context: always reserve one line.

            Text(
                text = context,
                style = typography.bodySmall,
                color = colors.onSurfaceVariant,
                minLines = 1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
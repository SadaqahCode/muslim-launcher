package com.sadaqahcode.muslimlauncher.ui.tools.detail.components

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import com.sadaqahcode.muslimlauncher.ui.common.layout.PageMaxWidthScreen
import io.github.tharukack.guidekit.GuideKitArrowConfig
import io.github.tharukack.guidekit.GuideKitArrowLineStyle
import io.github.tharukack.guidekit.GuideKitInstructionBoxStyle
import io.github.tharukack.guidekit.GuideKitStyle
import io.github.tharukack.guidekit.GuideKitTargetHighlightShape
import io.github.tharukack.guidekit.GuideKitTargetHighlightStyle

@Composable
internal fun rememberToolGuideStyle(
    colors: ColorScheme = MaterialTheme.colorScheme,
    instructionAlignment: Alignment = Alignment.BottomCenter,
): GuideKitStyle = remember(colors, instructionAlignment) {
    GuideKitStyle(
        // spotlight / arrow (render on scrim, not the card)
        accentColor = colors.primary,
        overlayColor = colors.scrim.copy(alpha = 0.72f),

        // text INSIDE the instruction box (on inverseSurface)
        titleColor = colors.inverseOnSurface,
        descriptionColor = colors.inverseOnSurface.copy(alpha = 0.78f),
        highlightedDescriptionColor = colors.inversePrimary,

        // step dots INSIDE the instruction box
        stepIndicatorActiveColor = colors.inversePrimary,
        stepIndicatorInactiveColor = colors.inverseOnSurface.copy(alpha = 0.30f),

        // primary CTA button INSIDE the instruction box
        primaryButtonContainerColor = colors.inversePrimary,
        primaryButtonContentColor = colors.inverseSurface,

        // skip X icon INSIDE the instruction box
        skipIconTint = colors.inverseOnSurface.copy(alpha = 0.70f),

        arrowConfig = GuideKitArrowConfig(
            lineStyle = GuideKitArrowLineStyle.SpacedDash,
        ),
        targetHighlight = GuideKitTargetHighlightStyle(
            shape = GuideKitTargetHighlightShape.RoundedRect,
        ),

        // the card
        instructionBox = GuideKitInstructionBoxStyle(
            alignment = instructionAlignment,
            containerColor = colors.inverseSurface,
            contentColor = colors.inverseOnSurface,
            fillMaxWidth = false,
            maxWidth = PageMaxWidthScreen,
        ),
    )
}


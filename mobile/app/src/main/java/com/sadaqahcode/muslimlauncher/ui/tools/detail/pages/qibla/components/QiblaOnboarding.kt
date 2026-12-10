package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.rememberToolGuideStyle
import io.github.tharukack.guidekit.GuideKit
import io.github.tharukack.guidekit.GuideKitStep
import io.github.tharukack.guidekit.GuideKitTargetHighlightShape
import io.github.tharukack.guidekit.GuideKitTargetHighlightStyleOverride

@Composable
internal fun QiblaOnboarding(
    permissionBounds: Rect?,
    compassBounds: Rect?,
    helpBounds: Rect?,
    permanentSidebar: Boolean,
    wideLayout: Boolean,
    colors: ColorScheme,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    if (permissionBounds == null || permissionBounds.isEmpty ||
        compassBounds == null || compassBounds.isEmpty ||
        helpBounds == null || helpBounds.isEmpty
    ) return

    val nextLabel = stringResource(R.string.qibla_onboarding_next)
    val bottomPadding = if (wideLayout) 48.dp else 72.dp
    val steps = listOf(
        GuideKitStep(
            targetBounds = permissionBounds,
            title = stringResource(R.string.qibla_location_permissions),
            description = stringResource(R.string.qibla_onboarding_location),
            primaryButtonText = nextLabel,
            instructionBottomPadding = bottomPadding,
        ),
        GuideKitStep(
            targetBounds = compassBounds,
            title = stringResource(R.string.qibla_qibla_compass),
            description = stringResource(R.string.qibla_onboarding_compass),
            primaryButtonText = nextLabel,
            instructionBottomPadding = bottomPadding,
            targetHighlightOverride = GuideKitTargetHighlightStyleOverride(
                shape = GuideKitTargetHighlightShape.Circle,
            ),
        ),
        GuideKitStep(
            targetBounds = helpBounds,
            title = stringResource(R.string.qibla_qibla_guide),
            description = stringResource(
                if (permanentSidebar) R.string.qibla_onboarding_help_panel
                else R.string.qibla_onboarding_help_button
            ),
            primaryButtonText = stringResource(R.string.commons_done),
            instructionBottomPadding = bottomPadding,
        ),
    )

    BackHandler(onBack = onComplete)
    GuideKit(
        steps = steps,
        initialStepIndex = stepIndex,
        onStepChanged = { stepIndex = it },
        onSkipped = onComplete,
        onFinished = onComplete,
        style = rememberToolGuideStyle(
            colors = colors,
            instructionAlignment = if (wideLayout) Alignment.BottomEnd else Alignment.BottomCenter,
        ),
        modifier = modifier,
    )
}

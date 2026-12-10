package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.rememberToolGuideStyle
import io.github.tharukack.guidekit.GuideKit
import io.github.tharukack.guidekit.GuideKitInstructionBoxStyleOverride
import io.github.tharukack.guidekit.GuideKitStep

internal enum class IbadahGuideTarget(@StringRes val title: Int, @StringRes val description: Int) {
    Dnd(R.string.ibadah_dnd_title, R.string.ibadah_guide_dnd),
    BatterySaver(R.string.ibadah_guide_battery_title, R.string.ibadah_guide_battery),
    Exit(R.string.ibadah_mode_end, R.string.ibadah_guide_exit),
    Tools(R.string.ibadah_mode_tools, R.string.ibadah_guide_tools),
    Apps(R.string.ibadah_mode_edit_apps, R.string.ibadah_guide_apps),
}

@Composable
internal fun IbadahHomeOnboarding(
    bounds: Map<IbadahGuideTarget, Rect>,
    bringIntoView: suspend (IbadahGuideTarget) -> Unit,
    onComplete: () -> Unit,
) {
    var stepIndex by rememberSaveable { mutableIntStateOf(0) }
    val currentTarget = IbadahGuideTarget.entries[stepIndex]
    BackHandler(onBack = onComplete)

    BoxWithConstraints(Modifier.fillMaxSize()) {
        LaunchedEffect(currentTarget, maxWidth, maxHeight) { bringIntoView(currentTarget) }

        val sideBySide = maxWidth >= 600.dp && maxHeight < 540.dp
        val safe = WindowInsets.safeDrawing.asPaddingValues()
        val direction = LocalLayoutDirection.current
        val outerPadding = PaddingValues.Absolute(
            left = safe.calculateLeftPadding(direction) + 12.dp,
            top = safe.calculateTopPadding() + 12.dp,
            right = safe.calculateRightPadding(direction) + 12.dp,
            bottom = safe.calculateBottomPadding() + 12.dp,
        )
        val steps = IbadahGuideTarget.entries.map { target ->
            val targetBounds = bounds[target]
            val topAction = target == IbadahGuideTarget.Dnd || target == IbadahGuideTarget.BatterySaver
            val alignment = when {
                sideBySide && topAction -> Alignment.CenterStart
                sideBySide -> Alignment.CenterEnd
                topAction -> Alignment.BottomCenter
                (targetBounds?.center?.y ?: constraints.maxHeight.toFloat()) < constraints.maxHeight / 2f ->
                    Alignment.BottomCenter
                else -> Alignment.TopCenter
            }
            GuideKitStep(
                targetBounds = targetBounds,
                title = stringResource(target.title),
                description = stringResource(target.description),
                primaryButtonText = stringResource(
                    if (target == IbadahGuideTarget.Apps) R.string.commons_done else R.string.ibadah_guide_next,
                ),
                instructionBoxOverride = GuideKitInstructionBoxStyleOverride(
                    alignment = alignment,
                    outerPadding = outerPadding,
                    maxWidth = if (sideBySide) minOf(320.dp, maxWidth / 2) else 420.dp,
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = if (maxHeight < 540.dp) 12.dp else 20.dp,
                    ),
                ),
            )
        }
        GuideKit(
            steps = steps,
            initialStepIndex = stepIndex,
            onStepChanged = { stepIndex = it },
            onSkipped = onComplete,
            onFinished = onComplete,
            style = rememberToolGuideStyle(),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

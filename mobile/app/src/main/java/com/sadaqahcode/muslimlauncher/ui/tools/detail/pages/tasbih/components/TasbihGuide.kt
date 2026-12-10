package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.rememberToolGuideStyle
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import io.github.tharukack.guidekit.GuideKit
import io.github.tharukack.guidekit.GuideKitAnchor
import io.github.tharukack.guidekit.GuideKitArrowConfigOverride
import io.github.tharukack.guidekit.GuideKitStep
import io.github.tharukack.guidekit.GuideKitStyle
import io.github.tharukack.guidekit.GuideKitTargetHighlightShape
import io.github.tharukack.guidekit.GuideKitTargetHighlightStyleOverride

@Composable
fun TasbihGuide(
    visible: Boolean,
    language: String,
    libraryPickerBounds: Rect?,
    permanentSidebar: Boolean,
    pickerBounds: Rect?,
    favoriteBounds: Rect?,
    hapticBounds: Rect?,
    counterBounds: Rect?,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    style: GuideKitStyle = rememberToolGuideStyle(),
) {
    if (!visible) return

    val steps = buildList {
        // step 1: picker (conditional)
        if (permanentSidebar) {
            libraryPickerBounds?.let { bounds ->
                add(
                    GuideKitStep(
                        targetBounds = bounds,
                        title = stringResource(R.string.tasbih_dhikr_mode),
                        description = stringResource(R.string.tasbih_choose_free_dhikr_or_a_guided),
                        arrowConfigOverride = GuideKitArrowConfigOverride(
                            from = GuideKitAnchor.TopRight,
                            to = GuideKitAnchor.BottomCenter,
                        ),
                    )
                )
            }
        } else {
            pickerBounds?.let { bounds ->
                add(
                    GuideKitStep(
                        targetBounds = bounds,
                        title = stringResource(R.string.tasbih_choose_dhikr),
                        description = stringResource(R.string.tasbih_tap_here_to_open_the_dhikr),
                        arrowConfigOverride = GuideKitArrowConfigOverride(
                            from = GuideKitAnchor.TopRight,
                            to = GuideKitAnchor.BottomCenter,
                        ),
                    )
                )
            }
        }

        // step 2: favorite
        favoriteBounds?.let { bounds ->
            add(
                GuideKitStep(
                    targetBounds = bounds,
                    title = stringResource(R.string.tasbih_favorite),
                    description = stringResource(R.string.tasbih_pin_this_dhikr_so_you_can),
                    arrowConfigOverride = GuideKitArrowConfigOverride(
                        from = GuideKitAnchor.TopRight,
                        to = GuideKitAnchor.BottomCenter,
                    ),
                )
            )
        }

        // step 3: haptic
        hapticBounds?.let { bounds ->
            add(
                GuideKitStep(
                    targetBounds = bounds,
                    title = stringResource(R.string.tasbih_feedback),
                    description = stringResource(R.string.tasbih_choose_vibration_or_sound_each_time),
                    arrowConfigOverride = GuideKitArrowConfigOverride(
                        from = GuideKitAnchor.TopRight,
                        to = GuideKitAnchor.BottomCenter,
                    ),
                )
            )
        }

        // step 4: counter
        counterBounds?.let { bounds ->
            add(
                GuideKitStep(
                    targetBounds = bounds,
                    title = stringResource(R.string.tasbih_count),
                    description = stringResource(R.string.tasbih_tap_here_to_start_counting_your),
                    arrowConfigOverride = GuideKitArrowConfigOverride(
                        from = GuideKitAnchor.TopRight,
                        to = GuideKitAnchor.BottomCenter,
                    ),
                    targetHighlightOverride = GuideKitTargetHighlightStyleOverride(
                        shape = GuideKitTargetHighlightShape.Circle,
                    ),
                )
            )
        }
    }

    if (steps.isEmpty()) return

    val nextLabel = stringResource(R.string.tasbih_guide_next)
    val finishLabel = stringResource(R.string.tasbih_finish)
    GuideKit(
        steps = steps.mapIndexed { index, step ->
            step.copy(primaryButtonText = if (index == steps.lastIndex) finishLabel else nextLabel)
        },
        style = style,
        onSkipped = onComplete,
        onFinished = onComplete,
        modifier = modifier,
    )
}
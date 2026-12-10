package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.qibla.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import kotlin.math.PI
import kotlin.math.sin

private const val DEMO_POINTS = 120

@Composable
internal fun FigureEightDemo(scheme: ColorScheme, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    var playing by remember { mutableStateOf(false) }

    LaunchedEffect(playing) {
        if (playing) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMillis = 3_600, easing = LinearEasing))
            playing = false
        }
    }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .widthIn(max = 340.dp)
                .fillMaxWidth()
                .height(104.dp)
                .clip(RoundedCornerShape(16.dp))
                .drawWithCache {
                    val center = Offset(size.width / 2, size.height / 2)
                    val horizontalRadius = size.width * 0.34f
                    val verticalRadius = size.height * 0.26f
                    fun point(fraction: Float): Offset {
                        val angle = fraction * 2 * PI
                        return Offset(
                            center.x + horizontalRadius * sin(angle).toFloat(),
                            center.y - verticalRadius * sin(2 * angle).toFloat(),
                        )
                    }

                    val path = Path().apply {
                        moveTo(center.x, center.y)
                        for (i in 1..DEMO_POINTS) {
                            val position = point(i.toFloat() / DEMO_POINTS)
                            lineTo(position.x, position.y)
                        }
                        close()
                    }

                    onDrawBehind {
                        drawRect(scheme.surfaceContainer)
                        drawPath(path, scheme.outlineVariant, style = Stroke(width = 2.dp.toPx()))
                        val marker = point(progress.value)
                        drawCircle(scheme.primary, 8.dp.toPx(), marker)
                        drawCircle(scheme.onPrimary, 3.dp.toPx(), marker)
                    }
                },
        )

        TextButton(
            onClick = { playing = !playing },
            colors = ButtonDefaults.textButtonColors(contentColor = scheme.primary),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            Text(stringResource(
                if (playing) R.string.qibla_calibration_demo_stop else R.string.qibla_calibration_demo_play,
            ))
        }
    }
}

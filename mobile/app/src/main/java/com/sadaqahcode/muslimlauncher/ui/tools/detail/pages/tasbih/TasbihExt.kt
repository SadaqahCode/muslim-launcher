package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.title
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.transliteration

val DefaultDhikrTargets = listOf(33, 99, 100, 0)


@Composable
fun Modifier.swipeNavigate(
    enabled: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
): Modifier {
    val previous by rememberUpdatedState(onPrevious)
    val next by rememberUpdatedState(onNext)

    if (!enabled) return this

    return pointerInput(Unit) {
        var total = 0f
        val threshold = 64.dp.toPx()

        detectHorizontalDragGestures(
            onDragStart = {
                total = 0f
            },
            onDragEnd = {
                when {
                    total <= -threshold -> next()
                    total >= threshold -> previous()
                }

                total = 0f
            },
            onDragCancel = {
                total = 0f
            },
        ) { _, dragAmount ->
            total += dragAmount
        }
    }
}
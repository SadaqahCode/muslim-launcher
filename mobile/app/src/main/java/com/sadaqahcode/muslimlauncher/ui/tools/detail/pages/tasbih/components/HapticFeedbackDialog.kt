package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.HapticMode
import com.sadaqahcode.muslimlauncher.ui.components.ScrimDialog
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R


@Composable
fun HapticFeedbackDialog(
    current: HapticMode,
    language: String,
    onSelect: (HapticMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    ScrimDialog(onDismiss = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.tasbih_touch_feedback),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                )
                Text(
                    text = stringResource(R.string.tasbih_choose_how_your_device_responds_to),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                FeedbackRow(
                    title = stringResource(R.string.tasbih_haptic),
                    subtitle = stringResource(R.string.tasbih_subtle_system_tuned_vibration_respects_your),
                    selected = current == HapticMode.Haptic,
                    onClick = { onSelect(HapticMode.Haptic) },
                )
                FeedbackRow(
                    title = stringResource(R.string.tasbih_vibration),
                    subtitle = stringResource(R.string.tasbih_direct_motor_vibration_fires_even_when),
                    selected = current == HapticMode.Vibration,
                    onClick = { onSelect(HapticMode.Vibration) },
                )
                FeedbackRow(
                    title = stringResource(R.string.tasbih_silent),
                    subtitle = stringResource(R.string.tasbih_no_tactile_feedback),
                    selected = current == HapticMode.Silent,
                    onClick = { onSelect(HapticMode.Silent) },
                )
            }
        }
    }
}

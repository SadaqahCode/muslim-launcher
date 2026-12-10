package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.Actions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.DefaultDhikrTargets
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.TasbihUiState
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R


@Composable
fun ControlDock(
    state: TasbihUiState,
    language: String,
    actions: Actions,
    scheme: ColorScheme,
    modifier: Modifier,
) {
    Row(
        modifier = modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .glass(RoundedCornerShape(28.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (state.autoRun) {
            DockAction(
                label = stringResource(R.string.tasbih_previous),
                enabled = state.entryIndex > 0,
                onClick = actions.onPrevious,
                scheme = scheme,
                modifier = Modifier.weight(1f),
            )
            ResetControl(state.confirmingReset, state.count > 0, language, actions.onReset)
            DockAction(
                label = if (state.isLastEntry) stringResource(R.string.tasbih_finish)
                else stringResource(R.string.tasbih_skip),
                enabled = true,
                onClick = actions.onNext,
                scheme = scheme,
                modifier = Modifier.weight(1f),
            )
        } else {
            SegmentedPicker(
                labels = DefaultDhikrTargets.map { if (it == 0) stringResource(R.string.tasbih_free) else "$it" },
                selectedIndex = DefaultDhikrTargets.indexOf(state.freeTarget),
                onSelect = { i -> actions.onSelectTarget(DefaultDhikrTargets[i]) },
                scheme = scheme,
                modifier = Modifier.weight(1f),
            )
            ResetControl(state.confirmingReset, state.count > 0, language, actions.onReset)
        }
    }
}
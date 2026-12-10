package com.sadaqahcode.muslimlauncher.ui.ibadah.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BatterySaver
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.ibadah.IbadahSystemStatus

@Composable
internal fun IbadahSystemActions(
    status: IbadahSystemStatus,
    textScale: AppTextSize,
    onDndClick: () -> Unit,
    onBatterySaverClick: () -> Unit,
    dndModifier: Modifier = Modifier,
    batterySaverModifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(onClick = onDndClick, modifier = dndModifier) {
            Icon(Icons.Outlined.DoNotDisturbOn, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(
                    if (status.dndActive) R.string.ibadah_dnd_turn_off
                    else R.string.ibadah_dnd_turn_on,
                ),
                style = textScale.scaled(MaterialTheme.typography.labelLarge),
            )
        }

        IconButton(onClick = onBatterySaverClick, modifier = batterySaverModifier) {
            Icon(
                Icons.Outlined.BatterySaver,
                contentDescription = stringResource(
                    if (status.batterySaverActive) R.string.ibadah_battery_saver_on
                    else R.string.ibadah_battery_saver,
                ),
                tint = if (status.batterySaverActive) colors.primary else colors.onSurfaceVariant,
            )
        }
    }
}

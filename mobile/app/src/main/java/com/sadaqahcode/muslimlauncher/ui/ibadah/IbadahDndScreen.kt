package com.sadaqahcode.muslimlauncher.ui.ibadah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBackIos
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberScreenLayout
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahDetailBottomPadding
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahSurface
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.ibadahDetailTopPadding
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
internal fun IbadahDndScreen(
    status: IbadahSystemStatus,
    textScale: AppTextSize,
    onBack: () -> Unit,
    onOpenAccessSettings: () -> Unit,
    onToggleDnd: () -> Unit,
) {
    val typography = MaterialTheme.typography
    val colors = MaterialTheme.colorScheme
    val screen = rememberScreenLayout()
    val state = rememberLazyListState()
    val scrollbar = rememberSoftScrollbarSettings()

    IbadahSurface {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Outlined.ArrowBackIos,
                    contentDescription = stringResource(R.string.ibadah_dnd_back),
                    tint = colors.onSurface,
                )
            }
            Text(
                text = stringResource(R.string.ibadah_dnd_title),
                style = textScale.scaled(typography.titleLarge),
                color = colors.onSurface,
            )
        }

        LazyColumnScrollbar(
            state = state,
            settings = scrollbar,
            modifier = Modifier.weight(1f).widthIn(max = 560.dp).fillMaxWidth(),
        ) {
            LazyColumn(
                state = state,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 24.dp,
                    top = ibadahDetailTopPadding(screen.heightDp),
                    end = 24.dp,
                    bottom = IbadahDetailBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                item(key = "intro") {
                    Text(
                        text = stringResource(R.string.ibadah_dnd_intro),
                        style = textScale.scaled(typography.bodyLarge),
                        color = colors.onSurface,
                    )
                }

                item(key = "access") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.ibadah_dnd_access_step),
                            style = textScale.scaled(typography.titleMedium),
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(
                                if (status.dndAccessGranted) R.string.ibadah_dnd_access_granted
                                else R.string.ibadah_dnd_access_hint,
                            ),
                            style = textScale.scaled(typography.bodyMedium),
                            color = colors.onSurfaceVariant,
                        )
                        if (!status.dndAccessGranted) {
                            Button(onClick = onOpenAccessSettings) {
                                Text(
                                    stringResource(R.string.ibadah_dnd_open_access),
                                    style = textScale.scaled(typography.labelLarge),
                                )
                            }
                        }
                    }
                }

                item(key = "enable") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.ibadah_dnd_enable_step),
                            style = textScale.scaled(typography.titleMedium),
                            color = colors.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.ibadah_dnd_enable_hint),
                            style = textScale.scaled(typography.bodyMedium),
                            color = colors.onSurfaceVariant,
                        )
                        if (status.dndActive) {
                            OutlinedButton(onClick = onToggleDnd) {
                                Text(
                                    stringResource(R.string.ibadah_dnd_turn_off),
                                    style = textScale.scaled(typography.labelLarge),
                                )
                            }
                        } else {
                            Button(onClick = onToggleDnd, enabled = status.dndAccessGranted) {
                                Text(
                                    stringResource(R.string.ibadah_dnd_turn_on),
                                    style = textScale.scaled(typography.labelLarge),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

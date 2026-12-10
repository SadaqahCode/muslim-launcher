package com.sadaqahcode.muslimlauncher.ui.home.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R

@Composable
internal fun EmptyPinnedHint(textScale: AppTextSize) {
    val lc = LocalLegibleColors.current

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            stringResource(R.string.home_no_pins),
            style = textScale.scaled(MaterialTheme.typography.titleMedium),
            color = lc.scheme.onBackground,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.home_no_pins_hint),
            style = textScale.scaled(MaterialTheme.typography.bodySmall),
            color = lc.scheme.onBackground.copy(alpha = 0.7f),
            textAlign = TextAlign.Start,
        )
    }
}
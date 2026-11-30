package com.sadaqahcode.muslimlauncher.ui.tools.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.components.BodyLink
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors

@Composable
internal fun ToolsFooter(
    textScale: AppTextSize,
    onContribute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lc = LocalLegibleColors.current
    val typography = MaterialTheme.typography

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = 24.dp,
                bottom = 8.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.tools_footer_description),
            modifier = Modifier.widthIn(max = 360.dp),
            style = textScale.scaled(typography.bodySmall),
            color = lc.scheme.onBackground.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
        )

        BodyLink(
            text = stringResource(R.string.tools_footer_contribute),
            onClick = onContribute,
            style = textScale.scaled(typography.labelLarge),
            color = lc.scheme.onBackground,
        )
    }
}
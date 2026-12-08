package com.sadaqahcode.muslimlauncher.ui.tools.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.components.SetupFeedbackFooter
import com.sadaqahcode.muslimlauncher.ui.theme.LocalLegibleColors

@Composable
internal fun ToolsFooter(
    textScale: AppTextSize,
    onContribute: () -> Unit,
) {
    val textColor = LocalLegibleColors.current.scheme.onBackground
    SetupFeedbackFooter(
        description = stringResource(R.string.tools_footer_description),
        actionLabel = stringResource(R.string.tools_footer_contribute),
        textScale = textScale,
        enabled = true,
        onFeedback = onContribute,
        descriptionColor = textColor.copy(alpha = 0.8f),
        actionColor = textColor,
    )
}

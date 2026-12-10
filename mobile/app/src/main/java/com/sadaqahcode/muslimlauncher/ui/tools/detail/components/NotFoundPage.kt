package com.sadaqahcode.muslimlauncher.ui.tools.detail.components

import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.UserSettings
import com.sadaqahcode.muslimlauncher.ui.common.layout.AppBarPage
import com.sadaqahcode.muslimlauncher.ui.theme.Wallpaper

@Composable
internal fun NotFoundPage(
    onClose: () -> Unit,
    settings: UserSettings,
    scheme: ColorScheme,
    textScale: AppTextSize,
    paddingTop: Dp,
    useCollapsingBar: Boolean,
    paddingTopEnabled: Boolean,
) {
    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings = settings, modifier = Modifier.fillMaxSize())
        AppBarPage(
            title = stringResource(R.string.tools_tool_not_found),
            textScale = textScale,
            onBack = onClose,
            useCollapsingBar = useCollapsingBar,
            paddingTop = paddingTop,
            paddingTopEnabled = paddingTopEnabled,
        ) { innerPadding ->
            NotFoundContent(innerPadding, scheme = scheme, textScale = textScale)
        }
    }
}

@Composable
private fun NotFoundContent(
    contentPadding: PaddingValues,
    scheme: ColorScheme,
    textScale: AppTextSize,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(ToolPageDefaults.contentPadding(contentPadding)),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        ToolPageCard {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.tools_this_tool_is_not_available),
                    style = textScale.scaled(MaterialTheme.typography.bodyLarge),
                    color = scheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.tools_it_may_have_been_removed_or),
                    style = textScale.scaled(MaterialTheme.typography.bodySmall),
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}
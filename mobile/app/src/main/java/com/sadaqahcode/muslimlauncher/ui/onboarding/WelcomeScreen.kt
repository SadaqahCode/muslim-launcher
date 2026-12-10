package com.sadaqahcode.muslimlauncher.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize

@Composable
internal fun WelcomeScreen(
    textScale: AppTextSize,
    onContinue: () -> Unit,
    onSetDefault: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    BackHandler(onBack = onContinue)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = colors.primary,
                    style = textScale.scaled(typography.labelLarge),
                )
                Text(
                    text = stringResource(R.string.welcome_title),
                    modifier = Modifier.semantics { heading() },
                    color = colors.onSurface,
                    style = textScale.scaled(typography.headlineLarge),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.welcome_description),
                    color = colors.onSurfaceVariant,
                    style = textScale.scaled(typography.bodyLarge),
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                text = stringResource(R.string.welcome_privacy),
                color = colors.onSurface,
                style = textScale.scaled(typography.bodyMedium),
                textAlign = TextAlign.Center,
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.welcome_try),
                        style = textScale.scaled(typography.labelLarge),
                        textAlign = TextAlign.Center,
                    )
                }
                TextButton(onClick = onSetDefault) {
                    Text(
                        text = stringResource(R.string.welcome_set_default),
                        style = textScale.scaled(typography.labelLarge),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

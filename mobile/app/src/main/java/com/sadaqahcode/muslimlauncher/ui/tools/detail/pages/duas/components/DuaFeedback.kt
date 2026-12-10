package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import com.sadaqahcode.muslimlauncher.R

// ──────────────────────────────────────────────
// Loading
// ──────────────────────────────────────────────

@Composable
fun DuaLoading(
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                color = colors.primary,
            )

            Text(
                text = stringResource(R.string.dua_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Empty
// ──────────────────────────────────────────────

@Composable
fun DuaEmpty(
    message: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ──────────────────────────────────────────────
// Error
// ──────────────────────────────────────────────

@Composable
fun DuaError(
    message: String?,
    language: String,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.dua_unable_to_load_supplications),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )

            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            TextButton(
                onClick = onRetry,
                enabled = !refreshing,
            ) {
                Text(
                    text = duaRetryLabel(language),
                    color = if (refreshing) {
                        colors.onSurfaceVariant
                    } else {
                        colors.primary
                    },
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
// Non-blocking content notice
// ──────────────────────────────────────────────

@Composable
fun DuaContentNotice(
    language: String,
    fallback: Boolean,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val glassColors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(16.dp),
            )
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (fallback) {
                stringResource(R.string.dua_showing_built_in_content)
            } else {
                stringResource(R.string.dua_unable_to_update_content)
            },
            style = MaterialTheme.typography.labelMedium,
            color = glassColors.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
        )

        TextButton(
            onClick = onRetry,
            enabled = !refreshing,
        ) {
            Text(
                text = duaRetryLabel(language),
                color = if (refreshing) {
                    glassColors.onSurfaceVariant
                } else {
                    glassColors.primary
                },
            )
        }
    }
}

// ──────────────────────────────────────────────
// Localized labels
// ──────────────────────────────────────────────

@Composable
internal fun duaReadingCountLabel(
    count: Int,
    language: String,
): String =
    pluralStringResource(R.plurals.dua_reading_count, count, count)

@Composable
internal fun duaGroupCountLabel(
    count: Int,
    language: String,
): String =
    pluralStringResource(R.plurals.dua_group_count, count, count)

@Composable
internal fun duaRefreshLabel(
    language: String,
): String =
    stringResource(R.string.dua_refresh)

@Composable
internal fun duaRetryLabel(
    language: String,
): String =
    stringResource(R.string.dua_retry)

@Composable
internal fun duaFavoriteLabel(
    favorite: Boolean,
    language: String,
): String =
    if (favorite) {
        stringResource(R.string.dua_remove_from_favorites)
    } else {
        stringResource(R.string.dua_add_to_favorites)
    }
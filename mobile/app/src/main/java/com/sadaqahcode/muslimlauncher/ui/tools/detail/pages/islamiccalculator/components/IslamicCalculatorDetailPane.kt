package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.IslamicCalculatorUiState
import com.sadaqahcode.muslimlauncher.util.AppLinks
import com.sadaqahcode.muslimlauncher.util.AppUtils
import my.nanihadesuka.compose.ColumnScrollbar

@Composable
fun IslamicCalculatorDetailPane(
    toolTitle: String,
    state: IslamicCalculatorUiState,
    language: String,
    actions: IslamicCalculatorActions,
    expanded: Boolean,
    detailEntryId: Int,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
    currencyAction: @Composable () -> Unit,
) {
    val selected = state.selectedType

    val scrollbar = rememberSoftScrollbarSettings()

    Column(
        modifier = modifier,
    ) {

        IslamicCalculatorDetailHeader(
            title = selected?.calculatorTitle(language)
                ?: toolTitle,
            language = language,
            expanded = expanded,
            onClose = onClose,
            colors = lcColors,
            currencyAction = currencyAction,
        )

        if (selected == null) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = calculatorChooseLabel(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = lcColors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

        } else {

            key(
                selected,
                state.currency,
                detailEntryId,
            ) {

                val scrollState = rememberScrollState(
                    initial = 0,
                )

                ColumnScrollbar(
                    state = scrollState,
                    settings = scrollbar,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                top = 8.dp,
                                bottom = 24.dp,
                            ),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp),
                    ) {

                        // ──────────────────────────────────
                        // Preference errors
                        // ──────────────────────────────────

                        IslamicCalculatorPreferenceErrors(
                            state = state,
                            actions = actions,
                            language = language,
                            colors = defaultColors,
                        )

                        // ──────────────────────────────────
                        // Calculator content
                        // ──────────────────────────────────

                        when (selected) {

                            IslamicCalculatorType.INCOME_ZAKAT -> {

                                IncomeZakatContent(
                                    state = state,
                                    language = language,
                                    actions = actions,
                                    colors = defaultColors,
                                    lcColors = lcColors,
                                )
                            }

                            IslamicCalculatorType.WEALTH_ZAKAT -> {

                                WealthZakatContent(
                                    state = state,
                                    language = language,
                                    actions = actions,
                                    colors = defaultColors,
                                    lcColors = lcColors,
                                )
                            }

                            IslamicCalculatorType.FITR_ZAKAT -> {

                                FitrZakatContent(
                                    state = state,
                                    language = language,
                                    actions = actions,
                                    colors = defaultColors,
                                    lcColors = lcColors,
                                )
                            }

                            IslamicCalculatorType.FIDYA -> {

                                FidyaContent(
                                    state = state,
                                    language = language,
                                    actions = actions,
                                    colors = defaultColors,
                                    lcColors = lcColors,
                                )
                            }

                            IslamicCalculatorType.KAFFARAH -> {

                                KaffarahContent(
                                    state = state,
                                    language = language,
                                    actions = actions,
                                    colors = defaultColors,
                                    lcColors = lcColors,
                                )
                            }
                        }

                        // ──────────────────────────────────
                        // Extended educational content
                        // ──────────────────────────────────

                        IslamicCalculatorLearnMoreCard(
                            item = selected,
                            language = language,
                            colors = defaultColors,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IslamicCalculatorDetailHeader(
    title: String,
    language: String,
    expanded: Boolean,
    onClose: () -> Unit,
    colors: ColorScheme,
    currencyAction: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageHeader(
            language = language,
            onClose = onClose,
            showSidebar = expanded,
            scheme = colors,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = 8.dp,
                        vertical = 10.dp,
                    ),
            )
            currencyAction()
        }
    }
}

@Composable
private fun IslamicCalculatorPreferenceErrors(
    state: IslamicCalculatorUiState,
    actions: IslamicCalculatorActions,
    language: String,
    colors: ColorScheme,
) {

    if (state.hasPreferencesReadError) {

        IslamicCalculatorPreferenceErrorCard(
            message = calculatorPreferencesReadErrorLabel(
                language,
            ),
            actionLabel = calculatorRetryLabel(language),
            onAction = actions.onRetryPreferences,
            colors = colors,
        )
    }

    if (state.hasPreferencesWriteError) {

        IslamicCalculatorPreferenceErrorCard(
            message = calculatorPreferencesWriteErrorLabel(
                language,
            ),
            actionLabel = calculatorDismissLabel(language),
            onAction = actions.onClearPreferencesWriteError,
            colors = colors,
        )
    }
}

@Composable
private fun IslamicCalculatorPreferenceErrorCard(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    colors: ColorScheme,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(16.dp),
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.error,
        )

        TextButton(
            onClick = onAction,
            colors = ButtonDefaults.textButtonColors(
                contentColor = colors.primary,
            ),
            modifier = Modifier.align(Alignment.End),
        ) {
            Text(text = actionLabel)
        }
    }
}

@Composable
private fun IslamicCalculatorLearnMoreCard(
    item: IslamicCalculatorType,
    language: String,
    colors: ColorScheme,
) {
    val context = LocalContext.current

    var hasOpenError by remember(item) {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(20.dp),
            ),
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    role = Role.Button,
                    onClick = {

                        hasOpenError = false

                        try {
                            AppUtils.openLink(
                                context = context,
                                url = item.calculatorArticleUrl() + "?lang=" +language,
                            )
                        } catch (_: IllegalArgumentException) {

                            hasOpenError = true
                        }
                    },
                )
                .heightIn(min = 72.dp)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(12.dp),
        ) {

            Icon(
                imageVector =
                    Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(24.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {

                Text(
                    text = calculatorLearnMoreLabel(language),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                )

                Text(
                    text = calculatorLearnMoreDescription(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )

                Text(
                    text = calculatorExternalBrowserLabel(language),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }

        if (hasOpenError) {

            Text(
                text = calculatorOpenLinkErrorLabel(language),
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
                modifier = Modifier.padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 12.dp,
                ),
            )
        }
    }
}

private fun IslamicCalculatorType.calculatorArticleUrl(): String =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            AppLinks.INCOME_ZAKAT

        IslamicCalculatorType.WEALTH_ZAKAT ->
            AppLinks.WEALTH_ZAKAT

        IslamicCalculatorType.FITR_ZAKAT ->
            AppLinks.ZAKAT_AL_FITR

        IslamicCalculatorType.FIDYA ->
            AppLinks.FIDYA

        IslamicCalculatorType.KAFFARAH ->
            AppLinks.KAFFARAH
    }
package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.description
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.displayTitle
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.ui.tools.detail.components.PageHeader
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaActions
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.AsmaulHusnaUiState
import kotlinx.coroutines.launch
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun AsmaulHusnaDetailPane(
    toolTitle: String,
    state: AsmaulHusnaUiState,
    language: String,
    actions: AsmaulHusnaActions,
    expanded: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    // Reset reader state when the selected name changes.
    key(state.selectedId) {
        AsmaulHusnaDetailContent(
            toolTitle = toolTitle,
            state = state,
            language = language,
            actions = actions,
            expanded = expanded,
            onClose = onClose,
            modifier = modifier,
            lcColors = lcColors,
            defaultColors = defaultColors,
        )
    }
}

@Composable
private fun AsmaulHusnaDetailContent(
    toolTitle: String,
    state: AsmaulHusnaUiState,
    language: String,
    actions: AsmaulHusnaActions,
    expanded: Boolean,
    onClose: () -> Unit,
    modifier: Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    val selected = state.selectedItem

    // Non-saveable detail scroll state.
    // Reopening a detail starts from the top.
    val listState = remember {
        LazyListState()
    }

    val scrollbar = rememberSoftScrollbarSettings()
    val scope = rememberCoroutineScope()

    val title = selected?.displayTitle(language)
        ?: toolTitle

    val showToolbarTitle by remember(
        listState,
        selected != null,
    ) {
        derivedStateOf {
            selected == null ||
                    listState.firstVisibleItemIndex > 0
        }
    }

    BoxWithConstraints(
        modifier = modifier,
    ) {
        val compact = maxHeight < 400.dp

        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            AsmaulHusnaDetailHeader(
                title = title,
                position = state.selectedPosition,
                total = state.totalCount,
                language = language,
                expanded = expanded,
                showTitle = showToolbarTitle,
                hasPrevious = state.hasPrevious,
                hasNext = state.hasNext,
                hasSelection = state.hasSelection,
                onPrevious = actions.onPrevious,
                onNext = actions.onNext,
                onClose = onClose,
                onScrollToTop = {
                    if (selected != null) {
                        scope.launch {
                            listState.animateScrollToItem(0)
                        }
                    }
                },
                colors = lcColors,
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
                        text = asmaulHusnaChooseLabel(
                            language,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = lcColors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                val description = selected
                    .description(language)
                    ?.takeIf { it.isNotBlank() }

                LazyColumnScrollbar(
                    state = listState,
                    settings = scrollbar,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = if (compact) 12.dp else 16.dp,
                            end = if (compact) 12.dp else 16.dp,
                            top = 8.dp,
                            bottom = 24.dp,
                        ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                if (compact) 12.dp else 20.dp,
                            ),
                    ) {
                        item(
                            key = "name-${selected.id}",
                            contentType = "name-hero",
                        ) {
                            AsmaulHusnaNameHero(
                                item = selected,
                                language = language,
                                compact = compact,
                                colors = defaultColors,
                            )
                        }

                        if (description != null) {
                            item(
                                key = "description-${selected.id}",
                                contentType = "description",
                            ) {
                                AsmaulHusnaDescription(
                                    description = description,
                                    language = language,
                                    colors = lcColors,
                                    glassColors = defaultColors,
                                )
                            }
                        }

                        if (selected.references.isNotEmpty()) {
                            item(
                                key = "references-${selected.id}",
                                contentType = "references",
                            ) {
                                AsmaulHusnaReferences(
                                    references = selected.references,
                                    language = language,
                                    colors = lcColors,
                                    glassColors = defaultColors,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ──────────────────────────────────────────────
// Header
// ──────────────────────────────────────────────

@Composable
private fun AsmaulHusnaDetailHeader(
    title: String,
    position: Int,
    total: Int,
    language: String,
    expanded: Boolean,
    showTitle: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    hasSelection: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
    onScrollToTop: () -> Unit,
    colors: ColorScheme,
) {
    val titleAlpha by animateFloatAsState(
        targetValue = if (showTitle) 1f else 0f,
        animationSpec = tween(
            durationMillis = 180,
        ),
        label = "asmaulHusnaToolbarTitle",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PageHeader(
                language = language,
                onClose = onClose,
                showSidebar = expanded,
                scheme = colors,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (showTitle || titleAlpha > 0f) {
                        Text(
                            text = title,
                            style =
                                MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(titleAlpha)
                                .clickable(
                                    enabled =
                                        showTitle && hasSelection,
                                    onClickLabel =
                                        asmaulHusnaScrollTopLabel(
                                            language,
                                        ),
                                    onClick = onScrollToTop,
                                )
                                .padding(
                                    horizontal = 8.dp,
                                    vertical = 10.dp,
                                ),
                        )
                    }
                }
            }
        }

        if (hasSelection) {
            AsmaulHusnaNavigation(
                position = position,
                total = total,
                language = language,
                hasPrevious = hasPrevious,
                hasNext = hasNext,
                onPrevious = onPrevious,
                onNext = onNext,
                colors = colors,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Previous / Next navigation
// ──────────────────────────────────────────────

@Composable
private fun AsmaulHusnaNavigation(
    position: Int,
    total: Int,
    language: String,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onPrevious,
            enabled = hasPrevious,
        ) {
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription =
                    asmaulHusnaPreviousLabel(language),
                tint = colors.onSurface.copy(
                    alpha = if (hasPrevious) 1f else 0.3f,
                ),
            )
        }

        Text(
            text = "${position.toString().padStart(2, '0')} / $total",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )

        IconButton(
            onClick = onNext,
            enabled = hasNext,
        ) {
            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription =
                    asmaulHusnaNextLabel(language),
                tint = colors.onSurface.copy(
                    alpha = if (hasNext) 1f else 0.3f,
                ),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Primary Arabic name card
// ──────────────────────────────────────────────

@Composable
private fun AsmaulHusnaNameHero(
    item: AsmaulHusna,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
) {
    val showTransliteration =
        !isAsmaulHusnaArabicLocale(language)

    val latin = item.transliteration(language)
    val meaning = item.meaning(language)

    val arabicStyle = if (
        compact || item.arabic.length > 20
    ) {
        ArabicType.headlineMedium
    } else {
        ArabicType.headlineMedium.copy(
            fontSize =
                ArabicType.headlineMedium.fontSize * 1.6f,
            lineHeight =
                ArabicType.headlineMedium.lineHeight * 1.6f,
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(28.dp),
            )
            .padding(
                horizontal = if (compact) 16.dp else 24.dp,
                vertical = if (compact) 20.dp else 44.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(
            if (compact) 12.dp else 20.dp,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = item.arabic,
            style = arabicStyle.copy(
                textDirection = TextDirection.Rtl,
            ),
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (showTransliteration && latin.isNotBlank()) {
            Text(
                text = latin,
                style = if (compact) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (meaning.isNotBlank()) {
            Text(
                text = meaning,
                style = (
                        if (compact) {
                            MaterialTheme.typography.bodyLarge
                        } else {
                            MaterialTheme.typography.titleMedium
                        }
                        ).copy(
                        textDirection = TextDirection.Content,
                    ),
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ──────────────────────────────────────────────
// Optional explanation
// ──────────────────────────────────────────────

@Composable
private fun AsmaulHusnaDescription(
    description: String,
    language: String,
    colors: ColorScheme,
    glassColors: ColorScheme,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = asmaulHusnaDescriptionLabel(language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.padding(
                horizontal = 4.dp,
            ),
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge.copy(
                textDirection = TextDirection.Content,
            ),
            color = glassColors.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .glass(
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(20.dp),
        )
    }
}

// ──────────────────────────────────────────────
// Quran and Hadith references
// ──────────────────────────────────────────────

@Composable
private fun AsmaulHusnaReferences(
    references: List<String>,
    language: String,
    colors: ColorScheme,
    glassColors: ColorScheme,
) {
    val display = references
        .filter { it.isNotBlank() }
        .distinct()

    if (display.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = asmaulHusnaReferencesLabel(language),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
            modifier = Modifier.padding(
                horizontal = 4.dp,
            ),
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(
                    shape = RoundedCornerShape(20.dp),
                )
                .padding(horizontal = 16.dp),
        ) {
            display.forEachIndexed { index, reference ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = glassColors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )

                    Text(
                        text = reference,
                        style =
                            MaterialTheme.typography.bodyMedium,
                        color = glassColors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (index < display.lastIndex) {
                    HorizontalDivider(
                        color = glassColors.outlineVariant.copy(
                            alpha = 0.4f,
                        ),
                    )
                }
            }
        }
    }
}
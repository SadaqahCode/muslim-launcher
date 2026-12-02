package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.Result
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusnaDetail
import java.util.Locale
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.description
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
internal fun AsmaulHusnaDetailContent(
    item: AsmaulHusna?,
    detailResult: Result<AsmaulHusnaDetail>?,
    language: String,
    compact: Boolean,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    lcColors: ColorScheme,
    defaultColors: ColorScheme,
) {
    if (item == null) {
        Box(
            modifier = modifier.padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = asmaulHusnaChooseLabel(language),
                style = MaterialTheme.typography.bodyMedium,
                color = lcColors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        return
    }

    val normalizedLanguage = language
        .trim()
        .replace('_', '-')
        .substringBefore('-')
        .lowercase(Locale.ROOT)
        .let {
            if (it == "in") "id" else it
        }

    val detail = when (detailResult) {
        is Result.Success -> detailResult.data.takeIf {
            it.asmaulHusnaId == item.id &&
                    it.language == normalizedLanguage &&
                    it.description.isNotBlank()
        }

        else -> null
    }

    val scrollbar = rememberSoftScrollbarSettings()

    LazyColumnScrollbar(
        state = listState,
        settings = scrollbar,
        modifier = modifier,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (compact) 12.dp else 16.dp,
                end = if (compact) 12.dp else 16.dp,
                top = 4.dp,
                bottom = if (compact) 12.dp else 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(
                if (compact) 12.dp else 16.dp,
            ),
        ) {

            // ──────────────────────────────────────────────
            // Local reading card
            // ──────────────────────────────────────────────

            item(
                key = "asmaul-husna-reading-${item.id}",
                contentType = "asmaul-husna-reading-card",
            ) {
                AsmaulHusnaReadingCard(
                    item = item,
                    language = language,
                    compact = compact,
                    colors = defaultColors,
                )
            }

            // ──────────────────────────────────────────────
            // Remote detail card
            // ──────────────────────────────────────────────

            if (detail != null) {
                item(
                    key = "asmaul-husna-detail-${detail.asmaulHusnaId}-${detail.language}",
                    contentType = "asmaul-husna-detail-card",
                ) {
                    AsmaulHusnaDetailCard(
                        detail = detail,
                        language = language,
                        compact = compact,
                        colors = defaultColors,
                    )
                }
            }
        }
    }
}

@Composable
private fun AsmaulHusnaReadingCard(
    item: AsmaulHusna,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    var referencesExpanded by rememberSaveable(item.id) {
        mutableStateOf(false)
    }

    val description = item.description(language)
        ?.takeIf { it.isNotBlank() }

    val references = item.references
        .filter { it.isNotBlank() }
        .distinct()

    val contentPadding =
        if (compact) 14.dp else 20.dp

    val contentSpacing =
        if (compact) 12.dp else 18.dp

    val textSpacing =
        if (compact) 12.dp else 24.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(24.dp),
            )
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(
            contentSpacing,
        ),
    ) {
        Spacer(modifier = Modifier.height(textSpacing))

        AsmaulHusnaNameHero(
            item = item,
            language = language,
            compact = compact,
            colors = colors,
        )

        // Optional description.
        if (description != null) {
            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            AsmaulHusnaDescription(
                description = description,
                language = language,
                colors = colors,
            )

            Spacer(modifier = Modifier.height(textSpacing))
        }

        // Optional references.
        if (references.isNotEmpty()) {
            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            AsmaulHusnaReferenceSection(
                references = references,
                language = language,
                expanded = referencesExpanded,
                onToggle = {
                    referencesExpanded = !referencesExpanded
                },
                colors = colors,
            )
        }
    }
}

@Composable
private fun AsmaulHusnaDetailCard(
    detail: AsmaulHusnaDetail,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    var referencesExpanded by rememberSaveable(
        detail.asmaulHusnaId,
        detail.language,
    ) {
        mutableStateOf(false)
    }

    val references = detail.references
        .filter { it.isNotBlank() }
        .distinct()

    val contentPadding =
        if (compact) 14.dp else 20.dp

    val contentSpacing =
        if (compact) 12.dp else 18.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(24.dp),
            )
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(
            contentSpacing,
        ),
    ) {
        AsmaulHusnaDescription(
            description = detail.description,
            language = language,
            colors = colors,
        )

        if (references.isNotEmpty()) {
            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            AsmaulHusnaReferenceSection(
                references = references,
                language = language,
                expanded = referencesExpanded,
                onToggle = {
                    referencesExpanded = !referencesExpanded
                },
                colors = colors,
            )
        }
    }
}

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
        modifier = Modifier.fillMaxWidth(),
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

@Composable
private fun AsmaulHusnaDescription(
    description: String,
    language: String,
    colors: ColorScheme,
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
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge.copy(
                textDirection = TextDirection.Content,
            ),
            color = colors.onSurface,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AsmaulHusnaReferenceSection(
    references: List<String>,
    language: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    colors: ColorScheme,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "asmaulHusnaReferencesChevron",
    )

    val description = if (expanded) {
        tr(
            language = language,
            en = "Expanded",
            id = "Terbuka",
            ar = "موسع",
            ms = "Dikembangkan",
            ur = "کھلا ہوا",
            hi = "विस्तारित",
        )
    } else {
        tr(
            language = language,
            en = "Collapsed",
            id = "Tertutup",
            ar = "مطوي",
            ms = "Ditutup",
            ur = "بند",
            hi = "संक्षिप्त",
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onToggle)
                .semantics {
                    stateDescription = description
                }
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )

            Text(
                text = asmaulHusnaReferencesLabel(language),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector = Icons.Default.ExpandMore,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(rotation),
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = 8.dp,
                        bottom = 4.dp,
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                references.forEach { reference ->
                    Text(
                        text = reference,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}
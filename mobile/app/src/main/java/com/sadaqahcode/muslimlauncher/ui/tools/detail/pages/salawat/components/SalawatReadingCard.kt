package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.salawat.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun SalawatReadingCard(
    title: String,
    arabic: String?,
    transliteration: String?,
    meaning: String?,
    context: String?,
    reference: String?,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    var contextExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    val arabicText = arabic
        ?.takeIf { it.isNotBlank() }

    val latin = transliteration
        ?.takeIf { it.isNotBlank() }

    val meaningText = meaning
        ?.takeIf { it.isNotBlank() }

    val contextText = context
        ?.takeIf { it.isNotBlank() }

    val referenceText = reference
        ?.takeIf { it.isNotBlank() }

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
            contentSpacing
        ),
    ) {
        SalawatReadingHeader(
            title = title,
            reference = referenceText,
            colors = colors,
        )

        // Arabic

        if (arabicText != null) {
            Text(
                text = arabicText,
                style = (
                        if (arabicText.length < 80) {
                            ArabicType.headlineMedium
                        } else {
                            ArabicType.headlineSmall
                        }
                        ).copy(
                        textDirection = TextDirection.Rtl,
                    ),
                color = colors.onSurface,
                textAlign = TextAlign.Justify,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Localized transliteration

        if (latin != null) {
            Text(
                text = latin,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDirection = TextDirection.Content,
                ),
                fontStyle = FontStyle.Italic,
                color = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Localized meaning

        if (meaningText != null) {
            Text(
                text = meaningText,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Content,
                ),
                color = colors.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Optional context

        if (contextText != null) {
            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            SalawatContextSection(
                context = contextText,
                reference = referenceText,
                language = language,
                expanded = contextExpanded,
                onToggle = {
                    contextExpanded = !contextExpanded
                },
                colors = colors,
            )
        }
    }
}

@Composable
private fun SalawatReadingHeader(
    title: String,
    reference: String?,
    colors: ColorScheme,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (reference != null) {
            Text(
                text = reference,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
        )
    }
}

@Composable
private fun SalawatContextSection(
    context: String,
    reference: String?,
    language: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    colors: ColorScheme,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "salawatContextChevron",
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

    val label = if (reference != null) {
        tr(
            language = language,
            en = "Context & reference",
            id = "Konteks & referensi",
            ar = "السياق والمصدر",
            ms = "Konteks & rujukan",
            ur = "سیاق و سباق اور حوالہ",
            hi = "प्रसंग और संदर्भ",
        )
    } else {
        tr(
            language = language,
            en = "Context",
            id = "Konteks",
            ar = "السياق",
            ms = "Konteks",
            ur = "سیاق و سباق",
            hi = "प्रसंग",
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
                imageVector =
                    Icons.AutoMirrored.Outlined.MenuBook,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )

            Text(
                text = label,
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
                Text(
                    text = context,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDirection = TextDirection.Content,
                    ),
                    color = colors.onSurfaceVariant,
                )

                if (reference != null) {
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
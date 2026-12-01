package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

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
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.Dua
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.displayTitle
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.hadith
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.text
import com.sadaqahcode.muslimlauncher.domain.model.tools.duas.transliteration
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun DuaReadingCard(
    dua: Dua,
    position: Int,
    total: Int,
    language: String,
    compact: Boolean,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    var hadithExpanded by rememberSaveable(dua.id) {
        mutableStateOf(false)
    }

    val title = dua.displayTitle(language)

    val latin = dua.transliteration(language)
        ?.takeIf { it.isNotBlank() }

    val meaning = dua.text(language)
        ?.takeIf { it.isNotBlank() }

    val hadithText = dua.hadith(language)
        ?.takeIf { it.isNotBlank() }

    val reference = dua.reference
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
        DuaReadingHeader(
            title = title,
            position = position,
            total = total,
            reference = reference,
            colors = colors,
        )

        // Arabic
        if (dua.arabic.isNotBlank()) {
            Text(
                text = dua.arabic,
                style = (
                        if (dua.arabic.length < 80) {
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
        if (meaning != null) {
            Text(
                text = meaning,
                style = MaterialTheme.typography.bodyLarge.copy(
                    textDirection = TextDirection.Content,
                ),
                color = colors.onSurface,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Optional hadith.
        if (hadithText != null) {
            HorizontalDivider(
                color = colors.outlineVariant.copy(
                    alpha = 0.5f,
                ),
            )

            DuaHadithSection(
                hadith = hadithText,
                reference = reference,
                language = language,
                expanded = hadithExpanded,
                onToggle = {
                    hadithExpanded = !hadithExpanded
                },
                colors = colors,
            )
        }
    }
}

@Composable
private fun DuaReadingHeader(
    title: String,
    position: Int,
    total: Int,
    reference: String?,
    colors: ColorScheme,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = buildString {
                append(position.toString().padStart(2, '0'))
                append(" / ")
                append(total.toString().padStart(2, '0'))

                if (reference != null) {
                    append(" · ")
                    append(reference)
                }
            },
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
        )
    }
}

@Composable
private fun DuaHadithSection(
    hadith: String,
    reference: String?,
    language: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    colors: ColorScheme,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "duaHadithChevron",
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
                text = tr(
                    language = language,
                    en = "Hadith & reference",
                    id = "Hadis & referensi",
                    ar = "الحديث والمصدر",
                    ms = "Hadis & rujukan",
                    ur = "حدیث اور حوالہ",
                    hi = "हदीस और संदर्भ",
                ),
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
                    text = hadith,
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
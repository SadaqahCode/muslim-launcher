package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass

@Composable
fun AsmaulHusnaCard(
    item: AsmaulHusna,
    language: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val showTransliteration =
        !isAsmaulHusnaArabicLocale(language)

    val latin = item.transliteration(language)
    val meaning = item.meaning(language)

    val emphasis = if (selected) {
        GlassEmphasis.Selected
    } else {
        GlassEmphasis.Regular
    }

    val arabicStyle = if (
        item.arabic.length > 20
    ) {
        ArabicType.headlineSmall
    } else {
        ArabicType.headlineMedium
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(20.dp),
                emphasis = emphasis,
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Button,
            )
            .heightIn(
                min = if (compact) 120.dp else 160.dp,
            )
            .padding(
                horizontal = if (compact) 14.dp else 12.dp,
                vertical = 14.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Catalogue position.
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = item.position
                    .toString()
                    .padStart(2, '0'),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = if (selected) {
                    colors.primary
                } else {
                    colors.onSurfaceVariant
                },
            )
        }

        // Primary Arabic name.
        Text(
            text = item.arabic,
            style = arabicStyle.copy(
                textDirection = TextDirection.Rtl,
            ),
            color = colors.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        // Transliteration and localized meaning.
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showTransliteration && latin.isNotBlank()) {
                Text(
                    text = latin,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDirection = TextDirection.Content,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )
            }

            if (meaning.isNotBlank()) {
                Text(
                    text = meaning,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDirection = TextDirection.Content,
                    ),
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
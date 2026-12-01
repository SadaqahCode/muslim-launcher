package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.asmaulhusna.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.meaning
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.transliteration
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass

@Composable
fun AsmaulHusnaSidebarRow(
    item: AsmaulHusna,
    language: String,
    selected: Boolean,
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

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(16.dp),
                emphasis = emphasis,
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Button,
            )
            .heightIn(min = 56.dp)
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Catalogue position.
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
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(min = 20.dp),
        )

        // Transliteration and meaning.
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (showTransliteration && latin.isNotBlank()) {
                Text(
                    text = latin,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDirection = TextDirection.Content,
                    ),
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (meaning.isNotBlank()) {
                Text(
                    text = meaning,
                    style = (
                            if (showTransliteration) {
                                MaterialTheme.typography.bodySmall
                            } else {
                                MaterialTheme.typography.bodyMedium
                            }
                            ).copy(
                            textDirection = TextDirection.Content,
                        ),
                    color = if (showTransliteration) {
                        colors.onSurfaceVariant
                    } else {
                        colors.onSurface
                    },
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Arabic name.
        Text(
            text = item.arabic,
            style = ArabicType.headlineSmall.copy(
                textDirection = TextDirection.Rtl,
            ),
            color = colors.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(
                max = 116.dp,
            ),
        )
    }
}
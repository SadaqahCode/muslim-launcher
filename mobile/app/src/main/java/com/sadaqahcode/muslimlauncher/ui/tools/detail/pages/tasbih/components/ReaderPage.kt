package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.Dhikr
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.displayTitle
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.referenceText
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.text
import com.sadaqahcode.muslimlauncher.domain.model.tools.dhikr.transliteration
import com.sadaqahcode.muslimlauncher.ui.theme.ArabicType

@Composable
fun ReaderPage(
    d: Dhikr,
    language: String,
) {
    val colors = MaterialTheme.colorScheme

    val title = d.displayTitle(language)
    val arabic = d.arabic
    val transliteration = d.transliteration(language)
    val meaning = d.text(language)
    val reference = d.referenceText()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Title
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        // Arabic
        if (arabic.isNotBlank()) {
            Text(
                text = arabic,
                style = if (arabic.length < 80) {
                    ArabicType.headlineMedium
                } else {
                    ArabicType.headlineSmall
                },
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Localized transliteration
        if (!transliteration.isNullOrBlank()) {
            Text(
                text = transliteration,
                style = MaterialTheme.typography.bodyMedium,
                fontStyle = FontStyle.Italic,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Localized meaning
        if (!meaning.isNullOrBlank()) {
            Text(
                text = meaning,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Reference
        if (reference.isNotBlank()) {
            Text(
                text = reference,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}
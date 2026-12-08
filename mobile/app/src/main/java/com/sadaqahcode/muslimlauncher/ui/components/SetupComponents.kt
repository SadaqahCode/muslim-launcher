package com.sadaqahcode.muslimlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.ui.theme.glass

@Composable
internal fun SetupPreferenceField(
    icon: ImageVector,
    label: String,
    value: String?,
    supportingText: String?,
    textScale: AppTextSize,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            .glass()
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        leadingContent = {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = colors.onPrimaryContainer,
                )
            }
        },
        overlineContent = value?.let {
            { Text(label, style = textScale.scaled(typography.labelSmall)) }
        },
        headlineContent = {
            Text(value ?: label, style = textScale.scaled(typography.bodyLarge))
        },
        supportingContent = supportingText?.let {
            { Text(it, style = textScale.scaled(typography.bodyMedium)) }
        },
        trailingContent = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            headlineColor = colors.onSurface,
            overlineColor = colors.onSurfaceVariant,
            supportingColor = colors.onSurfaceVariant,
            trailingIconColor = colors.onSurfaceVariant,
        ),
    )
}

@Composable
internal fun SetupFeedbackFooter(
    description: String,
    actionLabel: String,
    textScale: AppTextSize,
    enabled: Boolean,
    onFeedback: () -> Unit,
    descriptionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    actionColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = description,
            modifier = Modifier.widthIn(max = 360.dp),
            style = textScale.scaled(typography.bodySmall),
            color = descriptionColor,
            textAlign = TextAlign.Center,
        )
        BodyLink(
            text = actionLabel,
            onClick = onFeedback,
            enabled = enabled,
            style = textScale.scaled(typography.labelLarge),
            color = actionColor,
        )
    }
}

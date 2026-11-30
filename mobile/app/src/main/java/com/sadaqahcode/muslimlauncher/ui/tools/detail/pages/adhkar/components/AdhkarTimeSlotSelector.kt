package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr

@Composable
fun AdhkarTimeSlotSelector(
    selected: AdhkarTimeSlot,
    morningCount: Int,
    eveningCount: Int,
    language: String,
    onSelect: (AdhkarTimeSlot) -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(shape = RoundedCornerShape(24.dp))
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimeSlotItem(
            label = AdhkarTimeSlot.Morning.label(language),
            count = morningCount,
            icon = Icons.Outlined.LightMode,
            selected = selected == AdhkarTimeSlot.Morning,
            onClick = {
                onSelect(AdhkarTimeSlot.Morning)
            },
            colors = colors,
            modifier = Modifier.weight(1f),
        )

        TimeSlotItem(
            label = AdhkarTimeSlot.Evening.label(language),
            count = eveningCount,
            icon = Icons.Outlined.DarkMode,
            selected = selected == AdhkarTimeSlot.Evening,
            onClick = {
                onSelect(AdhkarTimeSlot.Evening)
            },
            colors = colors,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun TimeSlotItem(
    label: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)

    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            colors.onSurface
        } else {
            colors.onSurfaceVariant
        },
        label = "slotContentColor",
    )

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.glass(
                        shape = shape,
                        emphasis = GlassEmphasis.Selected,
                    )
                } else {
                    Modifier
                }
            )
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.Tab,
            )
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(
            6.dp,
            Alignment.CenterHorizontally,
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) {
                colors.primary
            } else {
                contentColor
            },
            modifier = Modifier.size(18.dp),
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Normal
            },
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = contentColor.copy(alpha = 0.7f),
        )
    }
}

fun AdhkarTimeSlot.label(language: String): String =
    when (this) {
        AdhkarTimeSlot.Morning -> tr(
            language = language,
            en = "Morning",
            id = "Pagi",
            ar = "الصباح",
            ms = "Pagi",
            ur = "صبح",
            hi = "सुबह",
        )

        AdhkarTimeSlot.Evening -> tr(
            language = language,
            en = "Evening",
            id = "Petang",
            ar = "المساء",
            ms = "Petang",
            ur = "شام",
            hi = "शाम",
        )

        AdhkarTimeSlot.Both -> tr(
            language = language,
            en = "Morning & Evening",
            id = "Pagi & Petang",
            ar = "الصباح والمساء",
            ms = "Pagi & Petang",
            ur = "صبح اور شام",
            hi = "सुबह और शाम",
        )
    }
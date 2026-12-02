package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.islamiccalculator.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Balance
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.RiceBowl
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.islamiccalculator.IslamicCalculatorType
import com.sadaqahcode.muslimlauncher.ui.theme.GlassEmphasis
import com.sadaqahcode.muslimlauncher.ui.theme.glass

@Composable
fun IslamicCalculatorCard(
    item: IslamicCalculatorType,
    language: String,
    selected: Boolean,
    horizontal: Boolean,
    onClick: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val emphasis = if (selected) {
        GlassEmphasis.Selected
    } else {
        GlassEmphasis.Regular
    }

    val cardModifier = modifier
        .fillMaxWidth()
        .glass(
            shape = RoundedCornerShape(
                if (horizontal) 16.dp else 20.dp,
            ),
            emphasis = emphasis,
        )
        .selectable(
            selected = selected,
            onClick = onClick,
            role = Role.Button,
        )

    if (horizontal) {

        Row(
            modifier = cardModifier
                .heightIn(min = 76.dp)
                .padding(
                    horizontal = 12.dp,
                    vertical = 12.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            IslamicCalculatorIcon(
                item = item,
                colors = colors,
                modifier = Modifier.size(26.dp),
            )

            IslamicCalculatorCardText(
                item = item,
                language = language,
                colors = colors,
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector =
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }

    } else {

        Column(
            modifier = cardModifier
                .heightIn(min = 144.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.Start,
        ) {

            IslamicCalculatorIcon(
                item = item,
                colors = colors,
                modifier = Modifier.size(28.dp),
            )

            IslamicCalculatorCardText(
                item = item,
                language = language,
                colors = colors,
            )
        }
    }
}

@Composable
private fun IslamicCalculatorIcon(
    item: IslamicCalculatorType,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Icon(
        imageVector = item.calculatorIcon(),
        contentDescription = null,
        tint = colors.onSurface,
        modifier = modifier,
    )
}

@Composable
private fun IslamicCalculatorCardText(
    item: IslamicCalculatorType,
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = item.calculatorTitle(language),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface,
        )

        Text(
            text = item.calculatorDescription(language),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}

internal fun IslamicCalculatorType.calculatorIcon(): ImageVector =
    when (this) {

        IslamicCalculatorType.INCOME_ZAKAT ->
            Icons.Outlined.Payments

        IslamicCalculatorType.WEALTH_ZAKAT ->
            Icons.Outlined.AccountBalanceWallet

        IslamicCalculatorType.FITR_ZAKAT ->
            Icons.Outlined.RiceBowl

        IslamicCalculatorType.FIDYA ->
            Icons.Outlined.Restaurant

        IslamicCalculatorType.KAFFARAH ->
            Icons.Outlined.Balance
    }
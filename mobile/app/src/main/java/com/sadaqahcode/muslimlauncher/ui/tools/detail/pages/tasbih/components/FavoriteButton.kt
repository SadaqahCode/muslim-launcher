package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sadaqahcode.muslimlauncher.R


@Composable
fun FavoriteButton(
    favorite: Boolean,
    language: String,
    scheme: ColorScheme,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick) {
        Icon(
            imageVector = if (favorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = if (favorite) {
                stringResource(R.string.tasbih_remove_from_favorites)
            } else {
                stringResource(R.string.tasbih_pin_to_favorites)
            },
            tint = if (favorite) scheme.onSurface else scheme.onSurfaceVariant,
        )
    }
}
package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.AdhkarTimeSlot
import com.sadaqahcode.muslimlauncher.domain.model.tools.adhkar.displayTitle
import com.sadaqahcode.muslimlauncher.ui.common.layout.rememberSoftScrollbarSettings
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.adhkar.AdhkarUiState
import com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.tasbih.components.LibraryRow
import com.sadaqahcode.muslimlauncher.util.tr
import my.nanihadesuka.compose.LazyColumnScrollbar

@Composable
fun AdhkarListContent(
    toolTitle: String,
    state: AdhkarUiState,
    language: String,
    onPick: (Int) -> Unit,
    onSelectTimeSlot: (AdhkarTimeSlot) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: ColorScheme,
) {
    val scrollbar = rememberSoftScrollbarSettings()
    val listState = rememberLazyListState()

    val display = state.displayList
    val selectedId = state.selected?.id

    Surface(
        modifier = modifier,
        color = colors.background,
        contentColor = colors.onBackground,
    ) {
        Column(Modifier.fillMaxSize()) {

            // Compact sidebar header.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = toolTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                // Explicit close button for modal drawer.
                if (onClose != null) {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = tr(
                                language = language,
                                en = "Close list",
                                id = "Tutup daftar",
                                ar = "إغلاق القائمة",
                                ms = "Tutup senarai",
                                ur = "فہرست بند کریں",
                                hi = "सूची बंद करें",
                            ),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
            }

            LazyColumnScrollbar(
                state = listState,
                settings = scrollbar,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 8.dp,
                        bottom = 20.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "library-slot-selector") {
                        AdhkarTimeSlotSelector(
                            selected = state.timeSlot,
                            morningCount = state.morningCount,
                            eveningCount = state.eveningCount,
                            language = language,
                            onSelect = onSelectTimeSlot,
                            colors = colors,
                        )
                    }

                    item(key = "library-filter") {
                        LibraryFilterRow(
                            count = display.size,
                            favoritesOnly = state.showingFavoritesOnly,
                            language = language,
                            onToggleFavoritesOnly =
                                onToggleFavoritesOnly,
                            colors = colors,
                        )
                    }

                    if (display.isEmpty()) {
                        item(key = "library-empty") {
                            Text(
                                text = if (
                                    state.showingFavoritesOnly
                                ) {
                                    tr(
                                        language = language,
                                        en = "No favorites yet",
                                        id = "Belum ada favorit",
                                        ar = "لا توجد مفضلات بعد",
                                        ms = "Belum ada kegemaran",
                                        ur = "ابھی کوئی پسندیدہ نہیں",
                                        hi = "अभी कोई पसंदीदा नहीं है",
                                    )
                                } else {
                                    tr(
                                        language = language,
                                        en = "No remembrance available",
                                        id = "Tidak ada bacaan zikir",
                                        ar = "لا توجد أذكار متاحة",
                                        ms = "Tiada bacaan zikir",
                                        ur = "کوئی ذکر دستیاب نہیں",
                                        hi = "कोई ज़िक्र उपलब्ध नहीं है",
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                            )
                        }
                    }

                    items(
                        items = display,
                        key = { it.id },
                        contentType = { "adhkar-library-row" },
                    ) { item ->
                        val favorite = item.id in state.favorites

                        LibraryRow(
                            title = item.displayTitle(language),
                            subtitle = item.reference.orEmpty(),
                            badge = null,
                            selected = item.id == selectedId,
                            favorite = favorite,
                            favLabel = if (favorite) {
                                tr(
                                    language = language,
                                    en = "Remove from favorites",
                                    id = "Hapus dari favorit",
                                    ar = "إزالة من المفضلة",
                                    ms = "Alih keluar daripada kegemaran",
                                    ur = "پسندیدہ سے ہٹائیں",
                                    hi = "पसंदीदा से हटाएँ",
                                )
                            } else {
                                tr(
                                    language = language,
                                    en = "Add to favorites",
                                    id = "Tambah ke favorit",
                                    ar = "إضافة إلى المفضلة",
                                    ms = "Tambah ke kegemaran",
                                    ur = "پسندیدہ میں شامل کریں",
                                    hi = "पसंदीदा में जोड़ें",
                                )
                            },
                            onClick = {
                                onPick(item.id)
                            },
                            onToggleFavorite = {
                                onToggleFavorite(item.id)
                            },
                            scheme = colors,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryFilterRow(
    count: Int,
    favoritesOnly: Boolean,
    language: String,
    onToggleFavoritesOnly: () -> Unit,
    colors: ColorScheme,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = tr(
                language = language,
                en = "$count items",
                id = "$count bacaan",
                ar = "$count أذكار",
                ms = "$count bacaan",
                ur = "$count اذکار",
                hi = "$count पाठ",
            ),
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        TextButton(onClick = onToggleFavoritesOnly) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = if (favoritesOnly) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = null,
                    tint = if (favoritesOnly) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                )

                Text(
                    text = if (favoritesOnly) {
                        tr(
                            language = language,
                            en = "All",
                            id = "Semua",
                            ar = "الكل",
                            ms = "Semua",
                            ur = "تمام",
                            hi = "सभी",
                        )
                    } else {
                        tr(
                            language = language,
                            en = "Favorites",
                            id = "Favorit",
                            ar = "المفضلة",
                            ms = "Kegemaran",
                            ur = "پسندیدہ",
                            hi = "पसंदीदा",
                        )
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (favoritesOnly) {
                        colors.primary
                    } else {
                        colors.onSurfaceVariant
                    },
                )
            }
        }
    }
}
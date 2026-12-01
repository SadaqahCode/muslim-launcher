package com.sadaqahcode.muslimlauncher.ui.tools.detail.pages.duas.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sadaqahcode.muslimlauncher.ui.theme.glass
import com.sadaqahcode.muslimlauncher.util.tr

// ──────────────────────────────────────────────
// Loading
// ──────────────────────────────────────────────

@Composable
fun DuaLoading(
    language: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(
                color = colors.primary,
            )

            Text(
                text = tr(
                    language = language,
                    en = "Loading...",
                    id = "Memuat...",
                    ar = "جارٍ التحميل...",
                    ms = "Memuatkan...",
                    ur = "لوڈ ہو رہا ہے...",
                    hi = "लोड हो रहा है...",
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ──────────────────────────────────────────────
// Empty
// ──────────────────────────────────────────────

@Composable
fun DuaEmpty(
    message: String,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

// ──────────────────────────────────────────────
// Error
// ──────────────────────────────────────────────

@Composable
fun DuaError(
    message: String?,
    language: String,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = tr(
                    language = language,
                    en = "Unable to load supplications",
                    id = "Gagal memuat doa",
                    ar = "تعذر تحميل الأدعية",
                    ms = "Gagal memuatkan doa",
                    ur = "دعائیں لوڈ نہیں ہو سکیں",
                    hi = "दुआ लोड नहीं हो सकी",
                ),
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )

            if (!message.isNullOrBlank()) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            TextButton(
                onClick = onRetry,
                enabled = !refreshing,
            ) {
                Text(
                    text = duaRetryLabel(language),
                    color = if (refreshing) {
                        colors.onSurfaceVariant
                    } else {
                        colors.primary
                    },
                )
            }
        }
    }
}

// ──────────────────────────────────────────────
// Non-blocking content notice
// ──────────────────────────────────────────────

@Composable
fun DuaContentNotice(
    language: String,
    fallback: Boolean,
    refreshing: Boolean,
    onRetry: () -> Unit,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val glassColors = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(
                shape = RoundedCornerShape(16.dp),
            )
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = if (fallback) {
                tr(
                    language = language,
                    en = "Showing built-in content",
                    id = "Menampilkan doa bawaan",
                    ar = "عرض الأدعية المدمجة",
                    ms = "Memaparkan doa terbina dalam",
                    ur = "بلٹ اِن دعائیں دکھائی جا رہی ہیں",
                    hi = "अंतर्निहित दुआ दिखाई जा रही है",
                )
            } else {
                tr(
                    language = language,
                    en = "Unable to update content",
                    id = "Konten belum dapat diperbarui",
                    ar = "تعذر تحديث المحتوى",
                    ms = "Kandungan tidak dapat dikemas kini",
                    ur = "مواد اپ ڈیٹ نہیں ہو سکا",
                    hi = "सामग्री अपडेट नहीं हो सकी",
                )
            },
            style = MaterialTheme.typography.labelMedium,
            color = glassColors.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 8.dp),
        )

        TextButton(
            onClick = onRetry,
            enabled = !refreshing,
        ) {
            Text(
                text = duaRetryLabel(language),
                color = if (refreshing) {
                    glassColors.onSurfaceVariant
                } else {
                    glassColors.primary
                },
            )
        }
    }
}

// ──────────────────────────────────────────────
// Localized labels
// ──────────────────────────────────────────────

internal fun duaReadingCountLabel(
    count: Int,
    language: String,
): String =
    tr(
        language = language,
        en = if (count == 1) {
            "1 supplication"
        } else {
            "$count supplications"
        },
        id = "$count bacaan",
        ar = "$count أدعية",
        ms = "$count bacaan",
        ur = "$count دعائیں",
        hi = "$count दुआएँ",
    )

internal fun duaGroupCountLabel(
    count: Int,
    language: String,
): String =
    tr(
        language = language,
        en = if (count == 1) {
            "1 group"
        } else {
            "$count groups"
        },
        id = "$count kelompok",
        ar = "$count مجموعات",
        ms = "$count kumpulan",
        ur = "$count گروپ",
        hi = "$count समूह",
    )

internal fun duaRefreshLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Refresh",
        id = "Muat ulang",
        ar = "تحديث",
        ms = "Muat semula",
        ur = "تازہ کریں",
        hi = "रीफ़्रेश करें",
    )

internal fun duaRetryLabel(
    language: String,
): String =
    tr(
        language = language,
        en = "Retry",
        id = "Coba lagi",
        ar = "إعادة المحاولة",
        ms = "Cuba lagi",
        ur = "دوبارہ کوشش کریں",
        hi = "फिर कोशिश करें",
    )

internal fun duaFavoriteLabel(
    favorite: Boolean,
    language: String,
): String =
    if (favorite) {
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
    }
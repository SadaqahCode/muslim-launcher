package com.sadaqahcode.muslimlauncher.ui.ibadah

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sadaqahcode.muslimlauncher.R
import com.sadaqahcode.muslimlauncher.domain.model.AppTextSize
import com.sadaqahcode.muslimlauncher.domain.model.LauncherApp
import com.sadaqahcode.muslimlauncher.ui.ibadah.components.IbadahHomeGrid
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IbadahHomeGridTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun phoneShowsEightAppsInTwoRowsAndIndependentActions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val icon = ImageBitmap(32, 32)
        val apps = (1..9).map { number -> LauncherApp("app.$number", "App $number", icon) }

        compose.setContent {
            MaterialTheme {
                Box(Modifier.width(320.dp)) {
                    IbadahHomeGrid(
                        apps = apps,
                        textScale = AppTextSize.Medium,
                        onOpenTools = {},
                        onLaunchApp = {},
                        onEditApps = {},
                    )
                }
            }
        }

        val rows = (1..8).map { number ->
            val app = compose.onNodeWithText("App $number").assertIsDisplayed()
            app.fetchSemanticsNode().boundsInRoot.top
        }
        assertEquals(listOf(4, 4), rows.groupingBy { it }.eachCount().values.toList())
        compose.onNodeWithText("App 9").assertDoesNotExist()
        compose.onNodeWithText(context.getString(R.string.ibadah_mode_tools)).assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.ibadah_mode_edit_apps)).assertIsDisplayed()
    }
}

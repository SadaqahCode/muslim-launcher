package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningDayPart
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningMessageStyle
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import com.sadaqahcode.muslimlauncher.domain.model.HeroPrayer
import com.sadaqahcode.muslimlauncher.domain.model.PrayerHighlightDuration
import com.sadaqahcode.muslimlauncher.domain.model.ScreenLockMethod
import java.io.File
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsDataStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun ibadahOnboardingStaysCompletedAcrossModeSessions() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        store.setIbadahModeActive(true)
        assertFalse(store.ibadahModeSettings.first().onboardingDone)

        store.completeIbadahModeOnboarding()
        store.setIbadahModeActive(false)
        store.setIbadahModeActive(true)

        assertTrue(store.ibadahModeSettings.first().onboardingDone)
    }

    @Test
    fun doubleTapLockKeepsItsSelectedMethodWhenToggledOffAndOn() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        assertTrue(store.settings.first().doubleTapLockEnabled)
        assertNull(store.settings.first().screenLockMethod)

        store.setScreenLockMethod(ScreenLockMethod.DeviceAdmin)
        store.setDoubleTapLockEnabled(false)
        assertFalse(store.settings.first().doubleTapLockEnabled)
        assertEquals(ScreenLockMethod.DeviceAdmin, store.settings.first().screenLockMethod)

        store.setDoubleTapLockEnabled(true)
        assertTrue(store.settings.first().doubleTapLockEnabled)
        assertEquals(ScreenLockMethod.DeviceAdmin, store.settings.first().screenLockMethod)
    }

    @Test
    fun deviceLanguageInitializesPreferenceAndPreservesUserSelection() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        assertEquals(AppLanguage.Indonesian, store.initializeLanguage(AppLanguage.Indonesian))
        assertEquals(AppLanguage.Indonesian, store.settings.first().language)

        store.setLanguage(AppLanguage.English)
        assertEquals(AppLanguage.English, store.initializeLanguage(AppLanguage.Arabic))
        assertEquals(AppLanguage.English, store.settings.first().language)
    }

    @Test
    fun wallpaperDarkeningRetainsIntensityWhenDisabled() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        val defaults = store.settings.first()
        assertFalse(defaults.wallpaperDarkenEnabled)
        assertEquals(35, defaults.wallpaperDarkenPercent)
        assertEquals(0f, defaults.wallpaperDarkenAlpha, 0f)

        store.setWallpaperDarkenEnabled(true)
        store.setWallpaperDarkenPercent(65)
        assertEquals(0.65f, store.settings.first().wallpaperDarkenAlpha, 0f)

        store.setWallpaperDarkenEnabled(false)
        val disabled = store.settings.first()
        assertEquals(65, disabled.wallpaperDarkenPercent)
        assertEquals(0f, disabled.wallpaperDarkenAlpha, 0f)
    }

    @Test
    fun openingMessageStyleDefaultsToIslamicAndSavesTheSelectedStyle() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        assertEquals(AppOpeningMessageStyle.Islamic, store.settings.first().appOpeningMessageStyle)
        store.setAppOpeningMessageStyle(AppOpeningMessageStyle.Brief)
        assertEquals(AppOpeningMessageStyle.Brief, store.settings.first().appOpeningMessageStyle)
    }

    @Test
    fun defaultAppsAreSeededDuringActiveModeAndDoNotReturnAfterRemoval() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )
        val phone = "phone|0|phone.Activity"

        store.seedIbadahModeApps(setOf(phone))
        assertFalse(store.ibadahModeSettings.first().appSelectionInitialized)

        store.setIbadahModeActive(true)
        store.seedIbadahModeApps(setOf(phone))
        assertEquals(setOf(phone), store.ibadahModeSettings.first().appKeys)

        store.toggleIbadahModeApp(phone, availableKeys = setOf(phone), limit = 3)
        store.seedIbadahModeApps(setOf(phone))
        val cleared = store.ibadahModeSettings.first()
        assertTrue(cleared.appSelectionInitialized)
        assertTrue(cleared.appKeys.isEmpty())
    }

    @Test
    fun prayerHighlightDurationsHaveSeparateDefaultsAndPreferences() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        val defaults = store.settings.first().prayerHighlightDurations
        assertEquals(listOf(60, 60, 60, 30, 120), HeroPrayer.entries.map { defaults.getValue(it).minutes })

        store.setPrayerHighlightDuration(HeroPrayer.Fajr, PrayerHighlightDuration.NinetyMinutes)
        store.setPrayerHighlightDuration(HeroPrayer.Isha, PrayerHighlightDuration.FifteenMinutes)

        val saved = store.settings.first().prayerHighlightDurations
        assertEquals(listOf(90, 60, 60, 30, 15), HeroPrayer.entries.map { saved.getValue(it).minutes })
    }

    @Test
    fun openingDayScheduleSavesValidEditsAndResetsToLanguageDefaults() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        assertNull(store.settings.first().appOpeningDaySchedule)
        store.setAppOpeningDayPartStart(AppOpeningDayPart.Midday, LocalTime.of(11, 45))
        store.setAppOpeningDayPartStart(AppOpeningDayPart.Midday, LocalTime.of(18, 0))
        val custom = requireNotNull(store.settings.first().appOpeningDaySchedule)
        assertEquals(LocalTime.of(11, 45), custom.start(AppOpeningDayPart.Midday))
        assertEquals(LocalTime.of(11, 45), custom.end(AppOpeningDayPart.Morning))

        store.resetAppOpeningDaySchedule()
        assertNull(store.settings.first().appOpeningDaySchedule)
    }

    @Test
    fun openingPoliciesCanBeChangedIndependentlyAndReset() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )

        val defaults = store.appOpeningPolicies.first()
        assertEquals(AppOpeningPolicy.Direct, defaults.resolve(AppCategory.DEEN))
        assertEquals(AppOpeningPolicy.Confirm, defaults.resolve(AppCategory.DUNYA_NECESSARY))
        assertEquals(AppOpeningPolicy.Confirm, defaults.resolve(AppCategory.DUNYA_OPTIONAL))
        assertEquals(AppOpeningPolicy.Confirm, defaults.resolve(AppCategory.FITNAH_RISK))

        store.setAppOpeningPolicy(AppCategory.DEEN, AppOpeningPolicy.Confirm)
        store.setAppOpeningPolicy(AppCategory.DUNYA_OPTIONAL, AppOpeningPolicy.Direct)
        store.setAppOpeningPolicy(AppCategory.FITNAH_RISK, AppOpeningPolicy.Direct)
        val changed = store.appOpeningPolicies.first()
        assertEquals(AppOpeningPolicy.Confirm, changed.resolve(AppCategory.DEEN))
        assertEquals(AppOpeningPolicy.Confirm, changed.resolve(AppCategory.DUNYA_NECESSARY))
        assertEquals(AppOpeningPolicy.Confirm, changed.resolve(AppCategory.DUNYA_OPTIONAL))
        assertEquals(AppOpeningPolicy.Confirm, changed.resolve(AppCategory.FITNAH_RISK))

        store.setAppOpeningPolicy(AppCategory.DUNYA_NECESSARY, AppOpeningPolicy.Direct)
        val necessaryChanged = store.appOpeningPolicies.first()
        assertEquals(AppOpeningPolicy.Direct, necessaryChanged.resolve(AppCategory.DUNYA_NECESSARY))
        assertEquals(AppOpeningPolicy.Confirm, necessaryChanged.resolve(AppCategory.DEEN))

        store.resetAppOpeningPolicies()
        assertEquals(defaults, store.appOpeningPolicies.first())
    }

    @Test
    fun openingPoliciesIgnoreUnknownValuesAndLockedCategoryOverrides() = runTest {
        val preferences = PreferenceDataStoreFactory.create(scope = backgroundScope) {
            File(temporaryFolder.root, "settings.preferences_pb")
        }
        preferences.edit {
            it[stringPreferencesKey("deen_opening_policy")] = "Unsupported"
            it[stringPreferencesKey("necessary_opening_policy")] = "Confirm"
            it[stringPreferencesKey("optional_opening_policy")] = "Direct"
            it[stringPreferencesKey("fitnah_risk_opening_policy")] = "Direct"
        }

        val policies = SettingsDataStore(preferences).appOpeningPolicies.first()
        assertEquals(AppOpeningPolicy.Direct, policies.resolve(AppCategory.DEEN))
        assertEquals(AppOpeningPolicy.Confirm, policies.resolve(AppCategory.DUNYA_NECESSARY))
        assertEquals(AppOpeningPolicy.Confirm, policies.resolve(AppCategory.DUNYA_OPTIONAL))
        assertEquals(AppOpeningPolicy.Confirm, policies.resolve(AppCategory.FITNAH_RISK))
    }

    @Test
    fun defaultPhoneOrSmsBypassesConfirmationInEveryCategory() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )
        store.setAppOpeningPolicy(AppCategory.DEEN, AppOpeningPolicy.Confirm)
        store.setAppOpeningPolicy(AppCategory.DUNYA_NECESSARY, AppOpeningPolicy.Confirm)

        val policies = store.appOpeningPolicies.first()
        AppCategory.entries.forEach { category ->
            assertEquals(AppOpeningPolicy.Confirm, policies.resolve(category))
            assertEquals(AppOpeningPolicy.Direct, policies.resolve(category, isDefaultPhoneOrSms = true))
        }
    }

    @Test
    fun defaultAppsDoNotReplaceAnExistingSelection() = runTest {
        val store = SettingsDataStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(temporaryFolder.root, "settings.preferences_pb")
            },
        )
        val chosenApp = "notes|0|notes.Activity"
        store.setIbadahModeActive(true)
        store.toggleIbadahModeApp(chosenApp, availableKeys = setOf(chosenApp), limit = 3)

        store.seedIbadahModeApps(setOf("phone|0|phone.Activity"))

        assertEquals(setOf(chosenApp), store.ibadahModeSettings.first().appKeys)
    }
}

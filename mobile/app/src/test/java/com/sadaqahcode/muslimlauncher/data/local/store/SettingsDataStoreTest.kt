package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.sadaqahcode.muslimlauncher.domain.model.AppCategory
import com.sadaqahcode.muslimlauncher.domain.model.AppOpeningPolicy
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SettingsDataStoreTest {
    @get:Rule
    val temporaryFolder = TemporaryFolder()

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

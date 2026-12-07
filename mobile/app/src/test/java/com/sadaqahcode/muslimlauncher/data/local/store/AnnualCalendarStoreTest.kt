package com.sadaqahcode.muslimlauncher.data.local.store

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriCalendarDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchDto
import com.sadaqahcode.muslimlauncher.data.remote.dto.HijriPatchSetDto
import com.sadaqahcode.muslimlauncher.domain.model.calendar.CalendarChoice
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class AnnualCalendarStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun retainsOnlyTwoYearsAndKeepsTheSelectedProvider() = runTest {
        val store = AnnualCalendarStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(folder.root, "annual_calendar.preferences_pb")
            },
            Json,
        )
        val choice = CalendarChoice("ID", "muhammadiyah", "Muhammadiyah", JsonObject(emptyMap()))
        for (year in 2025..2027) {
            val payload = HijriCalendarDto(
                schemaVersion = 1,
                provider = choice.provider,
                year = year,
                calendarMethod = "khgt_default",
                referenceKey = "muhammadiyah",
                dataEncoding = "hijri_month_boundaries",
                coverageStart = "$year-01-01",
                coverageEnd = "$year-12-31",
                complete = true,
                dayCount = 365,
                data = emptyList(),
                checksum = "checksum",
                revision = 1,
            )
            store.saveHijri(year, CachedCalendar("request-$year", payload), choice.takeIf { year == 2025 })
        }

        val snapshot = store.snapshots.first()
        assertEquals(setOf(2026, 2027), snapshot.hijri.keys)
        assertEquals(choice, snapshot.hijriChoice)
    }

    @Test
    fun emptyPatchResponseDoesNotRemoveConfirmedPatch() = runTest {
        val store = AnnualCalendarStore(
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(folder.root, "patches.preferences_pb")
            },
            Json,
        )
        val patch = HijriPatchDto("calendar", "eid-al-fitr", 1447, 10, "2026-03-20", "confirmed")
        val response = HijriPatchSetDto("ID", "muhammadiyah", "khgt_default", 2026, listOf(patch), "first")
        store.savePatch(response, "first-check")
        store.savePatch(response.copy(patches = emptyList(), checksum = "empty"), "second-check")

        val snapshot = store.snapshots.first()
        assertEquals(response, snapshot.patches[2026])
        assertEquals("second-check", snapshot.patchChecks[2026])
    }
}

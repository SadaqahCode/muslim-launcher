package com.sadaqahcode.muslimlauncher.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppPreferenceDaoTest {
    @Test
    fun bulkCategoryChangePreservesPinDockAndTheOtherProfile() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = database.appPreferenceDao()
            val personal = AppPreferenceEntity("example.shared", userId = 0, isPinned = true, isDocked = true)
            val work = AppPreferenceEntity("example.shared", userId = 10)
            dao.upsert(personal)
            dao.upsert(work)

            val newApp = AppPreferenceEntity("example.new", userId = 10, category = "DEEN")
            dao.setCategories(listOf(personal.copy(category = "DEEN", isPinned = false, isDocked = false), newApp))

            assertEquals(personal.copy(category = "DEEN"), dao.get(personal.packageName, personal.userId))
            assertEquals(work, dao.get(work.packageName, work.userId))
            assertEquals(newApp, dao.get(newApp.packageName, newApp.userId))
        } finally {
            database.close()
        }
    }
}

package com.sadaqahcode.muslimlauncher.data.local.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sadaqahcode.muslimlauncher.domain.model.AppLanguage
import com.sadaqahcode.muslimlauncher.domain.model.update.AppUpdate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.appUpdateDataStore by preferencesDataStore("app_update")

internal data class AppUpdateCacheSnapshot(
    val entry: CachedAppUpdateDecision,
    val notes: CachedAppUpdateNotes?,
) {
    val update: AppUpdate get() = AppUpdate(entry.decision, notes?.whatsNew.orEmpty())
}

@Singleton
internal class AppUpdateCacheStore(
    private val store: DataStore<Preferences>,
    private val json: Json,
) {
    @Inject constructor(
        @ApplicationContext context: Context,
        json: Json,
    ) : this(context.appUpdateDataStore, json)

    suspend fun read(language: AppLanguage): AppUpdateCacheSnapshot? {
        val preferences = store.data.first()
        val entry = decode<CachedAppUpdateDecision>(preferences[DECISION_KEY]) ?: return null
        val notes = decode<CachedAppUpdateNotes>(preferences[notesKey(language)])?.takeIf {
            it.language == language.code && it.release == entry.decision.release
        }
        return AppUpdateCacheSnapshot(entry, notes)
    }

    suspend fun save(entry: CachedAppUpdateDecision, language: AppLanguage, whatsNew: List<String>) {
        val notes = CachedAppUpdateNotes(entry.decision.release, language.code, whatsNew)
        val encodedEntry = json.encodeToString(entry)
        val encodedNotes = json.encodeToString(notes)
        store.edit { preferences ->
            preferences[DECISION_KEY] = encodedEntry
            preferences[notesKey(language)] = encodedNotes
        }
    }

    private inline fun <reified T> decode(raw: String?): T? = try {
        raw?.let { json.decodeFromString<T>(it) }
    } catch (_: SerializationException) {
        null
    }

    private fun notesKey(language: AppLanguage) = stringPreferencesKey("notes_${language.code}")

    private companion object {
        val DECISION_KEY = stringPreferencesKey("decision")
    }
}

package com.sadaqahcode.muslimlauncher.data.local.source

import android.content.Context
import android.util.AtomicFile
import com.sadaqahcode.muslimlauncher.data.remote.dto.LocationDirectoryDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileNotFoundException
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
internal data class CachedLocationDirectory(
    val directory: LocationDirectoryDto,
    val fetchedAtMillis: Long,
)

@Singleton
class LocationDirectoryLocalDataSource @Inject constructor(
    @ApplicationContext context: Context,
    private val json: Json,
) {

    // Keep each country in its own file so refreshing a large directory rewrites only that country.
    private val directory = File(context.noBackupFilesDir, "location_directory_v1")

    internal fun read(countryCode: String): CachedLocationDirectory? {
        val content = try {
            cacheFile(countryCode).readFully()
        } catch (_: FileNotFoundException) {
            return null
        }

        return json.decodeFromString(content.decodeToString())
    }

    internal fun save(countryCode: String, entry: CachedLocationDirectory) {
        val content = json.encodeToString(entry).encodeToByteArray()
        val file = cacheFile(countryCode)
        val stream = file.startWrite()
        try {
            stream.write(content)
            file.finishWrite(stream)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
    }

    private fun cacheFile(countryCode: String): AtomicFile =
        AtomicFile(File(directory, "$countryCode.json"))
}

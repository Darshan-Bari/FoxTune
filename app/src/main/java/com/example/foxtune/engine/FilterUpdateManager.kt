package com.example.foxtune.engine

import android.content.Context
import com.example.foxtune.data.AppPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class FilterUpdateManager(
    private val context: Context,
    private val preferences: AppPreferences,
) {
    sealed class UpdateResult {
        data object Success : UpdateResult()
        data class Failure(val message: String) : UpdateResult()
    }

    suspend fun updateFilters(): UpdateResult =
        withContext(Dispatchers.IO) {
            val filtersDir = File(context.filesDir, FILTERS_DIR).apply { mkdirs() }
            var downloaded = 0
            for ((name, url) in FILTER_SOURCES) {
                try {
                    val body = download(url) ?: continue
                    File(filtersDir, name).writeText(body)
                    downloaded++
                } catch (_: Exception) {
                    // Keep bundled / previously downloaded lists on partial failure.
                }
            }
            if (downloaded > 0) {
                preferences.lastFilterUpdateMillis = System.currentTimeMillis()
                UpdateResult.Success
            } else {
                UpdateResult.Failure("Could not download filter lists. Using bundled rules.")
            }
        }

    private fun download(urlString: String): String? {
        val connection = URL(urlString).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = 30_000
        connection.requestMethod = "GET"
        return try {
            if (connection.responseCode in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val FILTERS_DIR = "filters"

        private val FILTER_SOURCES =
            mapOf(
                "easylist.txt" to "https://easylist.to/easylist/easylist.txt",
                "easyprivacy.txt" to "https://easylist.to/easylist/easyprivacy.txt",
                "ublock-filters.txt" to
                    "https://raw.githubusercontent.com/uBlockOrigin/uAssets/master/filters/filters.txt",
            )
    }
}

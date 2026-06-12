package com.example.foxtune.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.ui.graphics.vector.ImageVector

data class MusicService(
    val id: String,
    val name: String,
    val url: String,
    val icon: ImageVector,
    /** Override the browser User-Agent for this service. null = use default mobile Chrome UA. */
    val userAgent: String? = null,
    val accentColor: Long? = null,
) {
    companion object {
        // Firefox Android UA — Spotify serves its full mobile web player to Firefox
        // (Chrome mobile gets the "Download the app" page instead)
        private const val SPOTIFY_UA_FIREFOX =
            "Mozilla/5.0 (Android 14; Mobile; rv:124.0) Gecko/124.0 Firefox/124.0"

        private const val SPOTIFY_UA_CHROME =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) " +
                "AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/124.0.0.0 Mobile Safari/537.36"

        val defaults = listOf(
            MusicService(
                id          = "youtube_music",
                name        = "YouTube Music",
                url         = "https://music.youtube.com/",
                icon        = Icons.Default.MusicNote,
                accentColor = 0xFFFF0000,
            ),
            MusicService(
                id          = "youtube",
                name        = "YouTube",
                url         = "https://www.youtube.com/",
                icon        = Icons.Default.PlayCircle,
                accentColor = 0xFFFF0000,
            ),
            MusicService(
                id          = "spotify",
                name        = "Spotify",
                url         = "https://open.spotify.com/",
                icon        = Icons.Default.LibraryMusic,
                // Firefox UA gives proper mobile web player; Chrome UA redirects to app download
                userAgent   = SPOTIFY_UA_CHROME,
                accentColor = 0xFF1DB954,
            ),
        )

        fun findById(id: String): MusicService? = defaults.find { it.id == id }
    }
}

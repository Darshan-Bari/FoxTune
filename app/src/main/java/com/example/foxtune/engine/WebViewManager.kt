package com.example.foxtune.engine

import android.content.Context
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import com.example.foxtune.model.MusicService

class WebViewManager(private val adBlocker: AdBlocker) {

    private val webViews = HashMap<String, WebView>()

    fun getOrCreate(service: MusicService, context: Context): WebView =
        webViews.getOrPut(service.id) { buildWebView(context, service) }

    fun clearAll() {
        webViews.values.forEach { it.destroy() }
        webViews.clear()
    }

    private fun buildWebView(context: Context, service: MusicService): WebView =
        WebView(context.applicationContext).apply {

            // Hardware acceleration is critical for smooth video (YouTube, Spotify)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)

            settings.apply {
                javaScriptEnabled               = true
                domStorageEnabled               = true
                // Don't block media autoplay — needed for Spotify controls + YouTube
                mediaPlaybackRequiresUserGesture = false
                // Wide viewport so desktop-designed pages don't overflow
                useWideViewPort                 = true
                loadWithOverviewMode            = true
                // Allow pinch-to-zoom (helpful for YouTube theatre mode)
                setSupportZoom(true)
                builtInZoomControls             = true
                displayZoomControls             = false   // hide ugly +/- buttons
                // Allow mixed content (some Spotify/JioSaavn resources are HTTP)
                mixedContentMode                = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                // Cache media for smoother playback
                cacheMode                       = WebSettings.LOAD_DEFAULT
                // Needed for some features in modern web apps
                allowContentAccess              = true

                userAgentString = service.userAgent ?: MOBILE_CHROME_UA
            }

            // Accept cookies for login persistence
            val wv = this
            CookieManager.getInstance().apply {
                setAcceptCookie(true)
                setAcceptThirdPartyCookies(wv, true)
            }

            // Load the service home page
            loadUrl(service.url)
        }

    companion object {
        // Modern Chrome Android UA — works for YouTube, YouTube Music
        private const val MOBILE_CHROME_UA =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) " +
            "AppleWebKit/537.36 (KHTML, like Gecko) " +
            "Chrome/124.0.0.0 Mobile Safari/537.36"
    }
}

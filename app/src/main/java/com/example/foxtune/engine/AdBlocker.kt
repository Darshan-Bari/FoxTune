package com.example.foxtune.engine

import android.content.Context
import android.net.Uri
import android.webkit.WebResourceResponse
import com.example.foxtune.data.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicLong

/**
 * Blocks ads at the network level via WebViewClient.shouldInterceptRequest().
 * Tracks a live count of blocked requests (like uBlock Origin's counter).
 */
class AdBlocker(context: Context, private val prefs: AppPreferences) {

    private val blockedDomains = HashSet<String>(4096)

    // Thread-safe session counter (shouldInterceptRequest runs on a background thread)
    private val sessionCount = AtomicLong(0L)
    private val pendingSave  = AtomicLong(0L)

    private val _sessionAdsBlocked = MutableStateFlow(0L)
    /** How many ads were blocked since the app was opened. Use in Compose with collectAsState(). */
    val sessionAdsBlocked: StateFlow<Long> = _sessionAdsBlocked.asStateFlow()

    /** Total ads blocked ever (across all sessions), loaded from disk. */
    val totalAdsBlocked: Long get() = prefs.totalAdsBlocked + sessionCount.get()

    init {
        // Load bundled domain list from assets
        try {
            context.assets.open("adblock_hosts.txt").bufferedReader().useLines { lines ->
                lines.forEach { line ->
                    val t = line.trim().lowercase()
                    if (t.isNotEmpty() && !t.startsWith("#")) blockedDomains.add(t)
                }
            }
        } catch (_: Exception) { /* fall through to hardcoded list */ }
        blockedDomains.addAll(ALWAYS_BLOCK)
    }

    /** Call from WebViewClient.shouldInterceptRequest — returns empty response if URL is an ad. */
    fun checkRequest(url: String): WebResourceResponse? {
        if (!shouldBlock(url)) return null

        // Increment counters (thread-safe)
        val session = sessionCount.incrementAndGet()
        _sessionAdsBlocked.value = session   // StateFlow.value is thread-safe

        // Batch-save to disk every 10 blocks so we don't hammer SharedPreferences
        if (pendingSave.incrementAndGet() >= 10) {
            val saved = pendingSave.getAndSet(0)
            prefs.totalAdsBlocked = prefs.totalAdsBlocked + saved
        }

        return EMPTY_RESPONSE
    }

    /** Save any unsaved count to disk — call from Application.onTerminate or similar. */
    fun flushCounter() {
        val remaining = pendingSave.getAndSet(0)
        if (remaining > 0) prefs.totalAdsBlocked = prefs.totalAdsBlocked + remaining
    }

    private fun shouldBlock(url: String): Boolean {
        val host = Uri.parse(url).host?.lowercase()?.removePrefix("www.") ?: return false
        if (MEDIA_ALLOWLIST.contains(host)) return false
        if (blockedDomains.contains(host)) return true
        val parts = host.split(".")
        for (i in 1 until parts.size - 1) {
            if (blockedDomains.contains(parts.drop(i).joinToString("."))) return true
        }
        return false
    }

    /** CSS + JS injected after every page load to hide ad elements that slipped through. */
    fun getCosmeticScript(url: String? = null): String {
        if (url?.let(::isYouTubeCommunityPage) == true) return NOOP_SCRIPT

        return """
        (function(){
          var s=document.createElement('style');
          s.textContent=`
            [class*="banner-ad"],[class*="ad-banner"],[id*="ad-banner"],
            [class*="advertisement"],[id*="advertisement"],
            [class*="sponsor"],[id*="sponsor"],
            [class*="promoted"],[id*="promoted"],
            ytd-banner-promo-renderer,ytd-statement-banner-renderer,
            ytd-ad-slot-renderer,ytd-in-feed-ad-layout-renderer,
            #masthead-ad,yt-mealbar-promo-renderer,
            .ytd-banner-promo-renderer,
            [data-testid="sponsored-playlist"],
            iframe[src*="doubleclick"],iframe[src*="googlesyndication"]
            {display:none!important;height:0!important;}
          `;
          document.head.appendChild(s);
        })();
    """.trimIndent()
    }

    private fun isYouTubeCommunityPage(url: String): Boolean {
        val parsed = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = parsed.host?.lowercase()?.removePrefix("www.") ?: return false
        if (host != "youtube.com" && host != "m.youtube.com") return false
        return parsed.pathSegments.any { it.equals("community", ignoreCase = true) }
    }

    companion object {
        private const val NOOP_SCRIPT = "(function(){})();"

        private val EMPTY_RESPONSE
            get() = WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))

        private val MEDIA_ALLOWLIST = setOf(
            "audio-fa.scdn.co",
            "gew1-accesspoint.spotify.com",
            "yt3.ggpht.com",
        )

        private val ALWAYS_BLOCK = setOf(
            "doubleclick.net","googlesyndication.com","googleadservices.com",
            "google-analytics.com","googletagmanager.com","googletagservices.com",
            "adservice.google.com","imasdk.googleapis.com","pagead2.googlesyndication.com",
            "outbrain.com","taboola.com","criteo.com","criteo.net",
            "pubmatic.com","rubiconproject.com","openx.net","appnexus.com",
            "adsrvr.org","adroll.com","moatads.com","contextweb.com",
            "casalemedia.com","bidswitch.net","indexww.com","smartadserver.com",
            "revcontent.com","media.net","rhythmone.com","33across.com",
            "sharethrough.com","amazon-adsystem.com","aax.amazon-adsystem.com",
            "mixpanel.com","amplitude.com","segment.com","segment.io",
            "scorecardresearch.com","quantserve.com","bluekai.com",
            "nielsen.com","comscore.com","krxd.net","chartbeat.com",
            "hotjar.com","mouseflow.com","fullstory.com","heap.io",
            "connect.facebook.net","staticxx.facebook.com",
            "bat.bing.com","ads.linkedin.com","px.ads.linkedin.com",
            "popcash.net","popads.net","propellerads.com","exoclick.com",
        )
    }
}

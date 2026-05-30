package com.example.foxtune.ui.components

import android.app.Activity
import android.graphics.Bitmap
import android.view.ViewGroup
import android.view.View
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.foxtune.engine.AdBlocker

@Composable
fun WebBrowserView(
    webView: WebView,
    adBlocker: AdBlocker,
    onPageStarted: () -> Unit = {},
    onPageFinished: () -> Unit = {},
    onCanGoBack: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val context        = LocalContext.current
    val activity       = context as? Activity

    // ── Lifecycle: only call onResume, NOT onPause ───────────────────────────
    // Calling webView.onPause() suspends JavaScript timers and kills music playback.
    // We only resume to ensure the WebView is active when the app comes to foreground.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) webView.onResume()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    AndroidView(
        modifier = modifier,
        factory  = {
            webView.apply {

                // ── Ad blocking + page callbacks ─────────────────────────────
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView, request: WebResourceRequest,
                    ): WebResourceResponse? = adBlocker.checkRequest(request.url.toString())

                    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                        onPageStarted()
                        // Read canGoBack directly from the view (never stale)
                        onCanGoBack(view.canGoBack())
                    }

                    override fun onPageFinished(view: WebView, url: String) {
                        view.evaluateJavascript(adBlocker.getCosmeticScript(), null)
                        onPageFinished()
                        onCanGoBack(view.canGoBack())
                    }
                }

                // ── WebChromeClient: fullscreen video + media permissions ─────
                webChromeClient = object : WebChromeClient() {

                    private var fullscreenView: View?              = null
                    private var fullscreenCallback: CustomViewCallback? = null

                    /**
                     * Called when YouTube (or any site) requests fullscreen video.
                     * We add the provided [view] directly on top of the Activity's
                     * window so it covers everything, then hide system bars.
                     */
                    override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                        // If already in fullscreen, exit first
                        if (fullscreenView != null) { onHideCustomView(); return }

                        fullscreenView     = view
                        fullscreenCallback = callback

                        activity?.window?.let { window ->
                            val decorView = window.decorView as FrameLayout
                            decorView.addView(
                                view,
                                FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                ),
                            )
                            // Hide system bars in fullscreen mode
                            WindowCompat.getInsetsController(window, decorView).apply {
                                hide(WindowInsetsCompat.Type.systemBars())
                                systemBarsBehavior =
                                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            }
                        }
                    }

                    /**
                     * Called when the user exits fullscreen (e.g. presses the
                     * fullscreen button again or rotates the device).
                     */
                    override fun onHideCustomView() {
                        activity?.window?.let { window ->
                            val decorView = window.decorView as ViewGroup
                            fullscreenView?.let { decorView.removeView(it) }
                            // Restore system bars but keep immersive (app is still fullscreen)
                            WindowCompat.getInsetsController(window, decorView).apply {
                                hide(WindowInsetsCompat.Type.systemBars())
                                systemBarsBehavior =
                                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                            }
                        }
                        fullscreenCallback?.onCustomViewHidden()
                        fullscreenView     = null
                        fullscreenCallback = null
                    }

                    /**
                     * Grant media permissions automatically so:
                     * - YouTube can use the camera/microphone (for Live Chat, etc.)
                     * - Spotify can autoplay audio without a user-tap prompt
                     */
                    override fun onPermissionRequest(request: PermissionRequest) {
                        request.grant(request.resources)
                    }
                }

                // Ensure the WebView has keyboard/touch focus
                requestFocus()
            }
        },
        update = { /* WebView is reused — delegates already set above */ },
    )
}

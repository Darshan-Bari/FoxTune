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
                        view.evaluateJavascript(adBlocker.getCosmeticScript(url), null)
                        if (ENABLE_SPOTIFY_SEEK_TOUCH_BRIDGE &&
                            url.contains("open.spotify.com", ignoreCase = true)
                        ) {
                            view.evaluateJavascript(SPOTIFY_SEEK_TOUCH_BRIDGE, null)
                        }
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

private const val ENABLE_SPOTIFY_SEEK_TOUCH_BRIDGE = false

private const val SPOTIFY_SEEK_TOUCH_BRIDGE = """
    (function() {
      if (window.__foxtuneSpotifySeekTouchBridge) return;
      window.__foxtuneSpotifySeekTouchBridge = true;

      var activeSlider = null;
      var activeDispatchTarget = null;

      function targetInfo(node) {
        if (!node) return "";
        return [
          node.tagName || "",
          node.type || "",
          node.className || "",
          node.getAttribute && node.getAttribute("role") || "",
          node.getAttribute && node.getAttribute("aria-label") || "",
          node.getAttribute && node.getAttribute("data-testid") || "",
          node.getAttribute && node.getAttribute("data-encore-id") || ""
        ].join(" ").toLowerCase();
      }

      function looksLikeSeekNode(node) {
        var info = targetInfo(node);
        if (node.tagName === "INPUT" && node.type === "range") return true;
        if (info.indexOf("progressbar") !== -1) return true;
        if (info.indexOf("seek") !== -1) return true;
        if (info.indexOf("playback-progressbar") !== -1) return true;
        if (info.indexOf("slider") !== -1 && info.indexOf("volume") === -1) return true;
        return false;
      }

      function findSeekContainer(node) {
        var current = node;
        for (var i = 0; current && i < 4; i++, current = current.parentElement) {
          if (looksLikeSeekNode(current)) return current;
        }
        return null;
      }

      function findRange(container) {
        if (!container) return null;
        if (container.tagName === "INPUT" && container.type === "range") return container;

        var range = container.querySelector && container.querySelector('input[type="range"]');
        if (range && targetInfo(range).indexOf("volume") === -1) return range;

        var ranges = document.querySelectorAll('input[type="range"]');
        for (var i = 0; i < ranges.length; i++) {
          if (targetInfo(ranges[i]).indexOf("volume") === -1) return ranges[i];
        }
        return null;
      }

      function setNativeValue(input, value) {
        var descriptor = Object.getOwnPropertyDescriptor(input, "value");
        var prototype = Object.getPrototypeOf(input);
        var prototypeDescriptor = Object.getOwnPropertyDescriptor(prototype, "value");

        if (prototypeDescriptor && prototypeDescriptor.set && (!descriptor || descriptor.set !== prototypeDescriptor.set)) {
          prototypeDescriptor.set.call(input, value);
        } else {
          input.value = value;
        }
      }

      function updateSliderFromTouch(input, touch) {
        if (!input) return;
        var rect = input.getBoundingClientRect();
        if (!rect || rect.width <= 0) return;

        var min = parseFloat(input.min || "0");
        var max = parseFloat(input.max || "100");
        var percent = Math.max(0, Math.min(1, (touch.clientX - rect.left) / rect.width));
        var value = String(min + percent * (max - min));

        setNativeValue(input, value);
        input.dispatchEvent(new Event("input", { bubbles: true, cancelable: true }));
        input.dispatchEvent(new Event("change", { bubbles: true, cancelable: true }));
      }

      function emitMouse(type, touch, target) {
        var event = new MouseEvent(type, {
          bubbles: true,
          cancelable: true,
          view: window,
          clientX: touch.clientX,
          clientY: touch.clientY,
          screenX: touch.screenX,
          screenY: touch.screenY,
          button: 0,
          buttons: type === "mouseup" ? 0 : 1
        });
        target.dispatchEvent(event);
        if (target !== document) document.dispatchEvent(event);
      }

      function emitPointer(type, touch, target) {
        if (!window.PointerEvent) return;
        var event = new PointerEvent(type, {
          bubbles: true,
          cancelable: true,
          pointerId: 1,
          pointerType: "mouse",
          isPrimary: true,
          clientX: touch.clientX,
          clientY: touch.clientY,
          screenX: touch.screenX,
          screenY: touch.screenY,
          button: 0,
          buttons: type === "pointerup" ? 0 : 1
        });
        target.dispatchEvent(event);
        if (target !== document) document.dispatchEvent(event);
      }

      function dispatchDrag(type, touch, target) {
        emitPointer(type === "mousedown" ? "pointerdown" : type === "mousemove" ? "pointermove" : "pointerup", touch, target);
        emitMouse(type, touch, target);
      }

      document.addEventListener("touchstart", function(event) {
        if (!event.touches || !event.touches.length) return;
        var container = findSeekContainer(event.target);
        if (!container) return;

        activeSlider = findRange(container);
        activeDispatchTarget = activeSlider || container;
        updateSliderFromTouch(activeSlider, event.touches[0]);
        dispatchDrag("mousedown", event.touches[0], activeDispatchTarget);
        event.preventDefault();
        event.stopPropagation();
      }, { capture: true, passive: false });

      document.addEventListener("touchmove", function(event) {
        if (!activeDispatchTarget || !event.touches || !event.touches.length) return;
        updateSliderFromTouch(activeSlider, event.touches[0]);
        dispatchDrag("mousemove", event.touches[0], activeDispatchTarget);
        event.preventDefault();
        event.stopPropagation();
      }, { capture: true, passive: false });

      document.addEventListener("touchend", function(event) {
        if (!activeDispatchTarget) return;
        var touch = event.changedTouches && event.changedTouches[0];
        if (touch) {
          updateSliderFromTouch(activeSlider, touch);
          dispatchDrag("mouseup", touch, activeDispatchTarget);
        }
        activeSlider = null;
        activeDispatchTarget = null;
        event.preventDefault();
        event.stopPropagation();
      }, { capture: true, passive: false });

      document.addEventListener("touchcancel", function(event) {
        if (!activeDispatchTarget) return;
        var touch = event.changedTouches && event.changedTouches[0];
        if (touch) dispatchDrag("mouseup", touch, activeDispatchTarget);
        activeSlider = null;
        activeDispatchTarget = null;
      }, { capture: true, passive: false });
    })();
"""

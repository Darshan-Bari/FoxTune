package com.example.foxtune.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.foxtune.FoxTuneApplication
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.components.FloatingDraggableMenu
import com.example.foxtune.ui.components.WebBrowserView
import com.example.foxtune.ui.theme.AmoledBlack
import com.example.foxtune.ui.theme.FoxOrange

@Composable
fun BrowserScreen(
    service: MusicService,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = context.applicationContext as FoxTuneApplication
    val webView = remember(service.id) { app.webViewManager.getOrCreate(service, context) }
    val hideOverlaysForSpotify = service.id == "spotify"

    var isLoading by remember { mutableStateOf(true) }

    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window ?: return@DisposableEffect onDispose {}
        val controller = WindowCompat.getInsetsController(window, view)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose { controller.show(WindowInsetsCompat.Type.systemBars()) }
    }

    BackHandler {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            onClose()
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(AmoledBlack),
    ) {
        WebBrowserView(
            webView = webView,
            adBlocker = app.adBlocker,
            onPageStarted = { isLoading = true },
            onPageFinished = { isLoading = false },
            onCanGoBack = { },
            modifier = Modifier.fillMaxSize(),
        )

        if (!hideOverlaysForSpotify) {
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter),
            ) {
                LinearProgressIndicator(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding(),
                    color = FoxOrange,
                    trackColor = AmoledBlack,
                )
            }
        }

        if (!hideOverlaysForSpotify) {
            FloatingDraggableMenu(
                onHome = onClose,
                onRefresh = { webView.reload() },
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

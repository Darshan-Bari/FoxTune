package com.example.foxtune.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.foxtune.FoxTuneApplication
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.components.WebBrowserView
import com.example.foxtune.ui.theme.AmoledBlack
import com.example.foxtune.ui.theme.FoxOrange
import com.example.foxtune.ui.theme.SurfaceDark
import kotlinx.coroutines.delay

@Composable
fun BrowserScreen(
    service: MusicService,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context   = LocalContext.current
    val app       = context.applicationContext as FoxTuneApplication
    val webView   = remember(service.id) { app.webViewManager.getOrCreate(service, context) }

    var toolbarVisible by remember { mutableStateOf(true) }
    var isLoading      by remember { mutableStateOf(true) }

    // Show toolbar on page load, then auto-hide after 4 s
    LaunchedEffect(isLoading) {
        if (isLoading) {
            toolbarVisible = true
        } else {
            delay(4_000)
            toolbarVisible = false
        }
    }

    // ── Immersive full-screen ────────────────────────────────────────────────
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window ?: return@DisposableEffect onDispose {}
        val ctrl   = WindowCompat.getInsetsController(window, view)
        ctrl.hide(WindowInsetsCompat.Type.systemBars())
        ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        onDispose { ctrl.show(WindowInsetsCompat.Type.systemBars()) }
    }

    // ── Back gesture fix ─────────────────────────────────────────────────────
    // Always read webView.canGoBack() DIRECTLY at the moment the gesture fires.
    // Using a stale state variable is unreliable for SPAs (YouTube, Spotify)
    // because pushState() navigations don't trigger onPageStarted callbacks.
    BackHandler {
        if (webView.canGoBack()) webView.goBack() else onClose()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AmoledBlack),
    ) {
        // ── Website ───────────────────────────────────────────────────────────
        WebBrowserView(
            webView        = webView,
            adBlocker      = app.adBlocker,
            onPageStarted  = { isLoading = true },
            onPageFinished = { isLoading = false },
            // We still track canGoBack for the bottom bar button's enabled state
            onCanGoBack    = { /* handled directly by webView.canGoBack() above */ },
            modifier       = Modifier.fillMaxSize(),
        )

        // ── Loading bar ───────────────────────────────────────────────────────
        AnimatedVisibility(
            visible  = isLoading,
            enter    = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            LinearProgressIndicator(
                modifier   = Modifier.fillMaxWidth().statusBarsPadding(),
                color      = FoxOrange, trackColor = AmoledBlack,
            )
        }

        // ── Top toolbar ───────────────────────────────────────────────────────
        AnimatedVisibility(
            visible  = toolbarVisible,
            enter    = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter),
        ) {
            TopBrowserBar(
                service = service,
                onBack  = { if (webView.canGoBack()) webView.goBack() else onClose() },
                onClose = onClose,
            )
        }

        // ── Bottom toolbar ────────────────────────────────────────────────────
        AnimatedVisibility(
            visible  = toolbarVisible,
            enter    = fadeIn(), exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomBrowserBar(
                canGoBack = webView.canGoBack(),
                onBack    = { if (webView.canGoBack()) webView.goBack() },
                onReload  = { webView.reload() },
                onHome    = onClose,
            )
        }

        // ── Floating "show controls" FAB (visible when toolbar is hidden) ─────
        AnimatedVisibility(
            visible  = !toolbarVisible,
            enter    = fadeIn(), exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(16.dp),
        ) {
            SmallFloatingActionButton(
                onClick        = { toolbarVisible = true },
                containerColor = SurfaceDark.copy(alpha = 0.85f),
                contentColor   = FoxOrange,
                shape          = CircleShape,
                modifier       = Modifier.shadow(4.dp, CircleShape),
            ) {
                Icon(Icons.Default.Menu, contentDescription = "Show controls")
            }
        }
    }
}

@Composable
private fun TopBrowserBar(
    service: MusicService, onBack: () -> Unit, onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark.copy(alpha = 0.95f))
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Icon(imageVector = service.icon, contentDescription = null, tint = FoxOrange,
            modifier = Modifier.padding(end = 8.dp))
        Text(text = service.name, style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f))
        IconButton(onClick = onClose) {
            Icon(Icons.Default.Close, contentDescription = "Close")
        }
    }
}

@Composable
private fun BottomBrowserBar(
    canGoBack: Boolean, onBack: () -> Unit, onReload: () -> Unit, onHome: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceDark.copy(alpha = 0.95f))
            .navigationBarsPadding()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, enabled = canGoBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Page back",
                tint = if (canGoBack) MaterialTheme.colorScheme.onSurface
                       else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
        }
        IconButton(onClick = onReload) {
            Icon(Icons.Default.Refresh, contentDescription = "Reload")
        }
        IconButton(onClick = onHome) {
            Icon(Icons.Default.Home, contentDescription = "Home")
        }
    }
}

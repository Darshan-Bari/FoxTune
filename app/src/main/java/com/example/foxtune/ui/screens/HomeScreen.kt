package com.example.foxtune.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.foxtune.R
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.components.GlassBottomBar
import com.example.foxtune.ui.components.HomeHeroCard
import com.example.foxtune.ui.components.ServiceCard
import com.example.foxtune.ui.theme.FoxOrange
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onServiceClick: (MusicService) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleState =
        remember {
            MutableTransitionState(false).apply { targetState = true }
        }
    val screenAlpha by animateFloatAsState(
        targetValue = if (visibleState.targetState) 1f else 0f,
        animationSpec = tween(durationMillis = 500),
        label = "homeScreenFade",
    )
    val headerOffset by animateDpAsState(
        targetValue = if (visibleState.targetState) 0.dp else 18.dp,
        animationSpec = tween(durationMillis = 450),
        label = "homeHeaderOffset",
    )
    val services =
        remember {
            listOfNotNull(
                MusicService.findById("spotify"),
                MusicService.findById("youtube_music"),
                MusicService.findById("youtube"),
            )
        }

    LaunchedEffect(Unit) {
        visibleState.targetState = true
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.home_page),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f)),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors =
                                listOf(
                                    Color.Black.copy(alpha = 0.34f),
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.68f),
                                ),
                        ),
                    ),
        )
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.46f),
                                ),
                            radius = 980f,
                        ),
                    ),
        )

        Box(
            modifier =
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 120.dp)
                    .size(220.dp)
                    .background(
                        Brush.radialGradient(
                            colors =
                                listOf(
                                    FoxOrange.copy(alpha = 0.22f),
                                    Color.Transparent,
                                ),
                        ),
                    ),
        )

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .alpha(screenAlpha)
                    .padding(WindowInsets.statusBars.asPaddingValues())
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 92.dp),
        ) {
            HeaderSection(
                modifier = Modifier.offset(y = headerOffset),
            )

            Spacer(modifier = Modifier.height(16.dp))

            AnimatedVisibility(
                visibleState = visibleState,
                enter =
                    fadeIn(animationSpec = tween(durationMillis = 420, delayMillis = 80)) +
                        slideInVertically(
                            animationSpec = tween(durationMillis = 420, delayMillis = 80),
                            initialOffsetY = { it / 5 },
                        ),
            ) {
                HomeHeroCard()
            }

            Spacer(modifier = Modifier.height(12.dp))

            services.forEachIndexed { index, service ->
                AnimatedVisibility(
                    visibleState = visibleState,
                    enter =
                        fadeIn(
                            animationSpec =
                                tween(
                                    durationMillis = 340,
                                    delayMillis = 150 + index * 85,
                                ),
                        ) +
                            slideInVertically(
                                animationSpec =
                                    tween(
                                        durationMillis = 340,
                                        delayMillis = 150 + index * 85,
                                    ),
                                initialOffsetY = { it / 4 },
                            ),
                ) {
                    ServiceCard(
                        service = service,
                        onClick = { onServiceClick(service) },
                        modifier = Modifier.padding(bottom = 10.dp),
                    )
                }
            }
        }

        AnimatedVisibility(
            visibleState = visibleState,
            enter =
                fadeIn(animationSpec = tween(durationMillis = 420, delayMillis = 260)) +
                    slideInVertically(
                        animationSpec = tween(durationMillis = 420, delayMillis = 260),
                        initialOffsetY = { it / 3 },
                    ),
            modifier =
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(WindowInsets.navigationBars.asPaddingValues())
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        ) {
            GlassBottomBar(
                onHomeClick = {},
                onSettingsClick = onSettingsClick,
            )
        }
    }
}

@Composable
private fun HeaderSection(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val dayDateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(60_000L)
        }
    }

    Column(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = now.format(dayDateFormatter),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.66f),
                textAlign = TextAlign.End,
            )
            Text(
                text = now.format(timeFormatter),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.82f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "FoxTune",
            style = MaterialTheme.typography.displaySmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Your music universe",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White.copy(alpha = 0.78f),
        )
    }
}

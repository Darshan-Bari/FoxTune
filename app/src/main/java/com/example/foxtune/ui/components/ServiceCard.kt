package com.example.foxtune.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.foxtune.R
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.theme.FoxOrange
import com.example.foxtune.ui.theme.TextSecondary

@Composable
fun ServiceCard(
    service: MusicService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.965f else 1f,
        label = "serviceCardScale",
    )
    val elevation by animateDpAsState(
        targetValue =
            when {
                pressed -> 8.dp
                hovered -> 22.dp
                else -> 14.dp
            },
        label = "serviceCardElevation",
    )
    val logoRes = serviceLogoRes(service.id)

    GlassCard(
        modifier =
            modifier
                .scale(scale)
                .shadow(
                    elevation = elevation,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    clip = false,
                )
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                ),
        cornerRadius = 24.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier =
                    Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        serviceAccent(service).copy(alpha = 0.35f),
                                        Color.White.copy(alpha = 0.10f),
                                    ),
                            ),
                        ),
                contentAlignment = Alignment.Center,
            ) {
                if (logoRes != null) {
                    Image(
                        painter = painterResource(logoRes),
                        contentDescription = service.name,
                        modifier = Modifier.size(36.dp),
                    )
                } else {
                    Icon(
                        imageVector = service.icon,
                        contentDescription = service.name,
                        tint = FoxOrange,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = serviceDescription(service.id),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun serviceLogoRes(serviceId: String): Int? =
    when (serviceId) {
        "spotify" -> R.drawable.spotify
        "youtube_music" -> R.drawable.yt_music
        "youtube" -> R.drawable.youtube
        else -> null
    }

private fun serviceDescription(serviceId: String): String =
    when (serviceId) {
        "spotify" -> "Your playlists and favorites"
        "youtube_music" -> "Albums, mixes and recommendations"
        "youtube" -> "Music videos and live performances"
        else -> "Open your music service"
    }

private fun serviceAccent(service: MusicService): Color =
    service.accentColor?.let { Color(it) } ?: FoxOrange

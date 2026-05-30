package com.example.foxtune.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.example.foxtune.model.MusicService
import com.example.foxtune.ui.theme.FoxOrange
import com.example.foxtune.ui.theme.SurfaceDark
import com.example.foxtune.ui.theme.SurfaceElevated

/**
 * A tappable card on the Home screen representing one music streaming service.
 * Animates slightly smaller when pressed for a satisfying tactile feel.
 */
@Composable
fun ServiceCard(
    service: MusicService,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // IMPORTANT: MutableInteractionSource must be wrapped in remember{}
    // so the same instance survives recompositions. Without remember{},
    // a new source is created every frame and press state never fires.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    // Animate the card scale: slightly smaller when pressed, normal when released
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        label = "cardScale",
    )

    Card(
        onClick = onClick,
        modifier = modifier
            .scale(scale)
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (pressed) SurfaceElevated else SurfaceDark,
        ),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = service.icon,
                contentDescription = null,
                tint = FoxOrange,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = service.name,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

package com.example.foxtune.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.foxtune.ui.theme.FoxOrange
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun FloatingDraggableMenu(
    onHome: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val scope = rememberCoroutineScope()
        val buttonSizePx = with(density) { 58.dp.toPx() }
        val menuWidthPx = with(density) { 156.dp.toPx() }
        val menuHeightPx = with(density) { 154.dp.toPx() }
        val menuGapPx = with(density) { 12.dp.toPx() }
        val edgePaddingPx = with(density) { 18.dp.toPx() }
        val maxWidthPx = with(density) { maxWidth.toPx() }
        val maxHeightPx = with(density) { maxHeight.toPx() }
        val maxButtonX = (maxWidthPx - buttonSizePx - edgePaddingPx).coerceAtLeast(edgePaddingPx)
        val maxButtonY = (maxHeightPx - buttonSizePx - edgePaddingPx).coerceAtLeast(edgePaddingPx)
        val offsetX = remember { Animatable(0f) }
        val offsetY = remember { Animatable(0f) }
        var initialized by remember { mutableStateOf(false) }
        var expanded by remember { mutableStateOf(false) }

        fun constrainedX(x: Float): Float = x.coerceIn(edgePaddingPx, maxButtonX)

        fun constrainedY(y: Float): Float = y.coerceIn(edgePaddingPx, maxButtonY)

        LaunchedEffect(maxWidthPx, maxHeightPx) {
            val defaultX = constrainedX(maxWidthPx - buttonSizePx - edgePaddingPx)
            val defaultY = constrainedY(maxHeightPx - buttonSizePx - edgePaddingPx)

            if (!initialized) {
                offsetX.snapTo(defaultX)
                offsetY.snapTo(defaultY)
                initialized = true
            } else {
                offsetX.animateTo(constrainedX(offsetX.value), animationSpec = spring())
                offsetY.animateTo(constrainedY(offsetY.value), animationSpec = spring())
            }
        }

        val menuMaxX = (maxWidthPx - menuWidthPx - edgePaddingPx).coerceAtLeast(edgePaddingPx)
        val menuMaxY = (maxHeightPx - menuHeightPx - edgePaddingPx).coerceAtLeast(edgePaddingPx)
        val menuX = offsetX.value.coerceIn(edgePaddingPx, menuMaxX)
        val menuY =
            if (offsetY.value > menuHeightPx + edgePaddingPx + menuGapPx) {
                offsetY.value - menuHeightPx - menuGapPx
            } else {
                offsetY.value + buttonSizePx + menuGapPx
            }.coerceIn(edgePaddingPx, menuMaxY)

        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn(tween(140)) + scaleIn(tween(180), initialScale = 0.92f),
            exit = fadeOut(tween(120)) + scaleOut(tween(140), targetScale = 0.92f),
            modifier =
                Modifier.offset {
                    IntOffset(menuX.roundToInt(), menuY.roundToInt())
                },
        ) {
            GlassCard(
                modifier = Modifier.width(156.dp),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(vertical = 8.dp),
                shadowElevation = 18.dp,
            ) {
                Column {
                    MenuAction(
                        icon = Icons.Filled.Home,
                        label = "Home",
                        onClick = {
                            expanded = false
                            onHome()
                        },
                    )
                    MenuAction(
                        icon = Icons.Filled.Refresh,
                        label = "Refresh",
                        onClick = {
                            expanded = false
                            onRefresh()
                        },
                    )
                    MenuAction(
                        icon = Icons.Filled.Close,
                        label = "Close",
                        onClick = { expanded = false },
                    )
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .offset {
                        IntOffset(
                            offsetX.value.roundToInt(),
                            offsetY.value.roundToInt(),
                        )
                    }
                    .size(58.dp)
                    .shadow(18.dp, CircleShape, clip = false)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Black.copy(alpha = 0.26f),
                                ),
                        ),
                    )
                    .border(
                        BorderStroke(
                            width = 1.dp,
                            brush =
                                Brush.linearGradient(
                                    listOf(
                                        Color.White.copy(alpha = 0.38f),
                                        FoxOrange.copy(alpha = 0.36f),
                                    ),
                                ),
                        ),
                        CircleShape,
                    )
                    .then(
                        if (!expanded) {
                            Modifier.pointerInput(maxWidthPx, maxHeightPx) {
                                detectDragGestures(
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        scope.launch {
                                            offsetX.snapTo(constrainedX(offsetX.value + dragAmount.x))
                                            offsetY.snapTo(constrainedY(offsetY.value + dragAmount.y))
                                        }
                                    },
                                )
                            }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = LocalIndication.current,
                        role = Role.Button,
                        onClick = { expanded = !expanded },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (expanded) Icons.Filled.Close else Icons.Filled.Menu,
                contentDescription = if (expanded) "Close menu" else "Open menu",
                tint = FoxOrange,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
private fun MenuAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = FoxOrange,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.92f),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

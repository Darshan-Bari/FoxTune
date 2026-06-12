package com.example.foxtune.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.foxtune.ui.theme.FoxOrange

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    shadowElevation: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier =
            modifier
                .shadow(
                    elevation = shadowElevation,
                    shape = shape,
                    clip = false,
                )
                .clip(shape)
                .background(
                    brush =
                        Brush.linearGradient(
                            colors =
                                listOf(
                                    Color.White.copy(alpha = 0.18f),
                                    Color.White.copy(alpha = 0.08f),
                                    Color.Black.copy(alpha = 0.18f),
                                ),
                        ),
                )
                .border(
                    border =
                        BorderStroke(
                            width = 1.dp,
                            brush =
                                Brush.linearGradient(
                                    colors =
                                        listOf(
                                            Color.White.copy(alpha = 0.34f),
                                            FoxOrange.copy(alpha = 0.16f),
                                            Color.White.copy(alpha = 0.10f),
                                        ),
                                ),
                        ),
                    shape = shape,
                )
                .padding(contentPadding),
        content = content,
    )
}

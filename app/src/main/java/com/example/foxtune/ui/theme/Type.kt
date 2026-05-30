package com.example.foxtune.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography =
    Typography(
        headlineMedium =
            TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
            ),
        titleMedium =
            TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
            ),
        bodyMedium =
            TextStyle(
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary,
            ),
        labelMedium =
            TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = TextSecondary,
            ),
    )

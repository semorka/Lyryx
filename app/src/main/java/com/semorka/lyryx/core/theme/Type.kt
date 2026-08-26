package com.semorka.lyryx.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 14.sp
    ),

    labelMedium = TextStyle(
        fontFamily = dmserifFontFamily,
        fontSize = 23.sp
    ),

    labelLarge = TextStyle(
        fontFamily = dmserifFontFamily,
        fontSize = 28.sp
    ),

    titleMedium = TextStyle(
        fontFamily = ultraFontFamily,
        fontSize = 29.sp
    ),

    titleLarge = TextStyle(
        fontFamily = ultraFontFamily,
        fontSize = 32.sp
    )

    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)
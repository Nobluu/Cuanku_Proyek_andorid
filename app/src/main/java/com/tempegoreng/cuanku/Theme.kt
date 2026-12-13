package com.tempegoreng.cuanku

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF1F3C88)
val Yellow = Color(0xFFF2B705)
val SoftBlue = Color(0xFFEEF1FB)
val OverRed = Color(0xFFD32F2F)

@Composable
fun CuankuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Navy,
            onPrimary = Color.White,
            secondary = Yellow,
            onSecondary = Color(0xFF1A1A1A),
            background = Color(0xFFF7F8FC),
            surface = Color.White,
        ),
        content = content,
    )
}

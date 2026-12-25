package com.talkora.chat.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TalkoraGreen = Color(0xFF075E54)
val TalkoraLightGreen = Color(0xFF25D366)
val TalkoraTeal = Color(0xFF128C7E)
val TalkoraBackground = Color(0xFFECE5DD)
val BubbleOutgoing = Color(0xFFE7FFDB)
val BubbleIncoming = Color(0xFFFFFFFF)

private val DarkColorScheme = darkColorScheme(
    primary = TalkoraTeal,
    secondary = TalkoraLightGreen,
    background = Color(0xFF121B22),
    surface = Color(0xFF1F2C34)
)

private val LightColorScheme = lightColorScheme(
    primary = TalkoraGreen,
    secondary = TalkoraLightGreen,
    background = Color(0xFFF0F2F5),
    surface = Color.White
)

@Composable
fun TalkoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography(),
        content = content
    )
}

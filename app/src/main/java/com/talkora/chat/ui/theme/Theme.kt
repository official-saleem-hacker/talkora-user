package com.talkora.chat.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TalkoraGreen = Color(0xFF075E54)
val TalkoraLightGreen = Color(0xFF25D366)
val TalkoraTeal = Color(0xFF128C7E)
val TalkoraDark = Color(0xFF121B22)
val BubbleOutgoing = Color(0xFFE7FFDB)
val BubbleIncoming = Color(0xFFFFFFFF)

private val LightScheme = lightColorScheme(
    primary = TalkoraGreen,
    secondary = TalkoraLightGreen,
    background = Color(0xFFECE5DD),
    surface = Color.White
)

@Composable
fun TalkoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightScheme,
        content = content
    )
}

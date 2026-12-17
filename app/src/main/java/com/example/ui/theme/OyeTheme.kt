package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import com.example.data.AtmosphereKey
import com.example.data.ColorMode

private val OyeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun OyeTheme(
    themeKey: AtmosphereKey,
    colorMode: ColorMode,
    content: @Composable () -> Unit
) {
    val target = OyePalettes.of(themeKey, colorMode)
    val spec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 280)

    val bg by animateColorAsState(target.bg, spec, label = "bg")
    val surface by animateColorAsState(target.surface, spec, label = "surface")
    val elev by animateColorAsState(target.elev, spec, label = "elev")
    val bubbleIn by animateColorAsState(target.bubbleIn, spec, label = "bubbleIn")
    val bubbleOut by animateColorAsState(target.bubbleOut, spec, label = "bubbleOut")
    val text by animateColorAsState(target.text, spec, label = "text")
    val muted by animateColorAsState(target.muted, spec, label = "muted")
    val accent by animateColorAsState(target.accent, spec, label = "accent")
    val accentFg by animateColorAsState(target.accentFg, spec, label = "accentFg")

    val animated = target.copy(
        bg = bg,
        surface = surface,
        elev = elev,
        bubbleIn = bubbleIn,
        bubbleOut = bubbleOut,
        text = text,
        muted = muted,
        accent = accent,
        accentFg = accentFg
    )

    CompositionLocalProvider(LocalOyePalette provides animated) {
        MaterialTheme(
            colorScheme = animated.toColorScheme(),
            typography = OyeTypography,
            shapes = OyeShapes,
            content = content
        )
    }
}

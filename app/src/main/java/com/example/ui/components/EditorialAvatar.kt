package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.AvatarKey
import com.example.ui.theme.AvatarColors
import com.example.ui.theme.LocalOyePalette

/**
 * Editorial monochrome-to-color squircle portraits matching the exact inline SVG avatars in OYE.
 */
@Composable
fun EditorialAvatar(
    avatar: AvatarKey,
    fullColor: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    cornerRadius: Dp = 13.dp
) {
    val palette = LocalOyePalette.current
    val saturation by animateFloatAsState(
        targetValue = if (fullColor) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "avatarColor"
    )

    fun tone(color: Color): Color {
        if (saturation >= 0.99f) return color
        val lum = (color.luminance() * 0.88f + 0.06f).coerceIn(0f, 1f)
        val sepia = Color(
            red = (lum * 1.06f).coerceIn(0f, 1f),
            green = (lum * 0.98f).coerceIn(0f, 1f),
            blue = (lum * 0.88f).coerceIn(0f, 1f),
            alpha = color.alpha
        )
        return lerp(sepia, color, saturation)
    }

    val shape = RoundedCornerShape(cornerRadius)
    Canvas(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, palette.hairline, shape)
    ) {
        val s = this.size.width / 80f
        fun pt(x: Float, y: Float) = Offset(x * s, y * s)

        when (avatar) {
            AvatarKey.SAHIL -> {
                drawRect(tone(AvatarColors.sahilBg))
                drawCircle(tone(AvatarColors.sahilSun.copy(alpha = 0.85f)), 24f * s, pt(58f, 22f))
                val coat = Path().apply {
                    moveTo(12f * s, 80f * s)
                    cubicTo(16f * s, 54f * s, 32f * s, 48f * s, 44f * s, 48f * s)
                    cubicTo(58f * s, 48f * s, 68f * s, 58f * s, 72f * s, 80f * s)
                    close()
                }
                drawPath(coat, tone(AvatarColors.sahilCoat))
                drawCircle(tone(AvatarColors.sahilSkin), 13f * s, pt(40f, 34f))
            }

            AvatarKey.ROHAN -> {
                drawRect(tone(AvatarColors.rohanBg))
                val hill = Path().apply {
                    moveTo(0f, 54f * s)
                    quadraticTo(40f * s, 34f * s, 80f * s, 54f * s)
                    lineTo(80f * s, 80f * s)
                    lineTo(0f, 80f * s)
                    close()
                }
                drawPath(hill, tone(AvatarColors.rohanHill))
                drawCircle(tone(AvatarColors.rohanSkin), 13f * s, pt(40f, 33f))
                val coat = Path().apply {
                    moveTo(22f * s, 80f * s)
                    cubicTo(24f * s, 58f * s, 56f * s, 58f * s, 58f * s, 80f * s)
                    close()
                }
                drawPath(coat, tone(AvatarColors.rohanCoat))
            }

            AvatarKey.MEERA -> {
                drawRect(tone(AvatarColors.meeraBg))
                drawRect(tone(AvatarColors.meeraBand), topLeft = pt(0f, 44f), size = Size(80f * s, 36f * s))
                val hair = Path().apply {
                    moveTo(20f * s, 38f * s)
                    cubicTo(20f * s, 18f * s, 60f * s, 18f * s, 60f * s, 38f * s)
                    lineTo(64f * s, 62f * s)
                    lineTo(16f * s, 62f * s)
                    close()
                }
                drawPath(hair, tone(AvatarColors.meeraHair))
                drawCircle(tone(AvatarColors.meeraSkin), 12.5f * s, pt(40f, 36f))
            }

            AvatarKey.AARAV -> {
                drawRect(tone(AvatarColors.aaravBg))
                drawCircle(tone(AvatarColors.aaravSun.copy(alpha = 0.78f)), 22f * s, pt(24f, 24f))
                val coat = Path().apply {
                    moveTo(18f * s, 80f * s)
                    cubicTo(22f * s, 52f * s, 58f * s, 52f * s, 62f * s, 80f * s)
                    close()
                }
                drawPath(coat, tone(AvatarColors.aaravCoat))
                drawCircle(tone(AvatarColors.aaravSkin), 13f * s, pt(40f, 35f))
            }

            AvatarKey.STUDIO -> {
                drawRect(tone(AvatarColors.studioBg))
                drawCircle(
                    color = tone(AvatarColors.studioRing),
                    radius = 22f * s,
                    center = pt(40f, 40f),
                    style = Stroke(width = 4f * s)
                )
                drawCircle(tone(AvatarColors.studioCore), 9f * s, pt(40f, 40f))
            }

            AvatarKey.GOA -> {
                drawRect(tone(AvatarColors.goaBg))
                drawCircle(tone(AvatarColors.goaSun), 16f * s, pt(40f, 34f))
                val sea = Path().apply {
                    moveTo(0f, 54f * s)
                    quadraticTo(40f * s, 42f * s, 80f * s, 54f * s)
                    lineTo(80f * s, 80f * s)
                    lineTo(0f, 80f * s)
                    close()
                }
                drawPath(sea, tone(AvatarColors.goaSea))
            }

            AvatarKey.VAULT -> {
                drawRect(tone(AvatarColors.vaultBg))
                drawRoundRect(
                    color = tone(AvatarColors.vaultStroke),
                    topLeft = pt(22f, 26f),
                    size = Size(36f * s, 28f * s),
                    cornerRadius = CornerRadius(6f * s, 6f * s),
                    style = Stroke(width = 3f * s)
                )
            }
        }
    }
}

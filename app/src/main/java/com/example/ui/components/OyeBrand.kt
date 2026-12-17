package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.PathMeasure
import android.graphics.Path as AndroidPath
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AtmosphereKey
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.OyePalettes
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.roundToInt
import kotlin.random.Random

private data class RibbonSample(val x: Float, val y: Float, val angleDeg: Float)

private data class RibbonLoop(
    val samples: List<RibbonSample>,
    val phaseOffset: Float,
    val light: Color,
    val shade: Color
)

private fun buildRibbonLoops(): List<RibbonLoop> {
    fun sample(path: AndroidPath, phase: Float, light: Color, shade: Color): RibbonLoop {
        val pm = PathMeasure(path, true)
        val len = pm.length.coerceAtLeast(1f)
        val pos = FloatArray(2)
        val next = FloatArray(2)
        val count = 180
        val pts = List(count) { i ->
            val s = (i.toFloat() / count) * len
            pm.getPosTan(s, pos, null)
            pm.getPosTan((s + 0.55f) % len, next, null)
            val angle = Math.toDegrees(atan2((next[1] - pos[1]).toDouble(), (next[0] - pos[0]).toDouble())).toFloat()
            RibbonSample(pos[0] / 74f, pos[1] / 66f, angle)
        }
        return RibbonLoop(pts, phase, light, shade)
    }

    val p1 = AndroidPath().apply {
        moveTo(24f, 10f)
        cubicTo(14f, 5f, 7f, 12f, 11f, 21f)
        cubicTo(15f, 29f, 27f, 38f, 43f, 50f)
        cubicTo(52f, 58f, 63f, 62f, 63f, 51f)
        cubicTo(63f, 40f, 53f, 32f, 41f, 23f)
        cubicTo(34f, 17f, 28f, 12f, 24f, 10f)
        close()
    }
    val p2 = AndroidPath().apply {
        moveTo(53f, 11f)
        cubicTo(65f, 6f, 71f, 14f, 66f, 25f)
        cubicTo(62f, 36f, 48f, 46f, 34f, 56f)
        cubicTo(21f, 65f, 11f, 58f, 11f, 48f)
        cubicTo(12f, 36f, 25f, 29f, 40f, 18f)
        cubicTo(45f, 14f, 49f, 12f, 53f, 11f)
        close()
    }
    return listOf(
        sample(p1, 0f, OyePalettes.ribbonIvoryLight, OyePalettes.ribbonIvoryShade),
        sample(p2, 0.46f, OyePalettes.ribbonCopperLight, OyePalettes.ribbonCopperShade)
    )
}

@Composable
fun OyeEmblem(
    height: Dp,
    modifier: Modifier = Modifier,
    animateFlow: Boolean = true
) {
    val emblemBitmap = ImageBitmapCache.emblem()
    val width = height * (74f / 66f)
    val loops = remember { buildRibbonLoops() }
    val transition = rememberInfiniteTransition(label = "ribbonFlow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2700, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ribbonPhase"
    )

    Canvas(
        modifier = modifier
            .size(width = width, height = height)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        val dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1))
        drawImage(
            image = emblemBitmap,
            dstOffset = IntOffset.Zero,
            dstSize = dstSize
        )
        if (animateFlow) {
            val sx = size.width
            val sy = size.height
            fun drawBand(loop: RibbonLoop, phase: Float, along: Float, across: Float, color: Color, opacity: Float) {
                val norm = ((phase % 1f) + 1f) % 1f
                val sample = loop.samples[(norm * loop.samples.size).toInt().coerceIn(0, loop.samples.lastIndex)]
                val rx = (along / 74f) * sx
                val ry = (across / 66f) * sy
                withTransform({
                    translate(sample.x * sx, sample.y * sy)
                    rotate(sample.angleDeg, pivot = Offset.Zero)
                    scale(scaleX = 1f, scaleY = (ry / rx).coerceAtLeast(0.1f), pivot = Offset.Zero)
                }) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to color.copy(alpha = opacity),
                            0.36f to color.copy(alpha = opacity * 0.72f),
                            0.72f to color.copy(alpha = opacity * 0.2f),
                            1.0f to Color.Transparent,
                            center = Offset.Zero,
                            radius = rx.coerceAtLeast(1f)
                        ),
                        radius = rx,
                        center = Offset.Zero,
                        blendMode = BlendMode.SrcAtop
                    )
                }
            }
            for (loop in loops) {
                val t = progress + loop.phaseOffset
                for (i in 0 until 3) {
                    val p = t + i / 3f
                    drawBand(loop, p - 0.064f, 9.2f, 10.6f, loop.shade, 0.32f)
                    drawBand(loop, p, 9.8f, 10.7f, loop.light, 0.56f)
                    drawBand(loop, p + 0.022f, 2.8f, 9.4f, loop.light, 0.30f)
                }
            }
        }
    }
}

@Composable
fun OyeLockup(
    emblemHeight: Dp,
    themeKey: AtmosphereKey,
    modifier: Modifier = Modifier,
    animateFlow: Boolean = true
) {
    val palette = LocalOyePalette.current
    val useOriginalWordmark = palette.isDark && themeKey == AtmosphereKey.OBSIDIAN
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(emblemHeight * 0.14f)
    ) {
        OyeEmblem(height = emblemHeight, animateFlow = animateFlow)
        Image(
            painter = painterResource(id = R.drawable.ic_oye_wordmark),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = if (useOriginalWordmark) null else ColorFilter.tint(palette.text),
            modifier = Modifier.height(emblemHeight * 0.54f)
        )
    }
}

private object ImageBitmapCache {
    @Composable
    fun emblem() = androidx.compose.ui.graphics.ImageBitmap.imageResource(R.drawable.ic_oye_emblem)
}

@Composable
fun FilmGrainOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return
    val brush = remember {
        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val rng = Random(42)
        val pixels = IntArray(size * size)
        for (i in pixels.indices) {
            val v = rng.nextInt(256)
            pixels[i] = AndroidColor.argb(255, v, v, v)
        }
        bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        ShaderBrush(ImageShader(bmp.asImageBitmap(), TileMode.Repeated, TileMode.Repeated))
    }
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(brush = brush, alpha = 0.022f)
    }
}

@Composable
fun OyeSplashOverlay(
    visible: Boolean,
    runId: Int,
    themeKey: AtmosphereKey,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val progress = remember { Animatable(0f) }
    var copyVisible by remember { mutableStateOf(false) }

    LaunchedEffect(visible, runId) {
        if (visible) {
            copyVisible = false
            progress.snapTo(0f)
            delay(80)
            copyVisible = true
            progress.animateTo(1f, animationSpec = tween(durationMillis = 1550, easing = LinearEasing))
            delay(160)
            onFinish()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(420)) + scaleOut(targetScale = 1.04f, animationSpec = tween(420)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.bg)
                .background(
                    Brush.radialGradient(
                        0.0f to palette.accentSoft,
                        0.6f to Color.Transparent
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OyeLockup(
                    emblemHeight = 76.dp,
                    themeKey = themeKey,
                    animateFlow = true
                )
                Spacer(modifier = Modifier.height(26.dp))
                Column(
                    modifier = Modifier.alpha(if (copyVisible) 1f else 0f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(R.string.splash_wordmark),
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        letterSpacing = (-0.6).sp,
                        color = palette.text,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.splash_tagline),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = palette.muted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(2.dp)
                            .clip(CircleShape)
                            .background(palette.hairlineStrong)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress.value)
                                .background(palette.accent)
                        )
                    }
                }
            }

            Surface(
                onClick = onFinish,
                shape = CircleShape,
                color = palette.surfaceGlass,
                border = BorderStroke(1.dp, palette.hairlineStrong),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(24.dp)
                    .minimumInteractiveComponentSize()
            ) {
                Text(
                    text = stringResource(R.string.splash_skip),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = palette.muted,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

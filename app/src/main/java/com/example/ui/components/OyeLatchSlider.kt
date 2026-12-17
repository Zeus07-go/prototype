package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Physical 3.0s spring-loaded OYE Latch slider:
 * drag right to >= 92% and hold for 3.0s with tactile ratchet ticks and subtle vibration
 * to fire an OYE Override through Focus Shield.
 */
@Composable
fun OyeLatchSlider(
    promptText: String,
    highlighted: Boolean,
    onGrab: () -> Unit,
    onRatchet: (progress: Float) -> Unit,
    onEarlyRelease: () -> Unit,
    onTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val offsetPx = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isHoldingAtEnd by remember { mutableStateOf(false) }
    var holdSeconds by remember { mutableFloatStateOf(0f) }
    var jitterStep by remember { mutableStateOf(0) }
    var triggeredDuringGesture by remember { mutableStateOf(false) }

    val latestOnRatchet by rememberUpdatedState(onRatchet)
    val latestOnTriggered by rememberUpdatedState(onTriggered)

    LaunchedEffect(isHoldingAtEnd) {
        if (!isHoldingAtEnd) {
            jitterStep = 0
            return@LaunchedEffect
        }
        var lastRatchet = 0f
        while (isHoldingAtEnd && !triggeredDuringGesture) {
            delay(100)
            if (!isHoldingAtEnd || triggeredDuringGesture) break
            holdSeconds += 0.1f
            jitterStep = (jitterStep + 1) % 4
            if (holdSeconds - lastRatchet >= 0.35f) {
                lastRatchet = holdSeconds
                latestOnRatchet(holdSeconds / 3.0f)
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            if (holdSeconds >= 3.0f) {
                triggeredDuringGesture = true
                isHoldingAtEnd = false
                isDragging = false
                holdSeconds = 0f
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                latestOnTriggered()
                offsetPx.snapTo(0f)
                break
            }
        }
    }

    val jitterOffset = if (isHoldingAtEnd) {
        when (jitterStep) {
            1 -> IntOffset(2, -1)
            2 -> IntOffset(-2, 1)
            3 -> IntOffset(1, 1)
            else -> IntOffset.Zero
        }
    } else IntOffset.Zero

    val thumbWidth = 46.dp
    val thumbPad = 3.dp
    val thumbWidthPx = with(density) { thumbWidth.toPx() }
    val thumbPadPx = with(density) { thumbPad.toPx() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surface)
            .border(
                width = 1.dp,
                color = if (highlighted || isHoldingAtEnd) palette.accent else palette.hairline,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(start = 6.dp, end = 10.dp, top = 4.dp, bottom = 4.dp)
            .semantics { contentDescription = promptText }
            .testTag("oye_latch_slider"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .offset { jitterOffset }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val maxDx = (size.width - thumbWidthPx - thumbPadPx * 2f).coerceAtLeast(1f)
                        isDragging = true
                        triggeredDuringGesture = false
                        holdSeconds = 0f
                        isHoldingAtEnd = false
                        onGrab()
                        val startX = down.position.x
                        val initialOffset = offsetPx.value

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            if (triggeredDuringGesture) continue
                            val dx = (initialOffset + (change.position.x - startX)).coerceIn(0f, maxDx)
                            scope.launch { offsetPx.snapTo(dx) }
                            val ratio = dx / maxDx
                            if (ratio >= 0.92f) {
                                isHoldingAtEnd = true
                            } else if (ratio < 0.85f && isHoldingAtEnd) {
                                isHoldingAtEnd = false
                                holdSeconds = 0f
                            }
                        }

                        if (!triggeredDuringGesture) {
                            val releasedSec = holdSeconds
                            isDragging = false
                            isHoldingAtEnd = false
                            holdSeconds = 0f
                            if (releasedSec > 0.15f && releasedSec < 3.0f) {
                                onEarlyRelease()
                            }
                            scope.launch {
                                offsetPx.animateTo(0f, animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f))
                            }
                        }
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            val maxDx = with(density) { (maxWidth - thumbWidth - thumbPad * 2).toPx().coerceAtLeast(1f) }
            val fillFraction = (offsetPx.value / maxDx).coerceIn(0f, 1f)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(palette.bg)
                    .border(1.dp, palette.hairline, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fillFraction)
                        .background(palette.accentSoft)
                )
                Text(
                    text = promptText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = thumbWidth + 10.dp, end = 12.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset((thumbPadPx + offsetPx.value).roundToInt(), 0) }
                        .width(thumbWidth)
                        .height(26.dp)
                        .clip(CircleShape)
                        .background(palette.accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "OYE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp,
                        color = palette.accentFg
                    )
                }
            }
        }

        Text(
            text = String.format(Locale.US, "%.1fs", holdSeconds.coerceAtMost(3.0f)),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = palette.accent,
            textAlign = TextAlign.End,
            modifier = Modifier.width(38.dp)
        )
    }
}

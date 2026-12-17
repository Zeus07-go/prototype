package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.SeedData
import com.example.data.TtsScope
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.OyePalettes
import com.example.ui.theme.PlusJakartaSansFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrivingModeHud(
    scope: TtsScope,
    onSimulateIncoming: () -> Unit,
    onSpeakReply: () -> Unit,
    onSayStamp: () -> Unit,
    onSayPark: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.elev)
            .drawBehind {
                drawRect(
                    color = palette.accent,
                    topLeft = Offset(0f, size.height - 1.dp.toPx()),
                    size = Size(size.width, 1.dp.toPx())
                )
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                OyeStatusDot(color = palette.accent)
                Text(
                    text = "DRIVING AUTO-TTS · SCOPE: ${scope.hudLabel}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.6.sp,
                    color = palette.text
                )
            }
            Text(
                text = "Test only while parked.",
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 11.sp,
                color = palette.muted
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OyeActionChip(
                label = "Simulate Incoming Message",
                onClick = onSimulateIncoming,
                accented = true,
                tag = "driving_sim_incoming"
            )
            OyeActionChip(label = "Speak Reply (STT)", onClick = onSpeakReply, tag = "driving_stt")
            OyeActionChip(label = "Say \"Stamp\" (✓✓)", onClick = onSayStamp, tag = "driving_stamp")
            OyeActionChip(label = "Say \"Park it\"", onClick = onSayPark, tag = "driving_park")
        }
    }
}

@Composable
fun BlurRibbonItem(
    ribbon: ChatMessage.Ribbon,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val toggleCd = stringResource(R.string.cd_toggle_ribbon)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 620.dp)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .border(1.dp, palette.hairlineStrong, RoundedCornerShape(16.dp))
                .clickable(onClick = onToggle)
                .semantics { contentDescription = toggleCd }
                .testTag("blur_ribbon_${ribbon.id}")
        ) {
            // Soft silhouette bars mimicking stacked folded bubbles
            Column(
                modifier = Modifier
                    .matchParentSize()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .blur(6.dp)
                    .alpha(0.28f),
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(palette.muted)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.End)
                        .fillMaxWidth(0.48f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(palette.muted)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.74f)
                        .height(10.dp)
                        .clip(CircleShape)
                        .background(palette.muted)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${ribbon.count} messages folded · ${if (ribbon.expanded) "Tap to fold" else "Tap to open"}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    color = palette.text,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (ribbon.expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.accent
                )
            }
        }

        // Persistent 2-line summary
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.surface)
                .drawBehind {
                    drawRect(
                        color = palette.accent,
                        topLeft = Offset.Zero,
                        size = Size(2.dp.toPx(), size.height)
                    )
                }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "PERSISTENT SUMMARY",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 9.5.sp,
                letterSpacing = 0.9.sp,
                color = palette.accent
            )
            Text(
                text = ribbon.summary,
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 12.8.sp,
                lineHeight = 19.sp,
                color = palette.text
            )
        }

        // Expanded folded messages
        AnimatedVisibility(visible = ribbon.expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ribbon.folded.forEach { entry ->
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = palette.text, fontWeight = FontWeight.SemiBold)) {
                                append("${entry.author}: ")
                            }
                            withStyle(SpanStyle(color = palette.muted)) {
                                append(entry.text)
                            }
                        },
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MessageRowItem(
    message: ChatMessage,
    contactName: String,
    isSpeaking: Boolean,
    onToggleStamp: (String) -> Unit,
    onReadAloud: (String, String) -> Unit,
    onToggleTranscript: (String) -> Unit,
    onToggleVoicePlay: (String) -> Unit,
    onForward: (String) -> Unit,
    onUnlockParked: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val haptics = LocalHapticFeedback.current

    val isOutgoing = when (message) {
        is ChatMessage.Text -> message.isOutgoing
        is ChatMessage.Voice -> message.isOutgoing
        is ChatMessage.Ribbon -> return
    }
    val author = when (message) {
        is ChatMessage.Text -> message.author
        is ChatMessage.Voice -> message.author
        is ChatMessage.Ribbon -> null
    }
    val time = when (message) {
        is ChatMessage.Text -> message.time
        is ChatMessage.Voice -> message.time
        is ChatMessage.Ribbon -> ""
    }
    val stamped = when (message) {
        is ChatMessage.Text -> message.stamped
        is ChatMessage.Voice -> message.stamped
        is ChatMessage.Ribbon -> false
    }
    val isVoice = message is ChatMessage.Voice
    val isParked = message is ChatMessage.Text && message.parked
    val isOverride = message is ChatMessage.Text && message.override
    val capsuleActive = isSpeaking || (message is ChatMessage.Voice && message.transcriptOpen)

    val pulse = if (isSpeaking) {
        val t = rememberInfiniteTransition(label = "ttsPulse")
        t.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.65f,
            animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
            label = "ttsAlpha"
        ).value
    } else 0f

    val bubbleShape = if (isOutgoing) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 4.dp, bottomStart = 18.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
    }
    val bubbleBg = when {
        isOverride -> palette.accentSoft
        isParked -> palette.surface
        isOutgoing -> palette.bubbleOut
        else -> palette.bubbleIn
    }
    val borderColor = when {
        isSpeaking || isOverride || stamped -> palette.accent
        isParked -> palette.hairlineStrong
        isOutgoing -> palette.hairline
        else -> palette.bubbleInBorder
    }

    val capsule: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(palette.surface)
                .border(1.dp, if (capsuleActive) palette.hairlineStrong else palette.hairline, CircleShape),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(width = 30.dp, height = 30.dp)
                    .clickable {
                        if (message is ChatMessage.Voice) {
                            onToggleTranscript(message.id)
                        } else if (message is ChatMessage.Text) {
                            val speaker = message.author ?: if (message.isOutgoing) "You" else contactName
                            onReadAloud(message.id, "$speaker: ${message.text}")
                        }
                    }
                    .testTag("mc_audio_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isVoice) Icons.AutoMirrored.Rounded.Subject else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(
                        if (isVoice) R.string.cd_toggle_transcript else R.string.cd_read_aloud
                    ),
                    tint = if (capsuleActive) palette.accent else palette.muted,
                    modifier = Modifier.size(15.dp)
                )
            }
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(14.dp)
                    .background(palette.hairline)
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(width = 30.dp, height = 30.dp)
                    .clickable {
                        val payload = when (message) {
                            is ChatMessage.Voice -> message.transcript
                            is ChatMessage.Text -> message.text
                            is ChatMessage.Ribbon -> ""
                        }
                        onForward(payload)
                    }
                    .testTag("mc_fwd_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Forward,
                    contentDescription = stringResource(R.string.cd_forward_message),
                    tint = palette.muted,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }

    val bubbleCol: @Composable () -> Unit = {
        Column(
            modifier = Modifier.widthIn(max = 276.dp),
            horizontalAlignment = if (isOutgoing) Alignment.End else Alignment.Start
        ) {
            if (!author.isNullOrBlank()) {
                Text(
                    text = author.uppercase(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.6.sp,
                    color = palette.muted,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                )
            }

            Box(
                modifier = Modifier
                    .then(
                        if (isSpeaking) {
                            Modifier.border(3.dp, palette.accent.copy(alpha = pulse), bubbleShape)
                        } else Modifier
                    )
                    .clip(bubbleShape)
                    .background(bubbleBg)
                    .then(
                        if (isParked) {
                            Modifier.dashedBorder(color = palette.hairlineStrong, cornerRadius = 16.dp)
                        } else {
                            Modifier.border(1.dp, borderColor, bubbleShape)
                        }
                    )
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleStamp(message.id)
                    }
                    .testTag("bubble_${message.id}")
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                when (message) {
                    is ChatMessage.Text -> {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            if (message.override) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "OYE OVERRIDE · SHIELD BYPASSED",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 8.5.sp,
                                        letterSpacing = 0.8.sp,
                                        color = palette.accent
                                    )
                                }
                            }
                            Text(
                                text = message.text,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.5.sp,
                                lineHeight = 20.5.sp,
                                color = palette.text
                            )
                            if (message.parked) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    HorizontalDivider(color = palette.hairlineStrong)
                                    Text(
                                        text = "SEALED · ${message.parkRule}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 9.sp,
                                        letterSpacing = 0.4.sp,
                                        color = palette.muted
                                    )
                                    Surface(
                                        onClick = { onUnlockParked(message.id) },
                                        shape = CircleShape,
                                        color = palette.accentSoft,
                                        border = BorderStroke(1.dp, palette.accent),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("unlock_park_${message.id}")
                                    ) {
                                        Text(
                                            text = "SIMULATE FREE → UNLOCK",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 8.5.sp,
                                            letterSpacing = 0.5.sp,
                                            color = palette.text,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is ChatMessage.Voice -> {
                        VoiceBubbleContent(
                            voice = message,
                            onPlayToggle = { onToggleVoicePlay(message.id) }
                        )
                    }

                    is ChatMessage.Ribbon -> Unit
                }
            }

            Row(
                modifier = Modifier.padding(top = 4.dp, start = 3.dp, end = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = time,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.4.sp,
                    color = palette.muted
                )
                Text(
                    text = if (stamped) "✓✓ Stamped" else "✓",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = if (stamped) FontWeight.SemiBold else FontWeight.Normal,
                    fontSize = 10.sp,
                    color = if (stamped) palette.accent else palette.muted,
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("tick_${message.id}")
                )
            }
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isOutgoing) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isOutgoing) {
            capsule()
            Spacer(modifier = Modifier.width(6.dp))
            bubbleCol()
        } else {
            bubbleCol()
            Spacer(modifier = Modifier.width(6.dp))
            capsule()
        }
    }
}

@Composable
private fun VoiceBubbleContent(
    voice: ChatMessage.Voice,
    onPlayToggle: () -> Unit
) {
    val palette = LocalOyePalette.current
    val transition = rememberInfiniteTransition(label = "wave")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onPlayToggle,
                shape = CircleShape,
                color = palette.bg,
                border = BorderStroke(1.dp, if (voice.isPlaying) palette.accent else palette.hairlineStrong),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("voice_play_${voice.id}")
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (voice.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play_voice),
                        tint = palette.text,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .height(24.dp)
                    .widthIn(min = 96.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                SeedData.voiceWaveformHeights.forEachIndexed { idx, h ->
                    val scale by transition.animateFloat(
                        initialValue = 0.55f,
                        targetValue = 1.25f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 560, delayMillis = idx * 40),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "bar$idx"
                    )
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(h.dp)
                            .graphicsLayer { scaleY = if (voice.isPlaying) scale else 1f }
                            .clip(CircleShape)
                            .background(if (voice.isPlaying) palette.accent else palette.muted)
                    )
                }
            }

            Text(
                text = voice.duration,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                color = palette.muted
            )
        }

        AnimatedVisibility(visible = voice.transcriptOpen) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HorizontalDivider(color = palette.hairline)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "SAMPLE TRANSCRIPT",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 8.5.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.accent
                )
                Text(
                    text = voice.transcript,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.5.sp,
                    color = palette.text
                )
            }
        }
    }
}

@Composable
fun StudioShelfPanel(
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "EXTRACTED LINKS & PDFS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.muted
                )
                Text(
                    text = "AUTO-LIFTED",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.muted
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SeedData.shelfItems.forEach { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.surface)
                            .border(1.dp, palette.hairline, RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.tag,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.sp,
                            letterSpacing = 0.9.sp,
                            color = palette.accent
                        )
                        Text(
                            text = item.title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = palette.text
                        )
                        Text(
                            text = item.meta,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 12.sp,
                            color = palette.muted
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "STACKED PHOTO CONTACT-SHEET",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.muted
                )
                Text(
                    text = "ZERO GALLERY SPAM",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.9.sp,
                    color = palette.muted
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SeedData.shelfPhotos.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { tile ->
                            val (start, end) = OyePalettes.shelfGradients[tile.index]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(start, end)))
                                    .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                contentAlignment = Alignment.BottomStart
                            ) {
                                Text(
                                    text = tile.label,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 9.5.sp,
                                    color = OyePalettes.sheetLabelLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

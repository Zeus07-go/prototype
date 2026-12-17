package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatMessage
import com.example.data.InboxZone
import com.example.data.OyeMode
import com.example.data.OyeUiState
import com.example.data.StudioTab
import com.example.ui.components.BlurRibbonItem
import com.example.ui.components.DrivingModeHud
import com.example.ui.components.EditorialAvatar
import com.example.ui.components.MessageRowItem
import com.example.ui.components.OyeActionChip
import com.example.ui.components.OyeLatchSlider
import com.example.ui.components.OyeSegmentedSwitch
import com.example.ui.components.StudioShelfPanel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatPane(
    state: OyeUiState,
    showBackButton: Boolean,
    applyBottomNavInset: Boolean,
    onBack: () -> Unit,
    onSelectStudioTab: (StudioTab) -> Unit,
    onSimulateSpamBurst: () -> Unit,
    onCopyGoaInvite: () -> Unit,
    onOpenReceipt: () -> Unit,
    onSimulateDrivingIncoming: () -> Unit,
    onRequestDictation: () -> Unit,
    onDrivingStamp: () -> Unit,
    onDrivingPark: () -> Unit,
    onToggleRibbon: (String) -> Unit,
    onToggleStamp: (String) -> Unit,
    onReadAloud: (String, String) -> Unit,
    onToggleTranscript: (String) -> Unit,
    onToggleVoicePlay: (String) -> Unit,
    onForward: (String) -> Unit,
    onUnlockParked: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onOpenParkSheet: () -> Unit,
    onSendDraft: () -> Unit,
    onLatchGrab: () -> Unit,
    onLatchRatchet: (Float) -> Unit,
    onLatchEarlyRelease: () -> Unit,
    onLatchTriggered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val chat = state.activeChat
    val listState = rememberLazyListState()

    LaunchedEffect(chat.id, chat.messages.size) {
        if (chat.messages.isNotEmpty()) {
            listState.animateScrollToItem(chat.messages.size)
        }
    }

    val subText = if (chat.zone == InboxZone.DIRECT) {
        "MODE: ${(chat.modeLabel ?: "Open").uppercase()} · ZERO SURVEILLANCE"
    } else {
        buildString {
            append((chat.spaceKind ?: "Space").uppercase())
            if (!chat.timer.isNullOrBlank()) {
                append(" · ")
                append(chat.timer.uppercase())
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg)
            .background(
                Brush.radialGradient(
                    0.0f to palette.accentSoft,
                    0.45f to Color.Transparent
                )
            )
    ) {
        // Chat Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = if (showBackButton) 6.dp else 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = palette.text
                        )
                    }
                }
                EditorialAvatar(
                    avatar = chat.avatar,
                    fullColor = true,
                    size = 38.dp,
                    cornerRadius = 11.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chat.name,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.4.sp,
                        color = palette.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (chat.id == "studio" || chat.id == "goa") {
                FlowRow(
                    modifier = Modifier.padding(start = if (showBackButton) 10.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (chat.id == "studio") {
                        OyeSegmentedSwitch(
                            options = listOf(
                                StudioTab.STREAM to "Stream",
                                StudioTab.SHELF to "Shelf"
                            ),
                            selected = state.studioTab,
                            onSelect = onSelectStudioTab,
                            backgroundColor = palette.bg,
                            activeTextColor = palette.text,
                            modifier = Modifier.width(168.dp),
                            tagPrefix = "studio_tab"
                        )
                        OyeActionChip(
                            label = if (state.spamBurstRunning) "Folding burst…" else "Simulate Spam Burst",
                            onClick = onSimulateSpamBurst,
                            accented = true,
                            tag = "spam_burst_button"
                        )
                    } else if (chat.id == "goa") {
                        OyeActionChip(
                            label = "Copy Invite Link",
                            onClick = onCopyGoaInvite,
                            tag = "copy_invite_button"
                        )
                        OyeActionChip(
                            label = "Receipt Card",
                            onClick = onOpenReceipt,
                            accented = true,
                            tag = "receipt_card_button"
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = palette.hairline)

        // Driving Mode Hands-Free HUD
        AnimatedVisibility(visible = state.oyeMode == OyeMode.DRIVING) {
            DrivingModeHud(
                scope = state.ttsScope,
                onSimulateIncoming = onSimulateDrivingIncoming,
                onSpeakReply = onRequestDictation,
                onSayStamp = onDrivingStamp,
                onSayPark = onDrivingPark
            )
        }

        // Message Stream or Shelf Panel
        if (chat.id == "studio" && state.studioTab == StudioTab.SHELF) {
            StudioShelfPanel(modifier = Modifier.weight(1f))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item(key = "date_today") {
                    Text(
                        text = stringResource(R.string.date_today),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp,
                        color = palette.muted,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
                items(chat.messages, key = { it.id }) { msg ->
                    when (msg) {
                        is ChatMessage.Ribbon -> BlurRibbonItem(
                            ribbon = msg,
                            onToggle = { onToggleRibbon(msg.id) }
                        )
                        is ChatMessage.Text, is ChatMessage.Voice -> MessageRowItem(
                            message = msg,
                            contactName = chat.name,
                            isSpeaking = state.speakingMsgId == msg.id,
                            onToggleStamp = onToggleStamp,
                            onReadAloud = onReadAloud,
                            onToggleTranscript = onToggleTranscript,
                            onToggleVoicePlay = onToggleVoicePlay,
                            onForward = onForward,
                            onUnlockParked = onUnlockParked
                        )
                    }
                }
            }
        }

        // 3-Gear Floating Composer + Physical 3.0s OYE Latch
        HorizontalDivider(color = palette.hairline)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.bg)
                .then(if (applyBottomNavInset) Modifier.navigationBarsPadding() else Modifier)
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.surfaceGlass)
                    .border(1.dp, palette.hairlineStrong, RoundedCornerShape(16.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onRequestDictation,
                    shape = CircleShape,
                    color = if (state.isListening) palette.accent else palette.bg,
                    border = BorderStroke(1.dp, if (state.isListening) palette.accent else palette.hairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("dictation_mic_button")
                ) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_dictation),
                            tint = if (state.isListening) palette.accentFg else palette.muted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (state.composerDraft.isEmpty()) {
                        Text(
                            text = stringResource(R.string.composer_placeholder),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp,
                            color = palette.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = state.composerDraft,
                        onValueChange = onDraftChange,
                        textStyle = TextStyle(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 14.sp,
                            color = palette.text
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSendDraft() }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("composer_input")
                    )
                }

                Surface(
                    onClick = onOpenParkSheet,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.bg,
                    border = BorderStroke(1.dp, if (state.showParkSheet) palette.accent else palette.hairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("park_toggle_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_park).uppercase(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        color = palette.muted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                    )
                }

                Surface(
                    onClick = onSendDraft,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.accent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("send_message_button")
                ) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = palette.accentFg,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            val latchPrompt = if (chat.isShieldedContact && !chat.modeLabel.isNullOrBlank()) {
                "${chat.name} is ${chat.modeLabel} · Pull & hold 3.0s for OYE Override"
            } else {
                "Pull & hold 3.0s to fire OYE Override"
            }
            OyeLatchSlider(
                promptText = latchPrompt,
                highlighted = chat.isShieldedContact,
                onGrab = onLatchGrab,
                onRatchet = onLatchRatchet,
                onEarlyRelease = onLatchEarlyRelease,
                onTriggered = onLatchTriggered
            )
        }
    }
}

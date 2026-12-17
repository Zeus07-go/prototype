package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AppSection
import com.example.data.OyeUiState
import com.example.data.SeedData
import com.example.ui.OyeViewModel
import com.example.ui.components.FilmGrainOverlay
import com.example.ui.components.OyeFloatingToast
import com.example.ui.components.OyeSplashOverlay
import com.example.ui.components.OyeTopBar
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.OyePalettes
import com.example.ui.theme.PlusJakartaSansFontFamily

private data class NavDestination(
    val section: AppSection,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val Destinations = listOf(
    NavDestination(AppSection.MESSENGER, R.string.nav_messenger, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messenger"),
    NavDestination(AppSection.MANIFESTO, R.string.nav_manifesto, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_manifesto"),
    NavDestination(AppSection.PALETTES, R.string.nav_palettes, Icons.Rounded.Palette, Icons.Outlined.Palette, "nav_palettes")
)

@Composable
fun OyeApp(
    viewModel: OyeViewModel,
    onRequestDictation: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalOyePalette.current
    val context = LocalContext.current

    fun copyToClipboard(label: String, text: String, toast: String) {
        val ok = runCatching {
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText(label, text))
            true
        }.getOrDefault(false)
        viewModel.showToast(if (ok) toast else "Copy unavailable")
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .background(
                Brush.radialGradient(
                    0.0f to palette.accentSoft.copy(alpha = palette.accentSoft.alpha * 0.7f),
                    0.5f to Color.Transparent
                )
            )
    ) {
        val useRail = maxWidth >= 600.dp
        val isSplitMessenger = maxWidth >= 760.dp
        val showFullLabels = maxWidth >= 560.dp
        val inCompactChat = !isSplitMessenger && state.section == AppSection.MESSENGER && state.isChatOpenCompact

        BackHandler(enabled = state.showSplash) { viewModel.dismissSplash() }
        BackHandler(enabled = !state.showSplash && inCompactChat) { viewModel.closeChatCompact() }
        BackHandler(enabled = !state.showSplash && !inCompactChat && state.section != AppSection.MESSENGER) {
            viewModel.selectSection(AppSection.MESSENGER)
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                OyeTopBar(
                    state = state,
                    showFullLabels = showFullLabels,
                    onReplaySplash = viewModel::replaySplash,
                    onOpenModes = { viewModel.setShowModeSheet(true) },
                    onOpenThemes = { viewModel.setShowThemeSheet(true) },
                    onToggleFx = viewModel::toggleFx
                )
            },
            bottomBar = {
                if (!useRail && !inCompactChat) {
                    OyeBottomBar(
                        current = state.section,
                        onSelect = viewModel::selectSection
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    OyeNavRail(
                        current = state.section,
                        onSelect = viewModel::selectSection
                    )
                    VerticalDivider(color = palette.hairline)
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (state.section) {
                        AppSection.MESSENGER -> MessengerContent(
                            state = state,
                            isSplitView = isSplitMessenger,
                            useRail = useRail,
                            viewModel = viewModel,
                            onRequestDictation = onRequestDictation,
                            onCopyInvite = {
                                viewModel.sound.click(720.0)
                                copyToClipboard(
                                    "OYE Room",
                                    SeedData.GOA_INVITE_LINK,
                                    "Copied local demo room link (not a real invitation)"
                                )
                            }
                        )

                        AppSection.MANIFESTO -> ManifestoScreen(
                            savedEmail = state.savedWaitlistEmail,
                            onOpenMessenger = { viewModel.selectSection(AppSection.MESSENGER) },
                            onReplayIntro = viewModel::replaySplash,
                            onOpenWaitlist = { viewModel.setShowWaitlistDialog(true) }
                        )

                        AppSection.PALETTES -> PalettesScreen(
                            state = state,
                            onSelectColorMode = viewModel::setColorMode,
                            onSelectTheme = viewModel::setTheme,
                            onCopyHex = { hex ->
                                viewModel.sound.click(780.0)
                                copyToClipboard("OYE Hex", hex, "Copied $hex")
                            },
                            onCopyCss = {
                                val activePal = OyePalettes.of(state.themeKey, state.colorMode)
                                val css = activePal.toCssVariables(state.themeKey.displayName, state.colorMode)
                                copyToClipboard("OYE CSS", css, "Copied ${state.themeKey.displayName} CSS Variables")
                            }
                        )
                    }
                }
            }
        }

        OyeModalHost(
            state = state,
            viewModel = viewModel,
            onCopyReceipt = {
                viewModel.sound.click(760.0)
                copyToClipboard("OYE Receipt", SeedData.RECEIPT_COPY_TEXT, "Copied Receipt Card Summary")
            }
        )

        OyeFloatingToast(
            toast = state.toast,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = if (!useRail && !inCompactChat) 88.dp else 20.dp)
        )

        FilmGrainOverlay(enabled = state.grainEnabled)

        OyeSplashOverlay(
            visible = state.showSplash,
            runId = state.splashRunId,
            themeKey = state.themeKey,
            onFinish = viewModel::dismissSplash
        )
    }
}

@Composable
private fun OyeBottomBar(
    current: AppSection,
    onSelect: (AppSection) -> Unit
) {
    val palette = LocalOyePalette.current
    Column {
        HorizontalDivider(color = palette.hairline)
        NavigationBar(
            containerColor = palette.surface,
            contentColor = palette.text,
            windowInsets = WindowInsets.navigationBars
        ) {
            Destinations.forEach { dest ->
                val selected = current == dest.section
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(dest.section) },
                    icon = {
                        Icon(
                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                            contentDescription = stringResource(dest.labelRes)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(dest.labelRes),
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = palette.accent,
                        selectedTextColor = palette.accent,
                        indicatorColor = palette.accentSoft,
                        unselectedIconColor = palette.muted,
                        unselectedTextColor = palette.muted
                    ),
                    modifier = Modifier.testTag(dest.tag)
                )
            }
        }
    }
}

@Composable
private fun OyeNavRail(
    current: AppSection,
    onSelect: (AppSection) -> Unit
) {
    val palette = LocalOyePalette.current
    NavigationRail(
        containerColor = palette.surface,
        contentColor = palette.text,
        modifier = Modifier.fillMaxHeight()
    ) {
        Spacer(modifier = Modifier.weight(0.15f))
        Destinations.forEach { dest ->
            val selected = current == dest.section
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest.section) },
                icon = {
                    Icon(
                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                        contentDescription = stringResource(dest.labelRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(dest.labelRes),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = palette.accent,
                    selectedTextColor = palette.accent,
                    indicatorColor = palette.accentSoft,
                    unselectedIconColor = palette.muted,
                    unselectedTextColor = palette.muted
                ),
                modifier = Modifier.testTag(dest.tag)
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun OyeModalHost(
    state: OyeUiState,
    viewModel: OyeViewModel,
    onCopyReceipt: () -> Unit
) {
    if (state.showModeSheet) {
        OyeModesSheet(
            state = state,
            onDismiss = { viewModel.setShowModeSheet(false) },
            onSelectMode = viewModel::setOyeMode,
            onCustomLabelChange = viewModel::setCustomModeLabel,
            onSelectScope = viewModel::setTtsScope,
            onToggleBtAuto = viewModel::toggleBtAuto,
            onToggleSmartFilter = viewModel::toggleSmartFilter
        )
    }
    if (state.showThemeSheet) {
        OyeThemesSheet(
            state = state,
            onDismiss = { viewModel.setShowThemeSheet(false) },
            onSelectColorMode = viewModel::setColorMode,
            onSelectTheme = viewModel::setTheme,
            onToggleGrain = viewModel::toggleGrain
        )
    }
    if (state.showParkSheet) {
        ParkQuietDropSheet(
            onDismiss = { viewModel.setShowParkSheet(false) },
            onPickRule = viewModel::parkDraft
        )
    }
    state.forwardPayload?.let { payload ->
        ForwardMessageSheet(
            payload = payload,
            targets = state.chats.filter { !it.dormant },
            selectedTargetId = state.forwardTargetId,
            onDismiss = viewModel::closeForward,
            onSelectTarget = viewModel::selectForwardTarget,
            onParkForward = { viewModel.confirmForward(parked = true) },
            onForwardNow = { viewModel.confirmForward(parked = false) }
        )
    }
    if (state.showReceiptDialog) {
        ReceiptCardDialog(
            onDismiss = { viewModel.setShowReceiptDialog(false) },
            onCopySummary = onCopyReceipt
        )
    }
    if (state.showWaitlistDialog) {
        EarlyAccessDialog(
            initialEmail = state.savedWaitlistEmail,
            onDismiss = { viewModel.setShowWaitlistDialog(false) },
            onSubmit = viewModel::saveWaitlistEmail
        )
    }
}

@Composable
private fun MessengerContent(
    state: OyeUiState,
    isSplitView: Boolean,
    useRail: Boolean,
    viewModel: OyeViewModel,
    onRequestDictation: () -> Unit,
    onCopyInvite: () -> Unit
) {
    val palette = LocalOyePalette.current
    val renderChat: @Composable (Modifier, Boolean, Boolean) -> Unit = { mod, showBack, bottomInset ->
        ChatPane(
            state = state,
            showBackButton = showBack,
            applyBottomNavInset = bottomInset,
            onBack = viewModel::closeChatCompact,
            onSelectStudioTab = viewModel::setStudioTab,
            onSimulateSpamBurst = viewModel::simulateSpamBurst,
            onCopyGoaInvite = onCopyInvite,
            onOpenReceipt = { viewModel.setShowReceiptDialog(true) },
            onSimulateDrivingIncoming = viewModel::simulateDrivingIncoming,
            onRequestDictation = onRequestDictation,
            onDrivingStamp = viewModel::drivingStampLatest,
            onDrivingPark = viewModel::drivingParkReply,
            onToggleRibbon = viewModel::toggleRibbon,
            onToggleStamp = viewModel::toggleStamp,
            onReadAloud = viewModel::toggleReadAloud,
            onToggleTranscript = viewModel::toggleTranscript,
            onToggleVoicePlay = viewModel::toggleVoicePlayback,
            onForward = viewModel::openForward,
            onUnlockParked = viewModel::unlockParkedMessage,
            onDraftChange = viewModel::updateDraft,
            onOpenParkSheet = { viewModel.setShowParkSheet(true) },
            onSendDraft = viewModel::sendDraft,
            onLatchGrab = { viewModel.sound.click(380.0) },
            onLatchRatchet = { p -> viewModel.sound.ratchet(p) },
            onLatchEarlyRelease = {
                viewModel.sound.click(220.0, 0.05, 0.1)
                viewModel.showToast("Hold 3.0s to confirm real urgency")
            },
            onLatchTriggered = viewModel::fireOyeOverride,
            modifier = mod
        )
    }

    if (isSplitView) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, palette.hairlineStrong, RoundedCornerShape(20.dp))
        ) {
            LoungePane(
                state = state,
                isSplitView = true,
                onSelectZone = viewModel::setZone,
                onToggleCatchUp = viewModel::toggleCatchUp,
                onOpenChat = viewModel::openChat,
                onToggleVault = viewModel::toggleVault,
                modifier = Modifier.width(305.dp)
            )
            VerticalDivider(color = palette.hairline)
            renderChat(Modifier.weight(1f), false, false)
        }
    } else if (state.isChatOpenCompact) {
        renderChat(Modifier.fillMaxSize(), true, !useRail)
    } else {
        LoungePane(
            state = state,
            isSplitView = false,
            onSelectZone = viewModel::setZone,
            onToggleCatchUp = viewModel::toggleCatchUp,
            onOpenChat = viewModel::openChat,
            onToggleVault = viewModel::toggleVault,
            modifier = Modifier.fillMaxSize()
        )
    }
}

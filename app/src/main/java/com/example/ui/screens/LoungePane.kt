package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatThread
import com.example.data.InboxZone
import com.example.data.OyeMode
import com.example.data.OyeUiState
import com.example.ui.components.EditorialAvatar
import com.example.ui.components.OyeDensityDots
import com.example.ui.components.OyeSegmentedSwitch
import com.example.ui.components.OyeStatusDot
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun LoungePane(
    state: OyeUiState,
    isSplitView: Boolean,
    onSelectZone: (InboxZone) -> Unit,
    onToggleCatchUp: () -> Unit,
    onOpenChat: (String) -> Unit,
    onToggleVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val activeItems = state.chats.filter { it.zone == state.zone && !it.dormant }
    val dormantItems = state.chats.filter { it.zone == InboxZone.SPACES && it.dormant }
    val isDeepWork = state.oyeMode == OyeMode.DEEP_WORK

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (isSplitView) palette.surface else palette.bg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = stringResource(R.string.lounge_title),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 27.sp,
                    letterSpacing = (-0.8).sp,
                    color = palette.text
                )
                Text(
                    text = stringResource(R.string.local_demo_badge),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 0.6.sp,
                    color = palette.muted,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            OyeSegmentedSwitch(
                options = listOf(
                    InboxZone.DIRECT to stringResource(R.string.zone_direct),
                    InboxZone.SPACES to stringResource(R.string.zone_spaces)
                ),
                selected = state.zone,
                onSelect = onSelectZone,
                backgroundColor = if (isSplitView) palette.bg else palette.surface,
                activeTextColor = palette.accent,
                tagPrefix = "zone_tab"
            )
        }

        // Collapsible Catch-Up Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(palette.elev)
                .border(1.dp, palette.hairlineStrong, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clickable(onClick = onToggleCatchUp)
                    .testTag("catchup_strip_toggle")
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OyeStatusDot(color = palette.accent, size = 6.dp)
                    Text(
                        text = stringResource(R.string.catchup_header),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = palette.text
                    )
                }
                Icon(
                    imageVector = if (state.catchUpExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = palette.muted
                )
            }

            AnimatedVisibility(visible = state.catchUpExpanded) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(color = palette.hairline)
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CatchUpLine(
                            lead = "Studio Crew: ",
                            body = "300 movie-plan texts folded into a 2-line summary.",
                            onClick = { onOpenChat("studio") }
                        )
                        CatchUpLine(
                            lead = "Meera: ",
                            body = "1 Quiet Drop parked until Deep Work ends.",
                            onClick = { onOpenChat("meera") }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chat List (zero horizontal dividers — whitespace only)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(activeItems, key = { it.id }) { chat ->
                InboxRow(
                    chat = chat,
                    isActive = isSplitView && chat.id == state.activeChatId,
                    dimmed = isDeepWork && !(isSplitView && chat.id == state.activeChatId),
                    onClick = { onOpenChat(chat.id) }
                )
            }

            if (state.zone == InboxZone.SPACES && dormantItems.isNotEmpty()) {
                item(key = "dormant_vault_header") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                                .clickable(onClick = onToggleVault)
                                .testTag("dormant_vault_toggle")
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DORMANT VAULT (14D+ QUIET · ${dormantItems.size})",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.7.sp,
                                color = palette.muted
                            )
                            Icon(
                                imageVector = if (state.vaultOpen) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = palette.muted
                            )
                        }
                    }
                }
                if (state.vaultOpen) {
                    items(dormantItems, key = { it.id }) { chat ->
                        InboxRow(
                            chat = chat,
                            isActive = isSplitView && chat.id == state.activeChatId,
                            dimmed = isDeepWork && !(isSplitView && chat.id == state.activeChatId),
                            onClick = { onOpenChat(chat.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CatchUpLine(
    lead: String,
    body: String,
    onClick: () -> Unit
) {
    val palette = LocalOyePalette.current
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = palette.text, fontWeight = FontWeight.SemiBold)) {
                append(lead)
            }
            withStyle(SpanStyle(color = palette.muted)) {
                append(body)
            }
        },
        fontFamily = PlusJakartaSansFontFamily,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    )
}

@Composable
private fun InboxRow(
    chat: ChatThread,
    isActive: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalOyePalette.current
    val rowAlpha by animateFloatAsState(
        targetValue = if (dimmed) 0.56f else 1f,
        animationSpec = tween(260),
        label = "rowAlpha"
    )
    val accentColor = palette.accent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(rowAlpha)
            .defaultMinSize(minHeight = 72.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (isActive) palette.accentSoft else androidx.compose.ui.graphics.Color.Transparent)
            .drawBehind {
                if (isActive) {
                    drawRect(
                        color = accentColor,
                        topLeft = Offset.Zero,
                        size = Size(2.dp.toPx(), size.height)
                    )
                }
            }
            .clickable(onClick = onClick)
            .testTag("chat_row_${chat.id}")
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EditorialAvatar(
            avatar = chat.avatar,
            fullColor = isActive,
            size = 44.dp,
            cornerRadius = 13.dp
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = chat.name,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.5.sp,
                        color = palette.text,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    val badge = chat.modeLabel ?: chat.timer
                    if (badge != null) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.hairline, CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badge.uppercase(),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 8.5.sp,
                                letterSpacing = 0.4.sp,
                                color = palette.muted,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (chat.lastTime.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = chat.lastTime,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.4.sp,
                        color = palette.muted
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chat.lastPreview,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    color = palette.muted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (chat.density > 0) {
                    Spacer(modifier = Modifier.width(10.dp))
                    OyeDensityDots(count = chat.density)
                }
            }
        }
    }
}

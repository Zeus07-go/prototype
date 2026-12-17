package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AtmosphereKey
import com.example.data.ChatThread
import com.example.data.ColorMode
import com.example.data.OyeMode
import com.example.data.OyeUiState
import com.example.data.SeedData
import com.example.data.TtsScope
import com.example.ui.components.OyeSegmentedSwitch
import com.example.ui.components.OyeStatusDot
import com.example.ui.components.dashedBorder
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.OyePalettes
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OyeModesSheet(
    state: OyeUiState,
    onDismiss: () -> Unit,
    onSelectMode: (OyeMode) -> Unit,
    onCustomLabelChange: (String) -> Unit,
    onSelectScope: (TtsScope) -> Unit,
    onToggleBtAuto: () -> Unit,
    onToggleSmartFilter: () -> Unit
) {
    val palette = LocalOyePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetEyebrowRow("OYE MODES", "ZERO SURVEILLANCE")

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OyeMode.entries.forEach { mode ->
                    val selected = state.oyeMode == mode
                    val title = if (mode == OyeMode.CUSTOM) {
                        state.customModeLabel.trim().ifEmpty { "Custom" }
                    } else mode.title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.accentSoft else palette.bg)
                            .border(
                                1.dp,
                                if (selected) palette.accent else palette.hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectMode(mode) }
                            .testTag("mode_option_${mode.id}")
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = title,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = palette.text
                            )
                            Text(
                                text = mode.subtitle,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 9.5.sp,
                                color = palette.muted
                            )
                        }
                        if (selected) {
                            OyeStatusDot(color = palette.accent, size = 8.dp)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = state.customModeLabel,
                onValueChange = onCustomLabelChange,
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Custom label (e.g., At Gym)",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 13.sp
                    )
                },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.hairlineStrong,
                    focusedContainerColor = palette.bg,
                    unfocusedContainerColor = palette.bg,
                    focusedTextColor = palette.text,
                    unfocusedTextColor = palette.text,
                    cursorColor = palette.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_mode_input")
            )

            HorizontalDivider(color = palette.hairline)
            SheetEyebrowRow("DRIVING AUTO-TTS RULES", "DEMO RULES")

            OyeSegmentedSwitch(
                options = TtsScope.entries.map { it to it.shortLabel },
                selected = state.ttsScope,
                onSelect = onSelectScope,
                backgroundColor = palette.bg,
                tagPrefix = "tts_scope"
            )

            SheetToggleRow(
                label = "Simulate Car / Bluetooth Auto",
                checked = state.btAuto,
                onCheckedChange = { onToggleBtAuto() },
                tag = "bt_auto_switch"
            )
            SheetToggleRow(
                label = "Smart Filter (Skip OTPs/Links)",
                checked = state.smartFilter,
                onCheckedChange = { onToggleSmartFilter() },
                tag = "smart_filter_switch"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OyeThemesSheet(
    state: OyeUiState,
    onDismiss: () -> Unit,
    onSelectColorMode: (ColorMode) -> Unit,
    onSelectTheme: (AtmosphereKey) -> Unit,
    onToggleGrain: () -> Unit
) {
    val palette = LocalOyePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SheetEyebrowRow("6 ATMOSPHERES", state.colorMode.label.uppercase())

            OyeSegmentedSwitch(
                options = listOf(
                    ColorMode.DARK to stringResource(R.string.mode_night),
                    ColorMode.LIGHT to stringResource(R.string.mode_day)
                ),
                selected = state.colorMode,
                onSelect = onSelectColorMode,
                backgroundColor = palette.bg,
                tagPrefix = "sheet_colormode"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AtmosphereKey.entries.forEach { key ->
                    val preview = OyePalettes.of(key, state.colorMode)
                    val selected = state.themeKey == key
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.accentSoft else palette.bg)
                            .border(
                                1.dp,
                                if (selected) palette.accent else palette.hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTheme(key) }
                            .testTag("sheet_theme_${key.id}")
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(preview.accent)
                            )
                            Text(
                                text = key.displayName,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = palette.text
                            )
                        }
                        Text(
                            text = preview.bgHex,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = palette.muted
                        )
                    }
                }
            }

            HorizontalDivider(color = palette.hairline)
            SheetToggleRow(
                label = "2% Analog Film Grain",
                checked = state.grainEnabled,
                onCheckedChange = { onToggleGrain() },
                tag = "film_grain_switch"
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParkQuietDropSheet(
    onDismiss: () -> Unit,
    onPickRule: (String) -> Unit
) {
    val palette = LocalOyePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SheetEyebrowRow(
                stringResource(R.string.park_sheet_title).uppercase(),
                stringResource(R.string.park_sheet_badge).uppercase()
            )
            SeedData.parkOptions.forEachIndexed { idx, opt ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.bg)
                        .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                        .clickable { onPickRule(opt.rule) }
                        .testTag("park_option_$idx")
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = opt.title,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = palette.text
                    )
                    Text(
                        text = opt.subtitle,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.5.sp,
                        color = palette.muted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardMessageSheet(
    payload: String,
    targets: List<ChatThread>,
    selectedTargetId: String,
    onDismiss: () -> Unit,
    onSelectTarget: (String) -> Unit,
    onParkForward: () -> Unit,
    onForwardNow: () -> Unit
) {
    val palette = LocalOyePalette.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.text
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = stringResource(R.string.forward_title),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 19.sp,
                color = palette.text
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.bg)
                    .border(1.dp, palette.hairline, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = payload,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = palette.muted,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                targets.forEach { target ->
                    val selected = target.id == selectedTargetId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) palette.accentSoft else palette.bg)
                            .border(
                                1.dp,
                                if (selected) palette.accent else palette.hairline,
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTarget(target.id) }
                            .testTag("fwd_target_${target.id}")
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = target.name,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = palette.text
                        )
                        Text(
                            text = target.zone.name,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 9.5.sp,
                            color = palette.muted
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onParkForward,
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, palette.hairlineStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.text),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("forward_park_button")
                ) {
                    Text(
                        text = stringResource(R.string.forward_park),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onForwardNow,
                    shape = RoundedCornerShape(11.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.accentFg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("forward_now_button")
                ) {
                    Text(
                        text = stringResource(R.string.forward_now),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptCardDialog(
    onDismiss: () -> Unit,
    onCopySummary: () -> Unit
) {
    val palette = LocalOyePalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surface)
                .border(1.dp, palette.hairlineStrong, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.receipt_title),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 19.sp,
                    color = palette.text,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("receipt_close_button")) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.muted
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(palette.bg)
                    .dashedBorder(color = palette.hairlineStrong, cornerRadius = 16.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SheetEyebrowRow("GOA WEEKEND · FINITE ROOM", "14H 22M LEFT")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeedData.receiptPhotos.forEach { tile ->
                        val (start, end) = OyePalettes.receiptGradients[tile.index]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(listOf(start, end)))
                                .padding(7.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Text(
                                text = tile.label,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 8.5.sp,
                                color = OyePalettes.sheetLabelLight
                            )
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Final Decisions:",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = palette.text
                    )
                    Text(
                        text = "• Check-out Sunday 11:00 AM · Cab booked for 11:30 AM\n• Split settled: ₹4,250 per person (Sahil paid villa)",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = palette.muted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Pinned Links: Villa Pin · Flight Boarding PDFs",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = palette.text
                    )
                }
            }

            Button(
                onClick = onCopySummary,
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.accentFg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("copy_receipt_button")
            ) {
                Text(
                    text = stringResource(R.string.receipt_copy),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun EarlyAccessDialog(
    initialEmail: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Boolean
) {
    val palette = LocalOyePalette.current
    var email by remember { mutableStateOf(initialEmail) }
    var status by remember { mutableStateOf<String?>(null) }
    val savedMsg = stringResource(R.string.waitlist_saved)
    val invalidMsg = stringResource(R.string.waitlist_invalid)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface)
                .border(1.dp, palette.hairlineStrong, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.waitlist_eyebrow),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp,
                    color = palette.accent
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.muted
                    )
                }
            }
            Text(
                text = stringResource(R.string.waitlist_title),
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = palette.text
            )
            Text(
                text = stringResource(R.string.waitlist_body),
                fontFamily = PlusJakartaSansFontFamily,
                fontSize = 13.5.sp,
                lineHeight = 20.sp,
                color = palette.muted
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; status = null },
                singleLine = true,
                label = { Text(stringResource(R.string.waitlist_label)) },
                placeholder = { Text(stringResource(R.string.waitlist_placeholder)) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    status = if (onSubmit(email)) savedMsg else invalidMsg
                }),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.hairlineStrong,
                    focusedContainerColor = palette.bg,
                    unfocusedContainerColor = palette.bg,
                    focusedTextColor = palette.text,
                    unfocusedTextColor = palette.text,
                    cursorColor = palette.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("waitlist_email_input")
            )
            Button(
                onClick = { status = if (onSubmit(email)) savedMsg else invalidMsg },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.accentFg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("waitlist_submit_button")
            ) {
                Text(
                    text = stringResource(R.string.waitlist_submit),
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            }
            status?.let {
                Text(
                    text = it,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 13.sp,
                    color = palette.accent
                )
            }
        }
    }
}

@Composable
private fun SheetEyebrowRow(left: String, right: String) {
    val palette = LocalOyePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = left,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 0.9.sp,
            color = palette.muted
        )
        Text(
            text = right,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 0.9.sp,
            color = palette.muted
        )
    }
}

@Composable
private fun SheetToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val palette = LocalOyePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 13.sp,
            color = palette.text,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.accentFg,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.muted,
                uncheckedTrackColor = palette.bg,
                uncheckedBorderColor = palette.hairlineStrong
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}

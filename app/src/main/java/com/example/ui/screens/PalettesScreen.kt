package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AtmosphereKey
import com.example.data.ColorMode
import com.example.data.OyeUiState
import com.example.ui.components.OyeActionChip
import com.example.ui.components.OyeSegmentedSwitch
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.OyePalettes
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PalettesScreen(
    state: OyeUiState,
    onSelectColorMode: (ColorMode) -> Unit,
    onSelectTheme: (AtmosphereKey) -> Unit,
    onCopyHex: (String) -> Unit,
    onCopyCss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Studio header
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "LIVE BRAND STUDIO",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.accent
                )
                Text(
                    text = "6 Switchable Atmospheres",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    letterSpacing = (-0.7).sp,
                    color = palette.text
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OyeSegmentedSwitch(
                        options = listOf(
                            ColorMode.DARK to stringResource(R.string.mode_night),
                            ColorMode.LIGHT to stringResource(R.string.mode_day)
                        ),
                        selected = state.colorMode,
                        onSelect = onSelectColorMode,
                        backgroundColor = palette.surface,
                        modifier = Modifier.width(168.dp),
                        tagPrefix = "studio_colormode"
                    )
                    Button(
                        onClick = onCopyCss,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.accentFg
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("copy_theme_css_button")
                    ) {
                        Text(
                            text = "Copy Active Theme CSS Variables",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        // 6 Palette Cards
        item {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp)
            ) {
                val cols = when {
                    maxWidth >= 820.dp -> 3
                    maxWidth >= 520.dp -> 2
                    else -> 1
                }
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AtmosphereKey.entries.chunked(cols).forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowKeys.forEach { key ->
                                val preview = OyePalettes.of(key, state.colorMode)
                                val isActive = key == state.themeKey
                                PaletteCard(
                                    key = key,
                                    swatches = preview.studioSwatches,
                                    isActive = isActive,
                                    onApply = { onSelectTheme(key) },
                                    onCopyHex = onCopyHex,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowKeys.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Typography Specimens
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "TYPOGRAPHY SYSTEM",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.accent
                )
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val cols = if (maxWidth >= 780.dp) 3 else 1
                    val cards: List<@Composable (Modifier) -> Unit> = listOf(
                        { mod ->
                            SpecimenCard(
                                label = "DISPLAY & CONTACTS",
                                sample = {
                                    Text(
                                        text = "Space Grotesk",
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        letterSpacing = (-0.5).sp,
                                        color = palette.text
                                    )
                                },
                                caption = "Aa Bb Cc Dd Ee Ff 0123456789",
                                monoCaption = false,
                                modifier = mod
                            )
                        },
                        { mod ->
                            SpecimenCard(
                                label = "MESSAGES & UI BODY",
                                sample = {
                                    Text(
                                        text = "Plus Jakarta Sans",
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 23.sp,
                                        color = palette.text
                                    )
                                },
                                caption = "Warm, legible everyday conversation rhythm.",
                                monoCaption = false,
                                modifier = mod
                            )
                        },
                        { mod ->
                            SpecimenCard(
                                label = "TIMESTAMPS & METADATA",
                                sample = {
                                    Text(
                                        text = "JETBRAINS MONO",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 18.sp,
                                        color = palette.text
                                    )
                                },
                                caption = "18:42 · DELIVERED · 14H 22M LEFT",
                                monoCaption = true,
                                modifier = mod
                            )
                        }
                    )
                    if (cols == 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            cards.forEach { it(Modifier.weight(1f)) }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            cards.forEach { it(Modifier.fillMaxWidth()) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteCard(
    key: AtmosphereKey,
    swatches: List<Pair<Color, String>>,
    isActive: Boolean,
    onApply: () -> Unit,
    onCopyHex: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, if (isActive) palette.accent else palette.hairline, RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = key.displayName,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 17.sp,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            OyeActionChip(
                label = if (isActive) "Active" else "Apply",
                onClick = onApply,
                accented = isActive,
                tag = "apply_palette_${key.id}"
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            swatches.forEach { (color, hex) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onCopyHex(hex) }
                        .padding(bottom = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(color)
                            .border(1.dp, palette.hairlineStrong, RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = hex,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 8.sp,
                        color = palette.muted,
                        maxLines = 1,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecimenCard(
    label: String,
    sample: @Composable () -> Unit,
    caption: String,
    monoCaption: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.5.sp,
            letterSpacing = 0.9.sp,
            color = palette.muted
        )
        sample()
        Text(
            text = caption,
            fontFamily = if (monoCaption) JetBrainsMonoFontFamily else PlusJakartaSansFontFamily,
            fontSize = if (monoCaption) 11.sp else 12.5.sp,
            color = palette.muted
        )
    }
}

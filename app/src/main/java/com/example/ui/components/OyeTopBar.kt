package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OyeUiState
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun OyeTopBar(
    state: OyeUiState,
    showFullLabels: Boolean,
    onReplaySplash: () -> Unit,
    onOpenModes: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleFx: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current
    val logoCd = stringResource(R.string.cd_oye_logo)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onReplaySplash)
                    .semantics { contentDescription = logoCd }
                    .testTag("replay_splash_button")
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                OyeLockup(
                    emblemHeight = 32.dp,
                    themeKey = state.themeKey,
                    animateFlow = true
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onOpenModes,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.bg,
                    border = BorderStroke(1.dp, palette.accent),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mode_pill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        OyeStatusDot(
                            color = if (state.isCurrentModeMuted) palette.muted else palette.accent,
                            size = 6.5.dp
                        )
                        Text(
                            text = if (showFullLabels) {
                                stringResource(R.string.mode_prefix, state.activeModeLabel)
                            } else {
                                state.activeModeLabel
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = palette.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = if (showFullLabels) 140.dp else 72.dp)
                        )
                    }
                }

                Surface(
                    onClick = onOpenThemes,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.bg,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("theme_pill_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        OyeStatusDot(color = palette.accent, size = 7.dp)
                        Text(
                            text = if (showFullLabels) {
                                state.themeKey.displayName
                            } else {
                                stringResource(R.string.theme_label_short)
                            },
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = palette.text,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    onClick = onToggleFx,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.bg,
                    border = BorderStroke(1.dp, palette.hairline),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("audio_fx_button")
                ) {
                    Text(
                        text = stringResource(if (state.fxEnabled) R.string.fx_on else R.string.fx_off),
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = palette.text,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = palette.hairline)
    }
}

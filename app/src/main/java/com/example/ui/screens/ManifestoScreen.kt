package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SeedData
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalOyePalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ManifestoScreen(
    savedEmail: String,
    onOpenMessenger: () -> Unit,
    onReplayIntro: () -> Unit,
    onOpenWaitlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalOyePalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.bg),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero block
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.hairline, RoundedCornerShape(22.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "OYE · BRAND MANIFESTO & COMPARISON",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.accent
                )
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = palette.text)) { append("Your attention.\n") }
                        withStyle(SpanStyle(color = palette.accent)) { append("Your rules.") }
                    },
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    lineHeight = 40.sp,
                    letterSpacing = (-1.1).sp
                )
                Text(
                    text = "Our interactive concept flips messaging from a sender-first, forever-hoarded notification feed into a receiver-first, self-cleaning late-night lounge. No Status, no Channels, no Communities, no red unread counters, and zero surveillance tags.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                    color = palette.muted
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.bg)
                        .border(1.dp, palette.hairlineStrong, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Interactive concept: all conversations, delivery, schedules, locations, receipts and rooms are simulated locally. No real accounts, encryption, AI summaries or network messaging are connected.",
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = palette.muted
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenMessenger,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.accentFg
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("manifesto_open_messenger")
                    ) {
                        Text(
                            text = "Open OYE Messenger",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onReplayIntro,
                        shape = RoundedCornerShape(11.dp),
                        border = BorderStroke(1.dp, palette.hairlineStrong),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.text),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("manifesto_replay_intro")
                    ) {
                        Text(
                            text = "Replay OYE Introduction",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Comparison Table
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                    .horizontalScroll(rememberScrollState())
            ) {
                Column(modifier = Modifier.width(660.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        TableHead("DIMENSION", Modifier.weight(0.95f))
                        TableHead("CONVENTIONAL MESSAGING", Modifier.weight(1.35f))
                        TableHead("OYE", Modifier.weight(1.45f))
                    }
                    HorizontalDivider(color = palette.hairline)
                    SeedData.auditRows.forEachIndexed { idx, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = row.dimension,
                                fontFamily = SpaceGroteskFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = palette.text,
                                modifier = Modifier
                                    .weight(0.95f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = row.conventional,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = palette.muted,
                                modifier = Modifier
                                    .weight(1.35f)
                                    .padding(end = 12.dp)
                            )
                            Text(
                                text = row.oye,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = palette.text,
                                modifier = Modifier.weight(1.45f)
                            )
                        }
                        if (idx < SeedData.auditRows.lastIndex) {
                            HorizontalDivider(color = palette.hairline)
                        }
                    }
                }
            }
        }

        // 6 Architecture Cards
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
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SeedData.architectureCards.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowItems.forEach { card ->
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(palette.surface)
                                        .border(1.dp, palette.hairline, RoundedCornerShape(18.dp))
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = card.title,
                                        fontFamily = SpaceGroteskFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 18.sp,
                                        color = palette.text
                                    )
                                    Text(
                                        text = card.description,
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontSize = 13.5.sp,
                                        lineHeight = 21.sp,
                                        color = palette.muted
                                    )
                                }
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Privacy by Design & Local-Only Early Access CTA (preserved from landing page)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 1020.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.hairline, RoundedCornerShape(20.dp))
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "PRIVACY BY DESIGN",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = palette.accent
                )
                Text(
                    text = "Consent over surveillance.",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = (-0.6).sp,
                    color = palette.text
                )
                Text(
                    text = "OYE is being designed around deliberate acknowledgements, receiver-controlled interruptions and local processing where possible — without status feeds or forced read receipts.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = palette.muted
                )
                Text(
                    text = "OYE is a concept in development. Encryption, on-device intelligence and delivery guarantees will be validated before launch.",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp,
                    color = palette.muted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onOpenWaitlist,
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.accentFg
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("get_early_access_button")
                    ) {
                        Text(
                            text = "Get early access",
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                    if (savedEmail.isNotBlank()) {
                        Text(
                            text = "Saved locally: $savedEmail",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = palette.muted,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TableHead(label: String, modifier: Modifier) {
    val palette = LocalOyePalette.current
    Text(
        text = label,
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 10.sp,
        letterSpacing = 0.9.sp,
        color = palette.muted,
        modifier = modifier.padding(end = 12.dp)
    )
}

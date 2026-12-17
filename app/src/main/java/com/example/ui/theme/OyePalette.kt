package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.AtmosphereKey
import com.example.data.ColorMode

@Immutable
data class OyePalette(
    val bg: Color,
    val surface: Color,
    val elev: Color,
    val bubbleIn: Color,
    val bubbleOut: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentFg: Color,
    val isDark: Boolean,
    val bgHex: String,
    val surfaceHex: String,
    val bubbleOutHex: String,
    val textHex: String,
    val mutedHex: String,
    val accentHex: String
) {
    val hairline: Color get() = text.copy(alpha = if (isDark) 0.08f else 0.10f)
    val hairlineStrong: Color get() = text.copy(alpha = if (isDark) 0.16f else 0.18f)
    val bubbleInBorder: Color get() = text.copy(alpha = if (isDark) 0.08f else 0.10f)
    val accentSoft: Color get() = accent.copy(alpha = if (isDark) 0.16f else 0.14f)
    val surfaceGlass: Color get() = surface.copy(alpha = 0.88f)
    val hover: Color get() = text.copy(alpha = 0.045f)
    val active: Color get() = text.copy(alpha = 0.08f)

    val studioSwatches: List<Pair<Color, String>>
        get() = listOf(
            bg to bgHex,
            surface to surfaceHex,
            bubbleOut to bubbleOutHex,
            text to textHex,
            accent to accentHex
        )

    fun toCssVariables(name: String, colorMode: ColorMode): String = buildString {
        appendLine("/* OYE — $name (${colorMode.id}) */")
        appendLine(":root {")
        appendLine("  --bg: $bgHex;")
        appendLine("  --surface: $surfaceHex;")
        appendLine("  --bubble-out: $bubbleOutHex;")
        appendLine("  --text: $textHex;")
        appendLine("  --muted: $mutedHex;")
        appendLine("  --accent: $accentHex;")
        append("}")
    }

    fun toColorScheme(): ColorScheme = if (isDark) {
        darkColorScheme(
            primary = accent,
            onPrimary = accentFg,
            primaryContainer = accentSoft,
            onPrimaryContainer = text,
            secondary = muted,
            onSecondary = bg,
            secondaryContainer = elev,
            onSecondaryContainer = text,
            background = bg,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = elev,
            onSurfaceVariant = muted,
            outline = hairlineStrong,
            outlineVariant = hairline,
            surfaceContainerLowest = bg,
            surfaceContainerLow = surface,
            surfaceContainer = surface,
            surfaceContainerHigh = elev,
            surfaceContainerHighest = elev
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = accentFg,
            primaryContainer = accentSoft,
            onPrimaryContainer = text,
            secondary = muted,
            onSecondary = bg,
            secondaryContainer = elev,
            onSecondaryContainer = text,
            background = bg,
            onBackground = text,
            surface = surface,
            onSurface = text,
            surfaceVariant = elev,
            onSurfaceVariant = muted,
            outline = hairlineStrong,
            outlineVariant = hairline,
            surfaceContainerLowest = bubbleIn,
            surfaceContainerLow = bg,
            surfaceContainer = surface,
            surfaceContainerHigh = elev,
            surfaceContainerHighest = elev
        )
    }
}

private fun palette(
    bg: Long,
    surface: Long,
    elev: Long,
    bubbleIn: Long,
    bubbleOut: Long,
    text: Long,
    muted: Long,
    accent: Long,
    accentFg: Long,
    isDark: Boolean
): OyePalette {
    fun hex(value: Long) = "#%06X".format(value and 0xFFFFFFL)
    return OyePalette(
        bg = Color(0xFF000000L or bg),
        surface = Color(0xFF000000L or surface),
        elev = Color(0xFF000000L or elev),
        bubbleIn = Color(0xFF000000L or bubbleIn),
        bubbleOut = Color(0xFF000000L or bubbleOut),
        text = Color(0xFF000000L or text),
        muted = Color(0xFF000000L or muted),
        accent = Color(0xFF000000L or accent),
        accentFg = Color(0xFF000000L or accentFg),
        isDark = isDark,
        bgHex = hex(bg),
        surfaceHex = hex(surface),
        bubbleOutHex = hex(bubbleOut),
        textHex = hex(text),
        mutedHex = hex(muted),
        accentHex = hex(accent)
    )
}

object OyePalettes {
    val obsidianDark = palette(0x17120F, 0x211A16, 0x2A211B, 0x211A16, 0x39281D, 0xF6E8D8, 0xB8A99C, 0xD58C5D, 0x241711, true)
    val obsidianLight = palette(0xF6F2EB, 0xEFE9DF, 0xE7DFD3, 0xFFFFFF, 0xE4D8C8, 0x1C1917, 0x786E64, 0xC25624, 0xF6F2EB, false)

    val forestDark = palette(0x0E1411, 0x16201B, 0x1E2B24, 0x16201B, 0x1F2E26, 0xECF2EC, 0x7F9488, 0xD48C46, 0x0E1411, true)
    val forestLight = palette(0xF1F4F0, 0xE5EBE3, 0xDCE4D9, 0xFFFFFF, 0xD7E2D4, 0x141E18, 0x627368, 0xB56E2B, 0xF1F4F0, false)

    val plumDark = palette(0x140F16, 0x1E1722, 0x281F2D, 0x1E1722, 0x2C2133, 0xF2ECF5, 0x96849E, 0xD97A6C, 0x140F16, true)
    val plumLight = palette(0xF6F1F7, 0xECE3EE, 0xE4D8E7, 0xFFFFFF, 0xE0D2E4, 0x1C1420, 0x78687F, 0xB85A4D, 0xF6F1F7, false)

    val oxbloodDark = palette(0x160E0F, 0x221617, 0x2D1D1F, 0x221617, 0x332022, 0xF5ECEA, 0x9B8280, 0xE08B55, 0x160E0F, true)
    val oxbloodLight = palette(0xF7F1EF, 0xEDE2DF, 0xE5D7D3, 0xFFFFFF, 0xE2D1CC, 0x211415, 0x7F6967, 0xBD6433, 0xF7F1EF, false)

    val slateDark = palette(0x111316, 0x1A1D22, 0x22272E, 0x1A1D22, 0x252A32, 0xECEFF2, 0x838D99, 0xD88A52, 0x111316, true)
    val slateLight = palette(0xF1F3F5, 0xE5E8EC, 0xDCE0E6, 0xFFFFFF, 0xD7DCE2, 0x15181C, 0x66707C, 0xB86B35, 0xF1F3F5, false)

    val sandDark = palette(0x1A1612, 0x26201A, 0x302820, 0x26201A, 0x362D24, 0xF5EFE6, 0x998B7D, 0xD97B4A, 0x1A1612, true)
    val sandLight = palette(0xF5EFE6, 0xEAE1D3, 0xE1D5C3, 0xFFFFFF, 0xDFD1BC, 0x241D17, 0x7B6E61, 0xB8592A, 0xF5EFE6, false)

    fun of(key: AtmosphereKey, mode: ColorMode): OyePalette = when (key) {
        AtmosphereKey.OBSIDIAN -> if (mode == ColorMode.DARK) obsidianDark else obsidianLight
        AtmosphereKey.FOREST -> if (mode == ColorMode.DARK) forestDark else forestLight
        AtmosphereKey.PLUM -> if (mode == ColorMode.DARK) plumDark else plumLight
        AtmosphereKey.OXBLOOD -> if (mode == ColorMode.DARK) oxbloodDark else oxbloodLight
        AtmosphereKey.SLATE -> if (mode == ColorMode.DARK) slateDark else slateLight
        AtmosphereKey.SAND -> if (mode == ColorMode.DARK) sandDark else sandLight
    }

    // Contact-sheet & editorial portrait illustration tones (centralized out of composables)
    val shelfGradients = listOf(
        Color(0xFF2A1F18) to Color(0xFFD96B38),
        Color(0xFF1B2B22) to Color(0xFF52A87E),
        Color(0xFF2C1B2A) to Color(0xFFD16B8A),
        Color(0xFF1E242E) to Color(0xFF6D9EE0)
    )
    val receiptGradients = listOf(
        Color(0xFF3A2418) to Color(0xFFD96B38),
        Color(0xFF1D2E25) to Color(0xFF52A87E),
        Color(0xFF2B1E2E) to Color(0xFFD16B8A)
    )
    val sheetLabelLight = Color(0xFFF5EFE6)
    val ribbonIvoryLight = Color(0xFFFFFAE8)
    val ribbonIvoryShade = Color(0xFF5B250C)
    val ribbonCopperLight = Color(0xFFFFD487)
    val ribbonCopperShade = Color(0xFF4F1902)
}

object AvatarColors {
    val sahilBg = Color(0xFF2A201A)
    val sahilSun = Color(0xFFD96B38)
    val sahilCoat = Color(0xFF17120F)
    val sahilSkin = Color(0xFFCE9F7D)

    val rohanBg = Color(0xFF1D2B24)
    val rohanHill = Color(0xFF52705D)
    val rohanCoat = Color(0xFF16211B)
    val rohanSkin = Color(0xFFD7AA86)

    val meeraBg = Color(0xFF3B2429)
    val meeraBand = Color(0xFF9A4852)
    val meeraHair = Color(0xFF211417)
    val meeraSkin = Color(0xFFE4BC9C)

    val aaravBg = Color(0xFF212B3D)
    val aaravSun = Color(0xFFDE9E42)
    val aaravCoat = Color(0xFF151B26)
    val aaravSkin = Color(0xFFDDB290)

    val studioBg = Color(0xFF261C16)
    val studioRing = Color(0xFFD96B38)
    val studioCore = Color(0xFFF2ECE1)

    val goaBg = Color(0xFF2B1E18)
    val goaSun = Color(0xFFE08B55)
    val goaSea = Color(0xFF16100E)

    val vaultBg = Color(0xFF1E1C1A)
    val vaultStroke = Color(0xFF8E8377)
}

val LocalOyePalette = staticCompositionLocalOf { OyePalettes.obsidianDark }

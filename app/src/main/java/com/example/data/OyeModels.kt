package com.example.data

enum class AtmosphereKey(val id: String, val displayName: String) {
    OBSIDIAN("obsidian", "Warm Obsidian"),
    FOREST("forest", "Deep Forest"),
    PLUM("plum", "Midnight Plum"),
    OXBLOOD("oxblood", "Oxblood Espresso"),
    SLATE("slate", "Slate Dusk"),
    SAND("sand", "Sand & Clay");

    companion object {
        fun fromId(id: String?): AtmosphereKey =
            entries.firstOrNull { it.id == id } ?: OBSIDIAN
    }
}

enum class ColorMode(val id: String, val label: String) {
    DARK("dark", "Night"),
    LIGHT("light", "Day");

    companion object {
        fun fromId(id: String?): ColorMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class OyeMode(val id: String, val title: String, val subtitle: String, val isShielded: Boolean) {
    OPEN("open", "Open", "Normal instant chat & calm pings", false),
    DRIVING("driving", "Driving", "Hands-Free Auto-TTS + voice replies", false),
    IN_CLASS("class", "In Class", "Silent digest · OYE Latch only", true),
    DEEP_WORK("deep", "Deep Work", "Desaturated inbox · Focus shield", true),
    CUSTOM("custom", "Custom", "Your personal boundary label", false);

    companion object {
        fun fromId(id: String?): OyeMode =
            entries.firstOrNull { it.id == id } ?: OPEN
    }
}

enum class TtsScope(val id: String, val shortLabel: String, val hudLabel: String) {
    ALL("all", "All Chats", "ALL CHATS"),
    PINNED("pinned", "Pinned", "PINNED ONLY"),
    DIRECT("direct", "Direct Only", "DIRECT ONLY");

    companion object {
        fun fromId(id: String?): TtsScope =
            entries.firstOrNull { it.id == id } ?: ALL
    }
}

enum class InboxZone { DIRECT, SPACES }

enum class StudioTab { STREAM, SHELF }

enum class AppSection { MESSENGER, MANIFESTO, PALETTES }

enum class AvatarKey { SAHIL, ROHAN, MEERA, AARAV, STUDIO, GOA, VAULT }

data class FoldedMessage(
    val author: String,
    val text: String
)

sealed interface ChatMessage {
    val id: String

    data class Text(
        override val id: String,
        val isOutgoing: Boolean,
        val author: String? = null,
        val text: String,
        val time: String,
        val stamped: Boolean = false,
        val parked: Boolean = false,
        val parkRule: String = "",
        val override: Boolean = false
    ) : ChatMessage

    data class Voice(
        override val id: String,
        val isOutgoing: Boolean,
        val author: String? = null,
        val duration: String,
        val transcript: String,
        val time: String,
        val stamped: Boolean = false,
        val transcriptOpen: Boolean = false,
        val isPlaying: Boolean = false
    ) : ChatMessage

    data class Ribbon(
        override val id: String,
        val count: Int,
        val summary: String,
        val folded: List<FoldedMessage>,
        val expanded: Boolean = false
    ) : ChatMessage
}

data class ChatThread(
    val id: String,
    val zone: InboxZone,
    val name: String,
    val avatar: AvatarKey,
    val density: Int,
    val modeLabel: String? = null,
    val modeType: OyeMode? = null,
    val spaceKind: String? = null,
    val timer: String? = null,
    val dormant: Boolean = false,
    val messages: List<ChatMessage>
) {
    val isShieldedContact: Boolean
        get() = modeType == OyeMode.IN_CLASS || modeType == OyeMode.DEEP_WORK

    val lastPreview: String
        get() = when (val last = messages.lastOrNull()) {
            is ChatMessage.Voice -> "Voice note · ${last.duration}"
            is ChatMessage.Ribbon -> last.summary
            is ChatMessage.Text -> last.text
            null -> ""
        }

    val lastTime: String
        get() = when (val last = messages.lastOrNull()) {
            is ChatMessage.Voice -> last.time
            is ChatMessage.Text -> last.time
            is ChatMessage.Ribbon, null -> ""
        }
}

data class ParkOption(
    val rule: String,
    val title: String,
    val subtitle: String
)

data class ShelfItem(
    val tag: String,
    val title: String,
    val meta: String
)

data class ContactSheetTile(
    val label: String,
    val index: Int
)

data class AuditRow(
    val dimension: String,
    val conventional: String,
    val oye: String
)

data class ArchitectureCardData(
    val title: String,
    val description: String
)

data class OyePreferences(
    val themeKey: AtmosphereKey = AtmosphereKey.OBSIDIAN,
    val colorMode: ColorMode = ColorMode.DARK,
    val grainEnabled: Boolean = true,
    val fxEnabled: Boolean = true,
    val oyeMode: OyeMode = OyeMode.OPEN,
    val customModeLabel: String = "At Gym",
    val ttsScope: TtsScope = TtsScope.ALL,
    val btAuto: Boolean = true,
    val smartFilter: Boolean = true,
    val savedWaitlistEmail: String = ""
)

data class ToastBanner(
    val id: Long,
    val message: String
)

data class OyeUiState(
    val themeKey: AtmosphereKey = AtmosphereKey.OBSIDIAN,
    val colorMode: ColorMode = ColorMode.DARK,
    val grainEnabled: Boolean = true,
    val fxEnabled: Boolean = true,
    val oyeMode: OyeMode = OyeMode.OPEN,
    val customModeLabel: String = "At Gym",
    val ttsScope: TtsScope = TtsScope.ALL,
    val btAuto: Boolean = true,
    val smartFilter: Boolean = true,
    val section: AppSection = AppSection.MESSENGER,
    val zone: InboxZone = InboxZone.DIRECT,
    val activeChatId: String = "sahil",
    val isChatOpenCompact: Boolean = false,
    val catchUpExpanded: Boolean = false,
    val vaultOpen: Boolean = false,
    val studioTab: StudioTab = StudioTab.STREAM,
    val composerDraft: String = "",
    val isListening: Boolean = false,
    val speakingMsgId: String? = null,
    val spamBurstRunning: Boolean = false,
    val chats: List<ChatThread> = SeedData.chats,
    val showSplash: Boolean = true,
    val splashRunId: Int = 1,
    val showModeSheet: Boolean = false,
    val showThemeSheet: Boolean = false,
    val showParkSheet: Boolean = false,
    val forwardPayload: String? = null,
    val forwardTargetId: String = "sahil",
    val showReceiptDialog: Boolean = false,
    val showWaitlistDialog: Boolean = false,
    val savedWaitlistEmail: String = "",
    val toast: ToastBanner? = null
) {
    val activeChat: ChatThread
        get() = chats.firstOrNull { it.id == activeChatId } ?: chats.first()

    val activeModeLabel: String
        get() = if (oyeMode == OyeMode.CUSTOM) {
            customModeLabel.trim().ifEmpty { "Custom" }
        } else {
            oyeMode.title
        }

    val isCurrentModeMuted: Boolean
        get() = oyeMode == OyeMode.IN_CLASS || oyeMode == OyeMode.DEEP_WORK

    val isDark: Boolean
        get() = colorMode == ColorMode.DARK
}

object SeedData {
    val chats: List<ChatThread> = listOf(
        ChatThread(
            id = "sahil",
            zone = InboxZone.DIRECT,
            name = "Sahil",
            modeLabel = "Open",
            modeType = OyeMode.OPEN,
            avatar = AvatarKey.SAHIL,
            density = 1,
            messages = listOf(
                ChatMessage.Text(
                    id = "m1",
                    isOutgoing = false,
                    text = "Found a quiet corner table near the window. Light is unreal right now.",
                    time = "18:12"
                ),
                ChatMessage.Text(
                    id = "m2",
                    isOutgoing = true,
                    text = "Give me ten minutes, walking over with the OYE prototype build.",
                    time = "18:15",
                    stamped = true
                ),
                ChatMessage.Voice(
                    id = "m3",
                    isOutgoing = false,
                    duration = "0:14",
                    transcript = "Hey, also grab the spare USB-C cable before you leave—we can record the 60fps demo right here.",
                    time = "18:16"
                )
            )
        ),
        ChatThread(
            id = "rohan",
            zone = InboxZone.DIRECT,
            name = "Rohan",
            modeLabel = "In Class",
            modeType = OyeMode.IN_CLASS,
            avatar = AvatarKey.ROHAN,
            density = 0,
            messages = listOf(
                ChatMessage.Text(
                    id = "r1",
                    isOutgoing = false,
                    text = "Heading into Signal Processing lecture for the next hour. Shield is up.",
                    time = "16:30",
                    stamped = true
                ),
                ChatMessage.Text(
                    id = "r2",
                    isOutgoing = true,
                    text = "No worries—will Park the final slide notes so they unlock when you are out.",
                    time = "16:34"
                )
            )
        ),
        ChatThread(
            id = "meera",
            zone = InboxZone.DIRECT,
            name = "Meera",
            modeLabel = "Deep Work",
            modeType = OyeMode.DEEP_WORK,
            avatar = AvatarKey.MEERA,
            density = 1,
            messages = listOf(
                ChatMessage.Text(
                    id = "me1",
                    isOutgoing = false,
                    text = "Deep Work until 8 PM. Only pull the OYE Latch if the server catches fire.",
                    time = "15:10",
                    stamped = true
                ),
                ChatMessage.Text(
                    id = "me2",
                    isOutgoing = true,
                    text = "Typography export is ready whenever you finish your sprint.",
                    time = "17:02",
                    parked = true,
                    parkRule = "When Free"
                )
            )
        ),
        ChatThread(
            id = "aarav",
            zone = InboxZone.DIRECT,
            name = "Aarav",
            modeLabel = "Driving",
            modeType = OyeMode.DRIVING,
            avatar = AvatarKey.AARAV,
            density = 0,
            messages = listOf(
                ChatMessage.Text(
                    id = "a1",
                    isOutgoing = false,
                    text = "On the expressway—Auto-TTS is reading your texts aloud.",
                    time = "17:45"
                )
            )
        ),
        ChatThread(
            id = "studio",
            zone = InboxZone.SPACES,
            name = "Studio Crew",
            spaceKind = "Permanent Circle",
            avatar = AvatarKey.STUDIO,
            density = 2,
            messages = listOf(
                ChatMessage.Text(
                    id = "s1",
                    isOutgoing = false,
                    author = "Sahil",
                    text = "Anyone free for a movie tonight after we wrap the video sprint?",
                    time = "14:02"
                ),
                ChatMessage.Ribbon(
                    id = "s-rib1",
                    count = 300,
                    summary = "Dune at 7:30 PM, PVR Pavillion. Sahil booked 4 seats (G10–G13). Meet at food court by 7:15.",
                    folded = listOf(
                        FoldedMessage("Rohan", "wait 7:30 or 8:15??"),
                        FoldedMessage("Meera", "7:30 works better, IMAX row G is open"),
                        FoldedMessage("Aarav", "bro book G10 to G13 fast"),
                        FoldedMessage("Sahil", "done!! booked 4 seats, tickets on the Shelf")
                    )
                ),
                ChatMessage.Text(
                    id = "s2",
                    isOutgoing = false,
                    author = "Sahil",
                    text = "Tickets PDF & PVR parking pin are saved on the Shelf. See everyone at 7:15 sharp.",
                    time = "15:48",
                    stamped = true
                )
            )
        ),
        ChatThread(
            id = "goa",
            zone = InboxZone.SPACES,
            name = "Goa Weekend",
            spaceKind = "Finite Room",
            timer = "14h 22m left",
            avatar = AvatarKey.GOA,
            density = 1,
            messages = listOf(
                ChatMessage.Text(
                    id = "g1",
                    isOutgoing = false,
                    author = "Meera",
                    text = "This room dissolves tomorrow morning into our shared Receipt Card.",
                    time = "11:20",
                    stamped = true
                ),
                ChatMessage.Text(
                    id = "g2",
                    isOutgoing = true,
                    text = "Uploaded the sunset shots—all links and split totals are pinned.",
                    time = "12:05"
                )
            )
        ),
        ChatThread(
            id = "sem4",
            zone = InboxZone.SPACES,
            dormant = true,
            name = "Sem 4 Notes",
            spaceKind = "Dormant · 19d quiet",
            avatar = AvatarKey.VAULT,
            density = 0,
            messages = listOf(
                ChatMessage.Text(
                    id = "v1",
                    isOutgoing = false,
                    author = "Rohan",
                    text = "Uploaded the final OS lab PDFs. Quietly archived after exams.",
                    time = "NOV 26",
                    stamped = true
                )
            )
        ),
        ChatThread(
            id = "hack",
            zone = InboxZone.SPACES,
            dormant = true,
            name = "Hackathon Archive",
            spaceKind = "Dormant · 24d quiet",
            avatar = AvatarKey.VAULT,
            density = 0,
            messages = listOf(
                ChatMessage.Text(
                    id = "v2",
                    isOutgoing = false,
                    author = "Sahil",
                    text = "Pitch deck v3 and demo link are safely vaulted here.",
                    time = "NOV 21",
                    stamped = true
                )
            )
        )
    )

    val parkOptions = listOf(
        ParkOption(
            rule = "When Free",
            title = "Send When Free (demo)",
            subtitle = "Unlocks locally when they switch to Open"
        ),
        ParkOption(
            rule = "Tomorrow · 09:00 AM",
            title = "Schedule · Tomorrow 9:00 AM",
            subtitle = "No late-night guilt, delivered on time"
        ),
        ParkOption(
            rule = "Moment · When they reach home",
            title = "Moment · When they reach home",
            subtitle = "Simulated arrival trigger; no location access"
        )
    )

    val spamBurst = listOf(
        FoldedMessage("Rohan", "wait"),
        FoldedMessage("Aarav", "no"),
        FoldedMessage("Meera", "bro 7:30?"),
        FoldedMessage("Rohan", "im in"),
        FoldedMessage("Aarav", "book it"),
        FoldedMessage("Sahil", "done")
    )

    val shelfItems = listOf(
        ShelfItem("PDF · TICKETS", "PVR_Dune_G10-G13.pdf", "Shared by Sahil · 15:48"),
        ShelfItem("LOCATION PIN", "PVR Pavillion · Food Court", "Meet at 7:15 PM sharp"),
        ShelfItem("LINK · FIGMA", "OYE Brand Bible v1.4", "Shared by Meera · Yesterday")
    )

    val shelfPhotos = listOf(
        ContactSheetTile("BOARD_01", 0),
        ContactSheetTile("LIGHT_02", 1),
        ContactSheetTile("LOUNGE_03", 2),
        ContactSheetTile("STUDIO_04", 3)
    )

    val receiptPhotos = listOf(
        ContactSheetTile("SUNSET.JPG", 0),
        ContactSheetTile("VILLA.JPG", 1),
        ContactSheetTile("DINNER.JPG", 2)
    )

    val auditRows = listOf(
        AuditRow(
            "Core Philosophy",
            "Sender-first, forever-hoarded feed",
            "Receiver-first, self-cleaning lounge"
        ),
        AuditRow(
            "Two Ticks",
            "Forced blue-tick surveillance & anxiety",
            "Intentional acknowledgment stamp + ink anchor"
        ),
        AuditRow(
            "Urgency",
            "Every ping screams equally loud",
            "OYE Modes + 3-second physical OYE Latch"
        ),
        AuditRow(
            "Group Spam",
            "Linear wall of 300 unread texts",
            "In-Chat Blur Ribbon + permanent 2-line summary"
        ),
        AuditRow(
            "Old Clutter",
            "Dead groups & buried links",
            "Stream vs. Shelf, 14-day Vault & Finite Room Receipts"
        ),
        AuditRow(
            "Hands-Free Audio",
            "Voice and accessibility capabilities vary by platform",
            "Inline [TTS/STT | Forward] + Driving Auto-TTS"
        ),
        AuditRow(
            "Visual Atmosphere",
            "One harsh corporate green & red badges",
            "6 switchable Day/Night cosy palettes, zero red counters"
        )
    )

    val architectureCards = listOf(
        ArchitectureCardData(
            "Intentional Two Ticks",
            "Tick 1 confirms safe delivery. Tick 2 is tapped deliberately by the receiver—killing \"Online\" and \"Typing…\" guilt while anchoring important messages."
        ),
        ArchitectureCardData(
            "OYE Modes + Driving Auto-TTS",
            "Switch cleanly between Open, Driving, In Class, Deep Work, and Custom. Driving mode reads incoming texts aloud as \"[Name]: [Message]\" with hands-free STT replies."
        ),
        ArchitectureCardData(
            "Park, Send & OYE Latch",
            "Dump 2 AM thoughts guilt-free via Zero-Knowledge Quiet Drops, chat normally, or grip and hold the 3-second spring-loaded OYE Latch for real emergencies."
        ),
        ArchitectureCardData(
            "2-Slot [TTS/STT | Forward]",
            "Replaces conventional messaging's lonely forward arrow with one matte capsule: speech playback for text, 1-tap sample transcript for voice notes, plus Quiet-Drop Forwarding."
        ),
        ArchitectureCardData(
            "300-Message Blur Ribbon",
            "Rapid-fire group debates fold into a frosted clickable Blur Ribbon with a persistent 2-line summary below—keeping the full history one tap away."
        ),
        ArchitectureCardData(
            "Shelf, Vault & Receipts",
            "Permanent circles separate links/photos onto a Shelf and auto-vault after 14 quiet days. Timed Finite Rooms dissolve cleanly into one shareable Receipt Card."
        )
    )

    val voiceWaveformHeights = listOf(9, 15, 20, 12, 18, 22, 14, 10, 19, 16, 11, 17, 13, 8)
    const val RECEIPT_COPY_TEXT =
        "GOA WEEKEND RECEIPT · Check-out Sun 11:00 AM · Split ₹4,250/person · Links & Photos Archived."
    const val GOA_INVITE_LINK = "oye://room/goa"
    const val FALLBACK_DICTATION = "On my way now, bringing the tripod and charger."
    const val FALLBACK_OVERRIDE_TEXT = "OYE! Need you for 2 minutes—real urgency."
    const val DRIVING_SAMPLE_TEXT = "Grab the tripod before 5, studio gate is open"
    const val DRIVING_PARK_TEXT = "Parked hands-free: Will call you once I park the car."
}

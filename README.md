# OYE (Android)

**Your attention. Your rules.** — *Whispers Until It Matters*

A native Android rewrite (Kotlin + Jetpack Compose, Material 3) of the **OYE** receiver-first interactive messaging concept.

## Features

- **Animated Brand Splash & Ribbon Flow**: Animated specular highlights flowing along the OYE emblem loops, replayable anytime from the top bar or Manifesto.
- **Lounge & Adaptive Messenger**: `Direct` and `Spaces` zones, collapsible **Catch-Up Strip**, monochrome-to-color editorial squircle avatars, quiet density dots (zero red unread counters), and a collapsible **Dormant Vault** for quiet spaces. Automatically adapts to a split list-detail layout on wider screens.
- **Intentional Two Ticks**: Tap any message bubble to stamp (`✓` ↔ `✓✓ Stamped`) with tactile haptic and synthesized sound feedback.
- **In-Chat Blur Ribbons & Spam Burst**: Expand/fold the 300-message summary ribbon or trigger **Simulate Spam Burst** in *Studio Crew* to watch 6 rapid-fire messages compress into a persistent summary.
- **Living Spaces**: Toggle **Stream / Shelf** in *Studio Crew* for extracted links/PDFs and a stacked photo contact-sheet; inspect and copy the **Finite Room Receipt Card** and demo invite link in *Goa Weekend*.
- **OYE Modes & Driving Auto-TTS**: Switch between *Open*, *Driving*, *In Class*, *Deep Work* (dims inactive rows), and *Custom* (editable label). *Driving* mode surfaces a hands-free HUD with incoming-message simulation, Android `TextToSpeech` playback (filtered by scope, simulated Bluetooth auto, and OTP/link smart filter), voice dictation, and quick *Stamp* / *Park it* cues.
- **3-Gear Composer & 3.0s OYE Latch**: Send normally, **Park** as a sealed Quiet Drop (*When Free*, *Tomorrow 9:00 AM*, or *When they reach home* with one-tap unlock), or drag and hold the physical **3.0s OYE Latch** with ratchet haptics and vibration to send an override through Focus Shield.
- **2-Slot Inline Micro-Capsule**: One-tap speech playback for text messages, sample transcript toggle and animated waveform for voice notes, and **Forward / Park** sheet.
- **Manifesto & Local Early Access**: Comparison table, 6 architecture cards, privacy-by-design note, and a local-only email waitlist dialog stored on-device via DataStore.
- **Palettes Studio**: 6 switchable atmospheres (*Warm Obsidian*, *Deep Forest*, *Midnight Plum*, *Oxblood Espresso*, *Slate Dusk*, *Sand & Clay*) × Night/Day modes (12 palettes), tappable hex copy chips, CSS variable export, 2% analog film grain toggle, tactile audio FX toggle, and typography specimens (*Space Grotesk*, *Plus Jakarta Sans*, *JetBrains Mono*).

## Local Demo Note

Matching the original concept, all conversations, delivery states, schedules, arrival triggers, receipts, and rooms are simulated locally. No accounts, encryption, cloud sync, AI summaries, or network messaging are connected. Preferences and early-access email are stored locally with Jetpack DataStore.

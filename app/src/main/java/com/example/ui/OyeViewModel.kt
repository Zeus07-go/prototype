package com.example.ui

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.OyeSpeechController
import com.example.audio.SoundEngine
import com.example.data.AppSection
import com.example.data.AtmosphereKey
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.ColorMode
import com.example.data.InboxZone
import com.example.data.OyeMode
import com.example.data.OyePreferencesRepository
import com.example.data.OyeUiState
import com.example.data.SeedData
import com.example.data.StudioTab
import com.example.data.ToastBanner
import com.example.data.TtsScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class OyeViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = OyePreferencesRepository(application)
    val sound = SoundEngine()
    private val idCounter = AtomicLong(1000L)
    private var toastJob: Job? = null
    private var spamJob: Job? = null

    private val _uiState = MutableStateFlow(OyeUiState())
    val uiState: StateFlow<OyeUiState> = _uiState.asStateFlow()

    private val speech = OyeSpeechController(
        context = application,
        onFinished = { finishedId ->
            _uiState.update { state ->
                if (state.speakingMsgId != finishedId) state
                else state.copy(
                    speakingMsgId = null,
                    chats = clearVoicePlaying(state.chats, finishedId)
                )
            }
        },
        onFallbackNotice = { notice -> showToast(notice) }
    )

    init {
        viewModelScope.launch {
            val prefs = prefsRepo.preferences.first()
            sound.enabled = prefs.fxEnabled
            _uiState.update {
                it.copy(
                    themeKey = prefs.themeKey,
                    colorMode = prefs.colorMode,
                    grainEnabled = prefs.grainEnabled,
                    fxEnabled = prefs.fxEnabled,
                    oyeMode = prefs.oyeMode,
                    customModeLabel = prefs.customModeLabel,
                    ttsScope = prefs.ttsScope,
                    btAuto = prefs.btAuto,
                    smartFilter = prefs.smartFilter,
                    savedWaitlistEmail = prefs.savedWaitlistEmail
                )
            }
        }
    }

    private fun nextId(prefix: String): String = "$prefix-${System.currentTimeMillis()}-${idCounter.incrementAndGet()}"

    private fun nowHM(): String = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

    fun showToast(message: String) {
        toastJob?.cancel()
        val banner = ToastBanner(idCounter.incrementAndGet(), message)
        _uiState.update { it.copy(toast = banner) }
        toastJob = viewModelScope.launch {
            delay(2300)
            _uiState.update { if (it.toast?.id == banner.id) it.copy(toast = null) else it }
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun replaySplash() {
        sound.click(660.0)
        _uiState.update { it.copy(showSplash = true, splashRunId = it.splashRunId + 1) }
    }

    fun selectSection(section: AppSection) {
        sound.click(600.0)
        _uiState.update { it.copy(section = section, showParkSheet = false) }
    }

    fun setZone(zone: InboxZone) {
        sound.click(560.0)
        _uiState.update { state ->
            val nextActive = if (state.activeChat.zone != zone) {
                state.chats.firstOrNull { it.zone == zone && !it.dormant }?.id ?: state.activeChatId
            } else {
                state.activeChatId
            }
            state.copy(zone = zone, activeChatId = nextActive, studioTab = StudioTab.STREAM)
        }
    }

    fun openChat(chatId: String) {
        sound.click(560.0)
        _uiState.update { state ->
            val target = state.chats.firstOrNull { it.id == chatId }
            val updated = state.chats.map { if (it.id == chatId) it.copy(density = 0) else it }
            state.copy(
                section = AppSection.MESSENGER,
                zone = target?.zone ?: state.zone,
                activeChatId = chatId,
                isChatOpenCompact = true,
                studioTab = StudioTab.STREAM,
                showParkSheet = false,
                chats = updated
            )
        }
    }

    fun closeChatCompact() {
        _uiState.update { it.copy(isChatOpenCompact = false, showParkSheet = false) }
    }

    fun toggleCatchUp() {
        sound.click(520.0)
        _uiState.update { it.copy(catchUpExpanded = !it.catchUpExpanded) }
    }

    fun toggleVault() {
        sound.click(500.0)
        _uiState.update { it.copy(vaultOpen = !it.vaultOpen) }
    }

    fun setStudioTab(tab: StudioTab) {
        sound.click(560.0)
        _uiState.update { it.copy(studioTab = tab) }
    }

    fun updateDraft(text: String) {
        _uiState.update { it.copy(composerDraft = text) }
    }

    fun setListening(listening: Boolean) {
        _uiState.update { it.copy(isListening = listening) }
    }

    fun applyDictationFallback() {
        _uiState.update { it.copy(isListening = false, composerDraft = SeedData.FALLBACK_DICTATION) }
        showToast("Speech input unavailable — inserted sample demo text")
    }

    fun applyDictationResult(text: String) {
        _uiState.update { it.copy(isListening = false, composerDraft = text) }
    }

    fun toggleRibbon(messageId: String) {
        sound.click(580.0)
        updateActiveChatMessages { messages ->
            messages.map { m ->
                if (m is ChatMessage.Ribbon && m.id == messageId) m.copy(expanded = !m.expanded) else m
            }
        }
    }

    fun toggleStamp(messageId: String) {
        sound.stamp()
        updateActiveChatMessages { messages ->
            messages.map { m ->
                when {
                    m is ChatMessage.Text && m.id == messageId -> m.copy(stamped = !m.stamped)
                    m is ChatMessage.Voice && m.id == messageId -> m.copy(stamped = !m.stamped)
                    else -> m
                }
            }
        }
    }

    fun toggleTranscript(messageId: String) {
        sound.click(680.0)
        updateActiveChatMessages { messages ->
            messages.map { m ->
                if (m is ChatMessage.Voice && m.id == messageId) {
                    m.copy(transcriptOpen = !m.transcriptOpen)
                } else m
            }
        }
    }

    fun toggleVoicePlayback(messageId: String) {
        val chat = _uiState.value.activeChat
        val voice = chat.messages.filterIsInstance<ChatMessage.Voice>().firstOrNull { it.id == messageId }
            ?: return
        sound.click(600.0)
        if (voice.isPlaying) {
            stopSpeaking()
        } else {
            speech.stop()
            _uiState.update { state ->
                val cleared = clearVoicePlaying(state.chats, null)
                val started = cleared.map { c ->
                    if (c.id != chat.id) c else c.copy(
                        messages = c.messages.map { m ->
                            if (m is ChatMessage.Voice && m.id == messageId) m.copy(isPlaying = true) else m
                        }
                    )
                }
                state.copy(speakingMsgId = messageId, chats = started)
            }
            speech.speak(messageId, voice.transcript)
        }
    }

    fun toggleReadAloud(messageId: String, spokenText: String) {
        if (_uiState.value.speakingMsgId == messageId) {
            stopSpeaking()
            return
        }
        speech.stop()
        _uiState.update { state ->
            state.copy(
                speakingMsgId = messageId,
                chats = clearVoicePlaying(state.chats, null)
            )
        }
        speech.speak(messageId, spokenText)
    }

    private fun stopSpeaking() {
        speech.stop()
        _uiState.update { state ->
            state.copy(
                speakingMsgId = null,
                chats = clearVoicePlaying(state.chats, null)
            )
        }
    }

    fun sendDraft() {
        val clean = _uiState.value.composerDraft.trim()
        if (clean.isEmpty()) return
        _uiState.update { it.copy(composerDraft = "") }
        appendOutgoingMessage(clean)
    }

    fun parkDraft(rule: String) {
        val clean = _uiState.value.composerDraft.trim()
        if (clean.isEmpty()) {
            showToast("Write a message before parking")
            return
        }
        _uiState.update { it.copy(composerDraft = "", showParkSheet = false) }
        appendOutgoingMessage(clean, parkRule = rule)
        showToast("Parked Quiet Drop ($rule)")
    }

    fun fireOyeOverride() {
        val clean = _uiState.value.composerDraft.trim().ifEmpty { SeedData.FALLBACK_OVERRIDE_TEXT }
        _uiState.update { it.copy(composerDraft = "") }
        appendOutgoingMessage(clean, override = true)
        showToast("Demo: OYE Latch confirmed · no actual alert sent")
    }

    private fun appendOutgoingMessage(
        text: String,
        parkRule: String = "",
        override: Boolean = false
    ) {
        val active = _uiState.value.activeChat
        val wokeName = if (active.dormant) active.name else null
        val msg = ChatMessage.Text(
            id = nextId("m"),
            isOutgoing = true,
            text = text,
            time = nowHM(),
            parked = parkRule.isNotEmpty(),
            parkRule = parkRule,
            override = override
        )
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { c ->
                    if (c.id != active.id) c
                    else c.copy(
                        dormant = false,
                        spaceKind = if (c.dormant) "Permanent Circle" else c.spaceKind,
                        messages = c.messages + msg
                    )
                }
            )
        }
        if (override) sound.breakthrough() else sound.click(720.0)
        if (wokeName != null) {
            showToast("\"$wokeName\" moved back to active Spaces")
        }
    }

    fun unlockParkedMessage(messageId: String) {
        sound.breakthrough()
        val time = nowHM()
        updateActiveChatMessages { messages ->
            messages.map { m ->
                if (m is ChatMessage.Text && m.id == messageId) {
                    m.copy(parked = false, parkRule = "", time = time)
                } else m
            }
        }
        showToast("Recipient switched to Open · Quiet Drop delivered")
    }

    fun simulateSpamBurst() {
        if (_uiState.value.spamBurstRunning) return
        val targetChatId = _uiState.value.activeChatId
        _uiState.update { it.copy(spamBurstRunning = true) }
        spamJob = viewModelScope.launch {
            val tempIds = mutableSetOf<String>()
            SeedData.spamBurst.forEachIndexed { idx, item ->
                val id = nextId("sp$idx")
                tempIds += id
                val msg = ChatMessage.Text(
                    id = id,
                    isOutgoing = false,
                    author = item.author,
                    text = item.text,
                    time = nowHM()
                )
                updateChatMessages(targetChatId) { it + msg }
                sound.click(460.0 + idx * 35.0, 0.018, 0.06)
                delay(240)
            }
            delay(650)
            val ribbon = ChatMessage.Ribbon(
                id = nextId("rib"),
                count = SeedData.spamBurst.size,
                summary = "Rapid burst folded: Everyone confirmed 7:30 PM; Sahil finalized the booking.",
                folded = SeedData.spamBurst
            )
            updateChatMessages(targetChatId) { list ->
                list.filterNot { it.id in tempIds } + ribbon
            }
            sound.stamp()
            showToast("6 rapid-fire messages compressed into Blur Ribbon")
            _uiState.update { it.copy(spamBurstRunning = false) }
        }
    }

    fun simulateDrivingIncoming() {
        val state = _uiState.value
        val chat = state.activeChat
        val id = nextId("drv")
        val text = SeedData.DRIVING_SAMPLE_TEXT
        val msg = ChatMessage.Text(
            id = id,
            isOutgoing = false,
            author = if (chat.zone == InboxZone.SPACES) "Sahil" else null,
            text = text,
            time = nowHM()
        )
        updateChatMessages(chat.id) { it + msg }
        val permitted = state.ttsScope == TtsScope.ALL ||
            (state.ttsScope == TtsScope.DIRECT && chat.zone == InboxZone.DIRECT) ||
            (state.ttsScope == TtsScope.PINNED && chat.id == "sahil")
        val blockedBySmart = state.smartFilter &&
            Regex("(https?://|\\bOTP\\b)", RegexOption.IGNORE_CASE).containsMatchIn(text)
        if (permitted && state.btAuto && !blockedBySmart) {
            toggleReadAloud(id, "${chat.name}: $text")
        } else {
            showToast("Incoming message retained quietly by demo rules")
        }
    }

    fun drivingStampLatest() {
        val chat = _uiState.value.activeChat
        val lastIn = chat.messages.lastOrNull {
            (it is ChatMessage.Text && !it.isOutgoing) || (it is ChatMessage.Voice && !it.isOutgoing)
        } ?: return
        sound.stamp()
        updateChatMessages(chat.id) { list ->
            list.map { m ->
                when {
                    m is ChatMessage.Text && m.id == lastIn.id -> m.copy(stamped = true)
                    m is ChatMessage.Voice && m.id == lastIn.id -> m.copy(stamped = true)
                    else -> m
                }
            }
        }
        showToast("Voice Cue \"Stamp\" → ✓✓ Acknowledged")
    }

    fun drivingParkReply() {
        appendOutgoingMessage(SeedData.DRIVING_PARK_TEXT, parkRule = "When Free")
        showToast("Voice Cue \"Park it\" → Quiet Drop queued")
    }

    fun setShowModeSheet(show: Boolean) {
        if (show) sound.click(620.0)
        _uiState.update { it.copy(showModeSheet = show, showThemeSheet = false, showParkSheet = false) }
    }

    fun setShowThemeSheet(show: Boolean) {
        if (show) sound.click(620.0)
        _uiState.update { it.copy(showThemeSheet = show, showModeSheet = false, showParkSheet = false) }
    }

    fun setShowParkSheet(show: Boolean) {
        if (show) sound.click(620.0)
        _uiState.update { it.copy(showParkSheet = show) }
    }

    fun openForward(text: String) {
        sound.click(600.0)
        _uiState.update { it.copy(forwardPayload = text) }
    }

    fun closeForward() {
        _uiState.update { it.copy(forwardPayload = null) }
    }

    fun selectForwardTarget(chatId: String) {
        sound.click(540.0)
        _uiState.update { it.copy(forwardTargetId = chatId) }
    }

    fun confirmForward(parked: Boolean) {
        val state = _uiState.value
        val payload = state.forwardPayload ?: return
        val target = state.chats.firstOrNull { it.id == state.forwardTargetId }
        if (target != null) {
            val msg = ChatMessage.Text(
                id = nextId("fwd"),
                isOutgoing = true,
                text = payload,
                time = nowHM(),
                parked = parked,
                parkRule = if (parked) "When Free (Forwarded)" else ""
            )
            updateChatMessages(target.id) { it + msg }
            sound.click(740.0)
            showToast(if (parked) "Demo: parked for ${target.name}" else "Demo: forwarded to ${target.name}")
        }
        _uiState.update { it.copy(forwardPayload = null) }
    }

    fun setShowReceiptDialog(show: Boolean) {
        if (show) sound.click(660.0)
        _uiState.update { it.copy(showReceiptDialog = show) }
    }

    fun setShowWaitlistDialog(show: Boolean) {
        if (show) sound.click(600.0)
        _uiState.update { it.copy(showWaitlistDialog = show) }
    }

    fun saveWaitlistEmail(raw: String): Boolean {
        val trimmed = raw.trim()
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) return false
        _uiState.update { it.copy(savedWaitlistEmail = trimmed) }
        viewModelScope.launch { prefsRepo.saveWaitlistEmail(trimmed) }
        sound.stamp()
        return true
    }

    fun setOyeMode(mode: OyeMode) {
        sound.click(640.0)
        _uiState.update { it.copy(oyeMode = mode) }
        viewModelScope.launch { prefsRepo.setOyeMode(mode) }
    }

    fun setCustomModeLabel(label: String) {
        _uiState.update { it.copy(customModeLabel = label) }
        viewModelScope.launch { prefsRepo.setCustomModeLabel(label) }
    }

    fun setTtsScope(scope: TtsScope) {
        sound.click(600.0)
        _uiState.update { it.copy(ttsScope = scope) }
        viewModelScope.launch { prefsRepo.setTtsScope(scope) }
    }

    fun toggleBtAuto() {
        sound.click(580.0)
        val next = !_uiState.value.btAuto
        _uiState.update { it.copy(btAuto = next) }
        viewModelScope.launch { prefsRepo.setBtAuto(next) }
    }

    fun toggleSmartFilter() {
        sound.click(580.0)
        val next = !_uiState.value.smartFilter
        _uiState.update { it.copy(smartFilter = next) }
        viewModelScope.launch { prefsRepo.setSmartFilter(next) }
    }

    fun setTheme(key: AtmosphereKey) {
        sound.click(700.0)
        _uiState.update { it.copy(themeKey = key) }
        viewModelScope.launch { prefsRepo.setTheme(key) }
    }

    fun setColorMode(mode: ColorMode) {
        sound.click(620.0)
        _uiState.update { it.copy(colorMode = mode) }
        viewModelScope.launch { prefsRepo.setColorMode(mode) }
    }

    fun toggleGrain() {
        sound.click(580.0)
        val next = !_uiState.value.grainEnabled
        _uiState.update { it.copy(grainEnabled = next) }
        viewModelScope.launch { prefsRepo.setGrain(next) }
    }

    fun toggleFx() {
        val next = !_uiState.value.fxEnabled
        sound.enabled = next
        _uiState.update { it.copy(fxEnabled = next) }
        if (next) sound.click(700.0)
        viewModelScope.launch { prefsRepo.setFx(next) }
    }

    private fun updateActiveChatMessages(transform: (List<ChatMessage>) -> List<ChatMessage>) {
        updateChatMessages(_uiState.value.activeChatId, transform)
    }

    private fun updateChatMessages(chatId: String, transform: (List<ChatMessage>) -> List<ChatMessage>) {
        _uiState.update { state ->
            state.copy(
                chats = state.chats.map { c ->
                    if (c.id == chatId) c.copy(messages = transform(c.messages)) else c
                }
            )
        }
    }

    private fun clearVoicePlaying(chats: List<ChatThread>, onlyId: String?): List<ChatThread> =
        chats.map { c ->
            c.copy(
                messages = c.messages.map { m ->
                    if (m is ChatMessage.Voice && m.isPlaying && (onlyId == null || m.id == onlyId)) {
                        m.copy(isPlaying = false)
                    } else m
                }
            )
        }

    override fun onCleared() {
        spamJob?.cancel()
        toastJob?.cancel()
        speech.release()
        sound.release()
        super.onCleared()
    }
}

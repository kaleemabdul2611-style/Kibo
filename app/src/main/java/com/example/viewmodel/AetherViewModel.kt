package com.example.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.launch
import java.util.Locale

class AetherViewModel(application: Application) : AndroidViewModel(application) {

    // Window Management State
    var openApps by mutableStateOf(setOf<String>())
        private set
    var focusedApp by mutableStateOf<String?>(null)
        private set
    var maximizedApps by mutableStateOf(setOf<String>())
        private set

    // Chat State
    var chatMessages by mutableStateOf(
        listOf(
            ChatMessage(
                role = "assistant",
                text = "Greetings! I am AETHER, your personal AI assistant. How can I help you today in English or Tamil?"
            )
        )
    )
        private set

    // Memory State
    var memoryItems by mutableStateOf(
        listOf(
            MemoryItem(key = "Assistant Name", valText = "AETHER"),
            MemoryItem(key = "Location", valText = "Thiruppathur, Tamil Nadu, India"),
            MemoryItem(key = "Primary Languages", valText = "English, Tamil")
        )
    )
        private set

    // Tasks State
    var tasks by mutableStateOf(
        listOf(
            TaskItem(title = "Review AETHER OS modules", done = false),
            TaskItem(title = "Test Tamil & English voice commands", done = false)
        )
    )
        private set

    // Notes State
    var notes by mutableStateOf(
        listOf(
            NoteItem(
                title = "Welcome Note",
                content = "AETHER OS supports live AI Chat, CHRONOS web research, Image Generation, Voice interaction, Tasks, Notes, Calculator, and Terminal."
            )
        )
    )
        private set

    // Chronos State
    var chronosMode by mutableStateOf("PRESENT")
    var chronosQuery by mutableStateOf("")
    var chronosOutput by mutableStateOf("Select a CHRONOS intelligence mode (PAST, PRESENT with live web search, FUTURE forecasting, or RESEARCH) and enter a query.")
    var chronosLoading by mutableStateOf(false)

    // Image Gen State
    var imagePrompt by mutableStateOf("")
    var imageB64 by mutableStateOf<String?>(null)
    var imageLoading by mutableStateOf(false)
    var imageError by mutableStateOf<String?>(null)

    // Voice & Core State
    var isListening by mutableStateOf(false)
    var isSpeaking by mutableStateOf(false)
    var coreStatus by mutableStateOf("SYSTEM ONLINE • CLICK CORE TO SPEAK")

    // Settings State
    var voiceLang by mutableStateOf("en-US")
    var voiceRate by mutableStateOf(1.0f)
    var voicePitch by mutableStateOf(1.0f)
    var autoSpeak by mutableStateOf(true)

    // Launcher Drawer State
    var isLauncherOpen by mutableStateOf(false)

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(application) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
            }
        }
    }

    fun openApp(appId: String) {
        openApps = openApps + appId
        focusedApp = appId
    }

    fun closeApp(appId: String) {
        openApps = openApps - appId
        maximizedApps = maximizedApps - appId
        if (focusedApp == appId) {
            focusedApp = openApps.lastOrNull()
        }
    }

    fun focusApp(appId: String) {
        focusedApp = appId
    }

    fun toggleMaximize(appId: String) {
        maximizedApps = if (maximizedApps.contains(appId)) {
            maximizedApps - appId
        } else {
            maximizedApps + appId
        }
        focusedApp = appId
    }

    fun toggleLauncher() {
        isLauncherOpen = !isLauncherOpen
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(role = "user", text = text)
        chatMessages = chatMessages + userMsg

        viewModelScope.launch {
            coreStatus = "THINKING..."
            try {
                val memContext = memoryItems.joinToString("; ") { "${it.key}: ${it.valText}" }
                val systemInst = "You are AETHER, a friendly, concise, intelligent JARVIS-inspired personal AI assistant. User context: $memContext. Reply concisely in English or Tamil as appropriate."
                val reply = GeminiRepository.callGemini(text, systemInstruction = systemInst)
                val aiMsg = ChatMessage(role = "assistant", text = reply)
                chatMessages = chatMessages + aiMsg
                if (autoSpeak) {
                    speakText(reply)
                }
            } catch (e: Exception) {
                val errorMsg = ChatMessage(role = "assistant", text = "Error: ${e.localizedMessage}")
                chatMessages = chatMessages + errorMsg
            } finally {
                coreStatus = "SYSTEM ONLINE • CLICK CORE TO SPEAK"
            }
        }
    }

    fun runChronosAnalysis(query: String) {
        if (query.isBlank()) return
        chronosLoading = true
        chronosOutput = "Running CHRONOS $chronosMode analysis..."

        val prompts = mapOf(
            "PAST" to "Provide a clear historical analysis and timeline.",
            "PRESENT" to "Provide up-to-date, factual current information using Google Search.",
            "FUTURE" to "Provide evidence-based forecasting and possible scenarios. Explicitly explain uncertainty and never state predictions as guaranteed facts.",
            "RESEARCH" to "Provide a structured research report with comparisons, key findings, and analysis."
        )

        viewModelScope.launch {
            try {
                val useSearch = chronosMode == "PRESENT" || chronosMode == "RESEARCH"
                val systemInst = "CHRONOS Intelligence Mode: $chronosMode. ${prompts[chronosMode]}"
                val result = GeminiRepository.callGemini(query, systemInstruction = systemInst, useSearch = useSearch)
                chronosOutput = result
            } catch (e: Exception) {
                chronosOutput = "Error: ${e.localizedMessage}"
            } finally {
                chronosLoading = false
            }
        }
    }

    fun generateAiImage(prompt: String) {
        if (prompt.isBlank()) return
        imageLoading = true
        imageError = null
        imageB64 = null

        viewModelScope.launch {
            try {
                val b64 = GeminiRepository.generateImage(prompt)
                imageB64 = b64
            } catch (e: Exception) {
                imageError = e.localizedMessage ?: "Image generation failed."
            } finally {
                imageLoading = false
            }
        }
    }

    fun addTask(title: String) {
        if (title.isBlank()) return
        tasks = tasks + TaskItem(title = title)
    }

    fun toggleTask(id: Long) {
        tasks = tasks.map { if (it.id == id) it.copy(done = !it.done) else it }
    }

    fun deleteTask(id: Long) {
        tasks = tasks.filter { id != it.id }
    }

    fun addNote() {
        notes = listOf(NoteItem(title = "Untitled Note", content = "")) + notes
    }

    fun updateNote(id: Long, title: String, content: String) {
        notes = notes.map { if (it.id == id) it.copy(title = title, content = content) else it }
    }

    fun deleteNote(id: Long) {
        notes = notes.filter { id != it.id }
    }

    fun addMemory(key: String, value: String) {
        if (key.isBlank() || value.isBlank()) return
        memoryItems = memoryItems + MemoryItem(key = key, valText = value)
    }

    fun deleteMemory(id: Long) {
        memoryItems = memoryItems.filter { id != it.id }
    }

    fun speakText(text: String) {
        val cleanText = text.replace(Regex("[*#`_]"), "")
        tts?.language = if (text.contains(Regex("[\\u0B80-\\u0BFF]"))) Locale("ta", "IN") else Locale.forLanguageTag(voiceLang)
        tts?.setSpeechRate(voiceRate)
        tts?.setPitch(voicePitch)
        tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, null)
        isSpeaking = true
    }

    fun stopSpeaking() {
        tts?.stop()
        isSpeaking = false
    }

    override fun onCleared() {
        tts?.stop()
        tts?.shutdown()
        super.onCleared()
    }
}

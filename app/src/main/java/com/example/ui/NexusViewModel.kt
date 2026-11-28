package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.NexusAiRepository
import com.example.data.ai.NexusTool
import com.example.data.local.AppDatabase
import com.example.data.local.ChatHistoryRepository
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatSessionEntity
import com.example.data.preferences.NexusThemeMode
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class NexusTab(val label: String) {
    HOME("Home"),
    CHAT("Chat"),
    TOOLS("Tools"),
    PREMIUM("Premium")
}

sealed interface SubScreen {
    data object None : SubScreen
    data object Settings : SubScreen
    data object ChatHistory : SubScreen
    data class ToolWorkspace(val tool: NexusTool) : SubScreen
}

sealed interface GenerationState {
    data object Idle : GenerationState
    data object Loading : GenerationState
    data class Streaming(val text: String) : GenerationState
    data class Success(val text: String) : GenerationState
    data class Error(val message: String) : GenerationState
}

@OptIn(ExperimentalCoroutinesApi::class)
class NexusViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val historyRepository = ChatHistoryRepository(application, database.chatDao())
    private val prefsRepository = UserPreferencesRepository(application)
    private val aiRepository = NexusAiRepository()

    private val _currentTab = MutableStateFlow(NexusTab.HOME)
    val currentTab: StateFlow<NexusTab> = _currentTab.asStateFlow()

    private val _subScreen = MutableStateFlow<SubScreen>(SubScreen.None)
    val subScreen: StateFlow<SubScreen> = _subScreen.asStateFlow()

    val themeMode: StateFlow<NexusThemeMode> = prefsRepository.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NexusThemeMode.COSMIC_DARK
    )

    val sessions: StateFlow<List<ChatSessionEntity>> = historyRepository.sessions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    val messages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { sessionId ->
            if (sessionId == null) flowOf(emptyList())
            else historyRepository.observeMessages(sessionId)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private val _chatState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val chatState: StateFlow<GenerationState> = _chatState.asStateFlow()

    private val _toolState = MutableStateFlow<GenerationState>(GenerationState.Idle)
    val toolState: StateFlow<GenerationState> = _toolState.asStateFlow()

    private val _selectedImageUri = MutableStateFlow<Uri?>(null)
    val selectedImageUri: StateFlow<Uri?> = _selectedImageUri.asStateFlow()

    private var chatJob: Job? = null
    private var toolJob: Job? = null

    init {
        viewModelScope.launch {
            prefsRepository.activeSessionId.collect { savedId ->
                if (_activeSessionId.value == null && savedId != null) {
                    _activeSessionId.value = savedId
                }
            }
        }
    }

    fun selectTab(tab: NexusTab) {
        _currentTab.value = tab
        _subScreen.value = SubScreen.None
    }

    fun openSettings() {
        _subScreen.value = SubScreen.Settings
    }

    fun openChatHistory() {
        _subScreen.value = SubScreen.ChatHistory
    }

    fun openToolWorkspace(tool: NexusTool) {
        _toolState.value = GenerationState.Idle
        _subScreen.value = SubScreen.ToolWorkspace(tool)
    }

    fun navigateBack(): Boolean {
        return when (val currentSub = _subScreen.value) {
            is SubScreen.ChatHistory -> {
                _subScreen.value = SubScreen.Settings
                true
            }
            is SubScreen.Settings, is SubScreen.ToolWorkspace -> {
                toolJob?.cancel()
                _subScreen.value = SubScreen.None
                true
            }
            SubScreen.None -> {
                if (_currentTab.value != NexusTab.HOME) {
                    _currentTab.value = NexusTab.HOME
                    true
                } else {
                    false
                }
            }
        }
    }

    fun setThemeMode(mode: NexusThemeMode) {
        viewModelScope.launch {
            prefsRepository.setThemeMode(mode)
        }
    }

    fun attachImage(uri: Uri?) {
        _selectedImageUri.value = uri
    }

    fun startNewChat() {
        chatJob?.cancel()
        _chatState.value = GenerationState.Idle
        _selectedImageUri.value = null
        _activeSessionId.value = null
        viewModelScope.launch {
            prefsRepository.setActiveSessionId(null)
        }
    }

    fun openSession(sessionId: Long) {
        chatJob?.cancel()
        _chatState.value = GenerationState.Idle
        _activeSessionId.value = sessionId
        _subScreen.value = SubScreen.None
        _currentTab.value = NexusTab.CHAT
        viewModelScope.launch {
            prefsRepository.setActiveSessionId(sessionId)
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            if (_activeSessionId.value == sessionId) {
                _activeSessionId.value = null
                prefsRepository.setActiveSessionId(null)
            }
            historyRepository.deleteSession(sessionId)
        }
    }

    fun clearAllHistory() {
        chatJob?.cancel()
        _chatState.value = GenerationState.Idle
        _activeSessionId.value = null
        viewModelScope.launch {
            prefsRepository.setActiveSessionId(null)
            historyRepository.clearAllSessions()
        }
    }

    fun launchPromptInChat(prompt: String) {
        _subScreen.value = SubScreen.None
        _currentTab.value = NexusTab.CHAT
        sendChatMessage(prompt)
    }

    fun sendChatMessage(rawPrompt: String) {
        val trimmed = rawPrompt.trim()
        val imageUri = _selectedImageUri.value
        if (trimmed.isEmpty() && imageUri == null) return
        if (_chatState.value is GenerationState.Loading || _chatState.value is GenerationState.Streaming) {
            return
        }

        val prompt = trimmed.ifEmpty { "Describe and analyze this image." }
        _selectedImageUri.value = null

        chatJob = viewModelScope.launch {
            _chatState.value = GenerationState.Loading
            try {
                val sessionId = _activeSessionId.value ?: historyRepository.createSession(
                    ChatHistoryRepository.DEFAULT_SESSION_TITLE
                ).also { newId ->
                    _activeSessionId.value = newId
                    prefsRepository.setActiveSessionId(newId)
                }

                val priorMessages = historyRepository.getMessages(sessionId)
                val savedImage = imageUri?.let { historyRepository.persistAndDecodeImage(it) }

                historyRepository.addMessage(
                    sessionId = sessionId,
                    text = prompt,
                    isFromUser = true,
                    imagePath = savedImage?.first
                )

                var finalReply = ""
                aiRepository.streamChatReply(
                    history = priorMessages,
                    userPrompt = prompt,
                    attachedBitmap = savedImage?.second
                ).collect { partial ->
                    finalReply = partial
                    _chatState.value = GenerationState.Streaming(partial)
                }

                historyRepository.addMessage(
                    sessionId = sessionId,
                    text = finalReply,
                    isFromUser = false
                )
                _chatState.value = GenerationState.Idle
            } catch (e: CancellationException) {
                _chatState.value = GenerationState.Idle
                throw e
            } catch (e: Exception) {
                _chatState.value = GenerationState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini right now. Please check your connection and try again."
                )
            }
        }
    }

    fun dismissChatError() {
        if (_chatState.value is GenerationState.Error) {
            _chatState.value = GenerationState.Idle
        }
    }

    fun runTool(tool: NexusTool, mode: String, userInput: String) {
        val trimmed = userInput.trim()
        if (trimmed.isEmpty()) return
        toolJob?.cancel()
        toolJob = viewModelScope.launch {
            _toolState.value = GenerationState.Loading
            try {
                var finalResult = ""
                aiRepository.streamToolResult(tool, mode, trimmed).collect { partial ->
                    finalResult = partial
                    _toolState.value = GenerationState.Streaming(partial)
                }
                _toolState.value = GenerationState.Success(finalResult)
            } catch (e: CancellationException) {
                _toolState.value = GenerationState.Idle
                throw e
            } catch (e: Exception) {
                _toolState.value = GenerationState.Error(
                    e.localizedMessage ?: "Tool generation failed. Please try again."
                )
            }
        }
    }

    fun continueToolInChat(toolTitle: String, userInput: String, generatedOutput: String) {
        viewModelScope.launch {
            val sessionId = historyRepository.createSession("$toolTitle Session")
            _activeSessionId.value = sessionId
            prefsRepository.setActiveSessionId(sessionId)
            historyRepository.addMessage(
                sessionId = sessionId,
                text = "[$toolTitle] $userInput",
                isFromUser = true
            )
            historyRepository.addMessage(
                sessionId = sessionId,
                text = generatedOutput,
                isFromUser = false
            )
            _subScreen.value = SubScreen.None
            _currentTab.value = NexusTab.CHAT
        }
    }

    fun clearToolError() {
        if (_toolState.value is GenerationState.Error) {
            _toolState.value = GenerationState.Idle
        }
    }
}

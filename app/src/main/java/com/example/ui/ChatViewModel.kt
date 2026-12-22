package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChatEntity
import com.example.data.ChatRepository
import com.example.util.TextToSpeechHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ChatRepository
    private val ttsHelper: TextToSpeechHelper = TextToSpeechHelper(application)

    val messages: StateFlow<List<ChatEntity>>

    private val _inputQuery = MutableStateFlow("")
    val inputQuery: StateFlow<String> = _inputQuery.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    private val _autoSpeakEnabled = MutableStateFlow(false)
    val autoSpeakEnabled: StateFlow<Boolean> = _autoSpeakEnabled.asStateFlow()

    private val _useOnlineGemini = MutableStateFlow(true)
    val useOnlineGemini: StateFlow<Boolean> = _useOnlineGemini.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = ChatRepository(database.chatDao())

        viewModelScope.launch {
            repository.ensureWelcomeMessage()
        }

        messages = repository.allMessages.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    fun onInputQueryChanged(newText: String) {
        _inputQuery.value = newText
    }

    fun toggleAutoSpeak() {
        _autoSpeakEnabled.value = !_autoSpeakEnabled.value
        if (!_autoSpeakEnabled.value) {
            ttsHelper.stop()
        }
    }

    fun toggleOnlineMode() {
        _useOnlineGemini.value = !_useOnlineGemini.value
    }

    fun sendMessage(customQuery: String? = null) {
        val query = customQuery ?: _inputQuery.value.trim()
        if (query.isBlank() || _isThinking.value) return

        _inputQuery.value = ""
        _isThinking.value = true

        viewModelScope.launch {
            try {
                val (reply, _) = repository.processUserQuery(query, _useOnlineGemini.value)
                if (_autoSpeakEnabled.value) {
                    ttsHelper.speak(reply)
                }
            } catch (e: Exception) {
                // Error handling handled by repo
            } finally {
                _isThinking.value = false
            }
        }
    }

    fun speakMessage(text: String) {
        ttsHelper.speak(text)
    }

    fun stopSpeech() {
        ttsHelper.stop()
    }

    fun clearChat() {
        ttsHelper.stop()
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    override fun onCleared() {
        super.onCleared()
        ttsHelper.shutdown()
    }
}

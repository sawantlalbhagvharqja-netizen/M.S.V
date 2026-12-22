package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ChatHeader
import com.example.ui.components.ChatInputField
import com.example.ui.components.ChatMessageBubble
import com.example.ui.components.QuickSuggestionChips
import com.example.ui.components.TypingIndicator
import com.example.ui.theme.SlateDarkBackground

@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val inputQuery by viewModel.inputQuery.collectAsStateWithLifecycle()
    val isThinking by viewModel.isThinking.collectAsStateWithLifecycle()
    val autoSpeakEnabled by viewModel.autoSpeakEnabled.collectAsStateWithLifecycle()
    val useOnlineGemini by viewModel.useOnlineGemini.collectAsStateWithLifecycle()

    val listState = rememberLazyListState()

    // Auto scroll to bottom when new messages arrive or when thinking
    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            ChatHeader(
                autoSpeakEnabled = autoSpeakEnabled,
                useOnlineGemini = useOnlineGemini,
                onToggleAutoSpeak = { viewModel.toggleAutoSpeak() },
                onToggleOnlineMode = { viewModel.toggleOnlineMode() },
                onClearChat = { viewModel.clearChat() }
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickSuggestionChips(
                    onSuggestionSelected = { suggestion ->
                        viewModel.sendMessage(suggestion)
                    }
                )

                ChatInputField(
                    inputQuery = inputQuery,
                    isThinking = isThinking,
                    onQueryChanged = { viewModel.onInputQueryChanged(it) },
                    onSendMessage = { viewModel.sendMessage() }
                )
            }
        },
        modifier = modifier.testTag("chat_screen")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateDarkBackground)
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("chat_messages_list")
            ) {
                items(
                    items = messages,
                    key = { it.id }
                ) { message ->
                    ChatMessageBubble(
                        message = message,
                        onSpeakMessage = { text ->
                            viewModel.speakMessage(text)
                        }
                    )
                }

                if (isThinking) {
                    item {
                        TypingIndicator()
                    }
                }
            }
        }
    }
}

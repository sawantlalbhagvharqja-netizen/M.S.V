package com.example.data

import com.example.BuildConfig
import com.example.remote.Content
import com.example.remote.GenerateContentRequest
import com.example.remote.Part
import com.example.remote.RetrofitClient
import com.example.remote.ScienceExhibitionCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class ChatRepository(private val chatDao: ChatDao) {

    val allMessages: Flow<List<ChatEntity>> = chatDao.getAllMessages()

    suspend fun ensureWelcomeMessage() {
        if (chatDao.getMessageCount() == 0) {
            chatDao.insertMessage(
                ChatEntity(
                    text = ScienceExhibitionCatalog.welcomeMessage,
                    isBot = true,
                    modelUsed = "M.S.V AI Agent"
                )
            )
        }
    }

    suspend fun saveMessage(message: String, isBot: Boolean, modelUsed: String = "M.S.V AI Agent"): Long {
        val entity = ChatEntity(
            text = message,
            isBot = isBot,
            modelUsed = modelUsed
        )
        return chatDao.insertMessage(entity)
    }

    suspend fun clearHistory() {
        chatDao.clearChat()
        ensureWelcomeMessage()
    }

    suspend fun processUserQuery(userQuery: String, useGeminiIfAvailable: Boolean): Pair<String, String> = withContext(Dispatchers.IO) {
        saveMessage(userQuery, isBot = false)

        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        val offlineAnswer = ScienceExhibitionCatalog.findOfflineAnswer(userQuery)

        val hasValidKey = apiKey.isNotBlank() && 
                apiKey != "MY_GEMINI_API_KEY" && 
                !apiKey.contains("YOUR_") && 
                apiKey != "null"

        if (useGeminiIfAvailable && hasValidKey) {
            try {
                val systemPrompt = "You are M.S.V AI Agent, an intelligent, friendly AI assistant created for M.S.V School Science Exhibition. Provide clear, accurate, educational answers for students and visitors."
                val request = GenerateContentRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = userQuery)), role = "user")
                    ),
                    systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
                )

                val response = RetrofitClient.apiService.generateContent(apiKey, request)
                val botReply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!botReply.isNullOrBlank()) {
                    val cleanReply = botReply.trim()
                    saveMessage(cleanReply, isBot = true, modelUsed = "Gemini AI")
                    return@withContext Pair(cleanReply, "Gemini AI")
                }
            } catch (e: Exception) {
                // Fallback to offline catalog if network fails
            }
        }

        val replyText = offlineAnswer ?: ScienceExhibitionCatalog.getDefaultFallback()
        saveMessage(replyText, isBot = true, modelUsed = "Science Exhibition Demo")
        return@withContext Pair(replyText, "Science Exhibition Demo")
    }
}

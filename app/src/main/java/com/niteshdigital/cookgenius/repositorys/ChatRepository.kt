package com.niteshdigital.cookgenius.repositorys


import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.Content
import com.google.ai.client.generativeai.type.TextPart
import com.niteshdigital.cookgenius.models.ChatMessage

class ChatRepository(apiKey: String) {

    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-pro",
        apiKey = apiKey
    )

    suspend fun getBotResponse(userInput: String): ChatMessage {
        return try {
            val response = generativeModel.generateContent(
                Content(parts = listOf(TextPart(userInput)))
            )
            ChatMessage(response.text ?: "No response", false)
        } catch (e: Exception) {
            ChatMessage("Error: ${e.message}", false)
        }
    }
}
package com.niteshdigital.cookgenius.viewmodels

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.niteshdigital.cookgenius.models.ChatMessage
import com.niteshdigital.cookgenius.repositorys.ChatRepository
import kotlinx.coroutines.launch

class ChatViewModel(private val chatRepository: ChatRepository) : ViewModel() {

    private val _chatHistory = MutableLiveData<MutableList<ChatMessage>>(mutableListOf())
    val chatHistory: MutableLiveData<MutableList<ChatMessage>> = _chatHistory

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun sendMessage(userInput: String) {
        val currentMessages = _chatHistory.value?.toMutableList() ?: mutableListOf()
        currentMessages.add(ChatMessage(userInput, true)) //user message
        _chatHistory.value=currentMessages


        viewModelScope.launch {
            val botMessage = chatRepository.getBotResponse(userInput)
            currentMessages.add(botMessage) // Add actual bot response
            _chatHistory.postValue(currentMessages)
        }
    }
}
package com.niteshdigital.cookgenius.ui_main.home_fragment

import android.content.Context
import android.graphics.Rect
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.adapters.ChatAdapter
import com.niteshdigital.cookgenius.repositorys.ChatRepository
import com.niteshdigital.cookgenius.viewmodels.ChatViewModel
import com.niteshdigital.cookgenius.viewmodels.ChatViewModelFactory

class ChatWithAIFragment : Fragment() {

    companion object {
        private const val API_GEMINI_KEY = "AIzaSyDSMlYOjr0WgzkCM24ncK-M3VHIvaYQs3c"
    }

    private val chatRepository = ChatRepository(API_GEMINI_KEY)
    private val chatViewModel: ChatViewModel by viewModels { ChatViewModelFactory(chatRepository) }

    private lateinit var chatRecyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var inputMessage: EditText
    private lateinit var sendButton: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_chat_with_a_i, container, false)
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        chatRecyclerView = view.findViewById(R.id.chatRecyclerView)
        inputMessage = view.findViewById(R.id.inputMessage)
        sendButton = view.findViewById(R.id.sendButton)
        val rootView = view.findViewById<View>(R.id.rootView)

        // Initialize RecyclerView
        chatAdapter = ChatAdapter(mutableListOf())
        chatRecyclerView.adapter = chatAdapter
        chatRecyclerView.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true // Messages appear from the bottom
        }

        // Observe chat history
        chatViewModel.chatHistory.observe(viewLifecycleOwner) { messages ->
            val newMessage = messages.lastOrNull()
            newMessage?.let {
                chatAdapter.addMessage(it, chatRecyclerView)
                Log.d("ChatWithAIFragment", "New message added: $it")
            }
        }

        // Handle keyboard open/close event
     /*   rootView.viewTreeObserver.addOnGlobalLayoutListener {
            val r = Rect()
            rootView.getWindowVisibleDisplayFrame(r)
            val screenHeight = rootView.height
            val keypadHeight = screenHeight - r.bottom

            if (keypadHeight > screenHeight * 0.15) {
                chatRecyclerView.postDelayed({
                    chatRecyclerView.smoothScrollToPosition(chatAdapter.itemCount - 1)
                }, 200)
            }
        }

      */

        // Send message
        sendButton.setOnClickListener {
            val userMessage = inputMessage.text.toString()
            if (userMessage.isNotEmpty()) {
                chatViewModel.sendMessage(userMessage)
                inputMessage.text.clear()
                hideKeyboard()

                chatRecyclerView.postDelayed({
                    chatRecyclerView.smoothScrollToPosition(chatAdapter.itemCount - 1)
                }, 200)
            }
        }
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(inputMessage.windowToken, 0)
    }
}


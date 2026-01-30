package com.niteshdigital.cookgenius.adapters

import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.niteshdigital.cookgenius.R
import com.niteshdigital.cookgenius.models.ChatMessage

class ChatAdapter(private var messages: MutableList<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].isUser) 1 else 0
    }

    override fun getItemCount(): Int = messages.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            if (viewType == 1) R.layout.item_user_message else R.layout.item_bot_message,
            parent, false
        )
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        holder.messageText.text = message.text

        if (!message.isUser) {
            typeText(holder.messageText, message.text) // Typewriter effect for bot messages
        }
    }

    private fun typeText(textView: TextView, fullText: String) {
        val handler = Handler(Looper.getMainLooper())
        var index = 0
        val delay = 15L // Typing speed in milliseconds

        val runnable = object : Runnable {
            override fun run() {
                if (index <= fullText.length) {
                    textView.text = fullText.substring(0, index)
                    index++
                    handler.postDelayed(this, delay)
                }
            }
        }
        handler.post(runnable)
    }

    fun addMessage(message: ChatMessage, recyclerView: RecyclerView) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
        recyclerView.post {
            recyclerView.smoothScrollToPosition(messages.size - 1)
        }
    }

    class ChatViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val messageText: TextView = itemView.findViewById(R.id.messageText)
    }
}

package base.shgardi.basestructure.presentation.chat

import base.shgardi.basestructure.domain.entities.ChatMessage

interface ChatClicksListener {
        fun onItemClick(position: Int, chatMessage: ChatMessage)
        fun onAudioItemClick(position: Int,chatMessage: ChatMessage,chatViewHolder : ChatMessageAdapter.ViewHolder)
    }
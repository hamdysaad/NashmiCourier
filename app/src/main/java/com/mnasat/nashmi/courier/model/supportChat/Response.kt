package com.mnasat.nashmi.courier.model.supportChat

import com.mnasat.nashmi.courier.socket.MessageResponse

data class Response(
        val chatSessionId: String,
        val id: String,
        val imageUrl: String = "",
        val locationUrl: MessageResponse.Location? = MessageResponse().Location(),
        val meesageType: Int,
        val message: String,
        val messageDate: String,
        val receiverId: String,
        val receiverType: Int,
        val senderId: String,
        val senderType: Int
)
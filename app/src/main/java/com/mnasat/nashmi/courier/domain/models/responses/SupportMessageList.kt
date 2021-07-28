package com.mnasat.nashmi.courier.domain.models.responses

data class SupportMessageList(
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
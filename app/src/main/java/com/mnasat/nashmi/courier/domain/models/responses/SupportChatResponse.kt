package com.mnasat.nashmi.courier.domain.models.responses

data class SupportChatResponse(
        val message: String,
        val supportMessageList: List<SupportMessageList>,
        val status: String
)
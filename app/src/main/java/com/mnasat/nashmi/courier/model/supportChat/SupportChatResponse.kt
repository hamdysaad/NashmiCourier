package com.mnasat.nashmi.repo.remote.retrofit.dto.supportChat

import com.mnasat.nashmi.courier.model.supportChat.Response

data class SupportChatResponse(
        val message: String,
        val response: List<Response>,
        val status: String
)
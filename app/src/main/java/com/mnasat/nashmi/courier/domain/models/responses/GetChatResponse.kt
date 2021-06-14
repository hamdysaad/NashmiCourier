package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse

class GetChatResponse {

    @SerializedName("status")
    val status: String = ""

    @SerializedName("message")
    val message: String = ""

    @SerializedName("response")
    val response: MutableList<MessageResponse> = mutableListOf()
}
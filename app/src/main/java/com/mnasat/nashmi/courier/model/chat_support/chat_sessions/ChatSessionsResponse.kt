package com.mnasat.nashmi.courier.model.chat_support.chat_sessions

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.model.chat_support.chat_sessions.Response
import java.io.Serializable

class ChatSessionsResponse : Serializable {

    @SerializedName("status")
    @Expose
    var status: String? = null
    @SerializedName("message")
    @Expose
    var message: String? = null
    @SerializedName("response")
    @Expose
    var response: List<Response>? = null

    companion object {
        private const val serialVersionUID = -5087633953504682765L
    }

}

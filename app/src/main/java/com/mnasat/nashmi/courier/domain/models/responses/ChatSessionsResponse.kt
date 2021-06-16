package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class ChatSessionsResponse : Serializable {

    @SerializedName("id")
    @Expose
    var id: String = ""
    @SerializedName("messageCount")
    @Expose
    var messageCount: Int? = null
    @SerializedName("status")
    @Expose
    var status: Int? = null
    @SerializedName("statusName")
    @Expose
    var statusName: String? = null
    @SerializedName("senderId")
    @Expose
    var senderId: String? = null
    @SerializedName("sender")
    @Expose
    var sender: String? = null
    @SerializedName("receiverId")
    @Expose
    var receiverId: Any? = null
    @SerializedName("receiver")
    @Expose
    var receiver: Any? = null
    @SerializedName("createdAt")
    @Expose
    var createdAt: String? = null
    @SerializedName("createdBy")
    @Expose
    var createdBy: String? = null
    @SerializedName("updatedAt")
    @Expose
    var updatedAt: String? = null
    @SerializedName("updatedBy")
    @Expose
    var updatedBy: Any? = null
    @SerializedName("sessionNumber")
    @Expose
    var sessionNumber: String = ""
    @SerializedName("lastMessage")
    @Expose
    var lastMessage: String? = null

    companion object {
        private const val serialVersionUID = 9222605971941186538L
    }

}

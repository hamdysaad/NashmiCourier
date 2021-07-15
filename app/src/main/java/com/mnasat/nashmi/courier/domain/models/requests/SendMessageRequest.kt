package com.mnasat.nashmi.courier.domain.models.requests

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SendMessageRequest {

    @SerializedName("chatSessionId")
    @Expose
    var chatSessionId: String? = null

    @SerializedName("connectionId")
    @Expose
    var connectionId: String? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("type")
    @Expose
    var type: Int = 0

    @SerializedName("voiceNoteBase64")
    @Expose
    var voiceNoteBase64 : String? = null

    @SerializedName("imageBase64")
    @Expose
    var imageBase64: String = ""

    @SerializedName("orderId")
    @Expose
    var orderId : String = ""

    @SerializedName("orderNumber")
    @Expose
    var orderNumber : String = ""

    @SerializedName("location")
    @Expose
    var location: Location? = Location()

    inner class Location {
        @SerializedName("latitude")
        @Expose
        var latitude: Double = 0.0

        @SerializedName("longitude")
        @Expose
        var longitude: Double? = 0.0
    }


}
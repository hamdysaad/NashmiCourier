package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.Gson
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.models.ShgardiUserType
import java.io.Serializable

class MessageResponse : Serializable {

    @SerializedName("orderId")
    @Expose
    var orderId: String? = null

    @SerializedName("connectionId")
    @Expose
    var connectionId: String? = null

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("type")
    @Expose
    var type: Int = 0

    @SerializedName("isDriver")
    @Expose
    var isDriver: Boolean = false

    @SerializedName("imageUrl")
    @Expose
    var imageUrl: String? = null

    @SerializedName("messageDate")
    @Expose
    var messageDate: String = ""

    @SerializedName("voiceNoteUrl")
    @Expose
    var voiceNoteUrl: String? = null

    @SerializedName("location")
    @Expose
    var location: Location? = Location()

//    @SerializedName("isMe")
//    @Expose
//    var isMe: Boolean? = false

    @SerializedName("senderName")
    @Expose
    var senderName: String? = null

    @SerializedName("senderType")
    @Expose
    var senderType: Int? = ShgardiUserType.STORE

    @SerializedName("senderImageUrl")
    @Expose
    var senderImageUrl: String? = null


    inner class Location {
        @SerializedName("latitude")
        @Expose
        var latitude: Double = 0.0

        @SerializedName("longitude")
        @Expose
        var longitude: Double? = 0.0
    }


    override fun toString(): String {
        return Gson().toJson(this)
    }

    companion object {
        const val TEXT = 1
        const val IMAGE = 2
        const val LOCATION = 3
        const val VOICE = 4

    }
}
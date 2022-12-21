package base.shgardi.basestructure.domain.entities

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class SendChatMessageRequest() : Serializable {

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
    var isDriver: Boolean = true

    @SerializedName("voiceNoteBase64")
    @Expose
    var voiceNoteBase64: String = ""


    @SerializedName("VoiceLength")
    @Expose
    var voiceLength: String = ""


    @SerializedName("imageBase64")
    @Expose
    var imageBase64: String? = ""



    @SerializedName("location")
    @Expose
    var location: Location? = Location()

    inner class Location() {
        @SerializedName("latitude")
        @Expose
        var latitude: Double = 0.0

        @SerializedName("longitude")
        @Expose
        var longitude: Double? = 0.0
    }



}
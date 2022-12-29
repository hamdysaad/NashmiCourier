package base.shgardi.basestructure.data.chat.responses

import base.shgardi.basestructure.data.identity.UserType
import com.google.gson.Gson
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class ChatMessagesResponse : Serializable {

    @SerializedName(alternate = ["OrderId"], value = "orderId")
    @Expose
    var orderId: String? = null

    @SerializedName(alternate = ["Id"], value = "id")
    @Expose
    var messageId: String? = null


    @SerializedName(alternate = ["ConnectionId"], value = "connectionId")
    @Expose
    var connectionId: String? = null

    @SerializedName(alternate = ["Message"], value = "message")
    @Expose
    var messageBody: String? = null


    @SerializedName(alternate = ["Type"], value = "type")
    @Expose
    var type: Int = 0

    @SerializedName(alternate = ["IsDriver"], value = "isDriver")
    @Expose
    var isDriver: Boolean = false


    @SerializedName(alternate = ["ImageUrl"], value = "imageUrl")
    @Expose
    var imageUrl: String? = null

    @SerializedName(alternate = ["MessageDate"], value = "messageDate")
    @Expose
    var messageDate: String = ""


    @SerializedName(alternate = ["VoiceNoteUrl"], value = "voiceNoteUrl")
    @Expose
    var voiceNoteUrl: String? = null


    @SerializedName(alternate =["Location"], value = "location")
    @Expose
    var location: Location? = Location()

//    @SerializedName("isMe")
//    @Expose
//    var isMe: Boolean? = false

    @SerializedName(alternate = ["SenderName"], value = "senderName")
    @Expose
    var senderName: String? = null


    @SerializedName(alternate = ["VoiceLength"], value = "voiceLength")
    @Expose
    var voiceLength: Int = 0


    @SerializedName(alternate = ["SenderType"], value = "senderType")
    @Expose
    var senderType: Int? = UserType.STORE.typeId


    @SerializedName(alternate = ["SenderImageUrl"], value = "senderImageUrl")
    @Expose
    var senderImageUrl: String? = null


    inner class Location {
        @SerializedName(alternate = ["Latitude"], value = "latitude")
        @Expose
        var latitude: Double = 0.0

        @SerializedName(alternate = ["Longitude"], value = "longitude")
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


data class NewMessage(
    val ConnectionId: String,
    val ImageBase64: String,
    val ImageUrl: String,
    val IsDriver: Boolean,
    val Location: Location,
    val Message: String,
    val MessageDate: String,
    val OrderId: String,
    val Readers: Any,
    val ReceiverIds: List<String>,
    val SenderId: String,
    val SenderImageUrl: String,
    val SenderName: String,
    val SenderType: Int,
    val Type: Int,
    val VoiceLength: Int,
    val VoiceNoteBase64: String,
    val VoiceNoteUrl: Any
)

data class Location(
    val Latitude: Double,
    val Longitude: Double
)
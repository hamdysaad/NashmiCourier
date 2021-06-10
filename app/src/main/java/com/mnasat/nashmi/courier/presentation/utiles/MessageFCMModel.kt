package com.mnasat.nashmi.courier.presentation.utiles

import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse

class MessageFCMModel{



    var OrderId : String? = null
    var ConnectionId : String? = null
    var Type : Int? = null
    var IsDriver : Boolean? = null
    var MessageDate : String? = null
    var SenderName : String? = null
    var SenderType : Int? = null
    var SenderImageUrl : String? = null
    var Message : String? = null
    var ImageUrl : String? = null
    var VoiceNoteUrl : String? = null
    var Latitude : Double? = null
    var Longitude : Double? = null


    fun toMessageResponse(): MessageResponse? {
        return MessageResponse().also {
            it.orderId = OrderId
            it.connectionId = ConnectionId
            it.imageUrl = ConnectionId
            it.isDriver = IsDriver ?: false
            it.message = Message
            it.location = it.Location().apply {
                latitude = Latitude   ?: 0.0
                Longitude = Longitude ?: 0.0
            }
            it.messageDate = MessageDate ?: ""
            it.senderImageUrl = SenderImageUrl
            it.senderName = SenderName
            it.senderType = SenderType
            it.type = Type ?: 1
            it.voiceNoteUrl = VoiceNoteUrl

        }
    }

}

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
//
//    {"VoiceLength":0,"MessageDate":"2021-09-22T09:40:10.7882903Z","Message":"frrrr","SenderName":"Osama","SenderType":1,"ImageUrl":"","OrderId":"e6fe496e-14e4-44ef-bd2f-34621b55b0b6","SenderId":"1a2d3902-cb74-4cac-87a7-b1e44f525e41","VoiceNoteUrl":null,"Readers":null,"ImageBase64":"","VoiceNoteBase64":"","IsDriver":true,"ConnectionId":"","Type":1,"SenderImageUrl":null,"Location":{"Latitude":0.0,"Longitude":0.0},"ReceiverIds":["1a2d3902-cb74-4cac-87a7-b1e44f525e41","2300c1d2-76a0-49ae-8030-ccc89ea5a5bf","e0c051f8-ae2f-47dd-8577-e60aa90c475f"]}
//
//

    fun toMessageResponse(): MessageResponse {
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

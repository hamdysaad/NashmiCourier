package com.mnasat.nashmi.courier.chat

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.intercom.composer.input.text.SendTextCallback
import com.mnasat.nashmi.courier.socket.MessageResponse

class MessageFCMModel{





    /*  val data = Gson().fromJson(dataString, JsonObject::class.java)

      val jsonObject = JsonObject()

      jsonObject.addProperty("orderId", data["OrderId"].asString)
  //        jsonObject.addProperty("connectionId", data["ConnectionId"]?.asString ?: "")
      jsonObject.addProperty("type", data["Type"]?.asString)
      jsonObject.addProperty("isDriver", data["IsDriver"]?.asString)
      jsonObject.addProperty("messageDate", data["MessageDate"]?.asString)
      jsonObject.addProperty("senderName", data["SenderName"]?.asString)
      jsonObject.addProperty("senderType", data["SenderType"]?.asString)
      jsonObject.addProperty("senderImageUrl", data["SenderImageUrl"]?.asString)
      jsonObject.addProperty("message", data["Message"]?.asString)
      jsonObject.addProperty("imageUrl", data["ImageUrl"]?.asString)
      jsonObject.addProperty("voiceNoteUrl", data["VoiceNoteUrl"]?.asString)
      jsonObject.add("location", JsonObject().apply {
          addProperty("latitude", data["Latitude"]?.asString)
          addProperty("longitude", data["Longitude"]?.asString)
      })


      return jsonObject*/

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

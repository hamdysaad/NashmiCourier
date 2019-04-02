package com.mnasat.nashmi.courier.utilis

import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.data.Courier
import com.mnasat.nashmi.courier.socket.MessageResponse


object Parser {

    fun getCourierFromJson(jsonObject: JsonObject): Courier {
        val courier = Courier()
        courier.id = jsonObject.get("id").asString
        courier.name = jsonObject.get("name").asString
        courier.phoneNumber = jsonObject.get("phoneNumber").asString
        courier.profilePictureUrl = jsonObject.get("profilePictureUrl").asString
        courier.rating = jsonObject.get("rating").asDouble
        courier.isBusy = jsonObject.get("isBusy").asBoolean
        return courier
    }

    fun getChatMessageFromJson(jsonObject: JsonObject): MessageResponse {
        val messageResponse = MessageResponse()
        messageResponse.orderId = jsonObject.get("orderId").asString
        messageResponse.connectionId = jsonObject.get("connectionId").asString
        messageResponse.type = jsonObject.get("type").asInt

        when (messageResponse.type) {
            MessageResponse.TEXT -> {
                messageResponse.message = jsonObject.get("message").asString
            }
            MessageResponse.IMAGE -> {
                messageResponse.imageUrl = jsonObject.get("imageUrl").asString

            }
            MessageResponse.LOCATION -> {
                val locationObject = jsonObject.get("location").asJsonObject
                messageResponse.location!!.latitude = locationObject.get("latitude").asDouble
                messageResponse.location!!.longitude = locationObject.get("longitude").asDouble
            }
        }


        return messageResponse
    }

    fun getOrderStatusFromJson(jsonObject: JsonObject): Int {
        val currentSataus = jsonObject.get("status").asInt
        return currentSataus
    }



}
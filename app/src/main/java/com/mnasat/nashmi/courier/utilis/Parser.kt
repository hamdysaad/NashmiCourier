package com.mnasat.nashmi.courier.utilis

import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.data.Courier
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.*
import com.mnasat.nashmi.courier.socket.MessageResponse
import org.json.JSONObject


object Parser {

    fun getClientDataFromJson(jsonString: String): Response {

        val jsonObject: JSONObject? = JSONObject(jsonString)
        val response = Response()
        val user = User()
        val order = Order()
        val pickupLocationObj = PickupLocation()
        val dropOffLocationObj = DropOffLocation()
        var buyerInfo: JSONObject? = null
        if (jsonObject?.isNull("buyerInfo") !=null)
            buyerInfo = jsonObject.get("buyerInfo") as JSONObject

        user.fullName = buyerInfo?.get("fullName").toString()
        user.phoneNumber = buyerInfo?.get("phoneNumber").toString()
        user.profilePictureUrl = buyerInfo?.get("profilePictureUrl").toString()
        user.rate = buyerInfo?.get("rate")?.toString()?.toDouble()

        var pickupLocation: JSONObject? = null
        if (jsonObject?.get("pickupLocation") != null)
            pickupLocation = jsonObject.get("pickupLocation") as JSONObject
        val pickUpLong = pickupLocation?.get("longitude")
        val pickUpLat = pickupLocation?.get("latitude")

        pickupLocationObj.latitude = pickUpLat?.toString()?.toDouble()
        pickupLocationObj.longitude = pickUpLong?.toString()?.toDouble()

        val dropOffLocation = jsonObject?.get("dropOffLocation") as JSONObject
        val dropOffLat = dropOffLocation?.get("latitude")
        val dropOffLong = dropOffLocation?.get("longitude")
        dropOffLocationObj.latitude = dropOffLat?.toString()?.toDouble()
        dropOffLocationObj.longitude = dropOffLong?.toString()?.toDouble()

        /*val pickupGeoLocation = jsonObject?.get("pickupGeoLocation")
        val dropOffGeoLocation = jsonObject?.get("dropOffGeoLocation")*/

        val pickupGeoLocation = jsonObject?.get("pickupLocationDetails")
        val dropOffGeoLocation = jsonObject?.get("dropOffLocationDetails")

        val orderId = jsonObject?.get("id").toString()

        order.pickupLocation = pickupLocationObj
        order.dropOffLocation = dropOffLocationObj
        order.id = orderId

        order.pickupGeoLocation = pickupGeoLocation.toString()
        order.dropOffGeoLocation = dropOffGeoLocation.toString()

        response.user = user
        response.order = order

        return response
    }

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
        val currentStatus = jsonObject.get("status").asInt
        return currentStatus
    }


}
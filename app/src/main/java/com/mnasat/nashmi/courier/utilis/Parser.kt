package com.mnasat.nashmi.courier.utilis

import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.data.Courier
import com.mnasat.nashmi.courier.model.compensation.create.request.CompensationAttachment
import com.mnasat.nashmi.courier.model.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.model.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.model.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.model.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.model.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.*
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.model.queue.QueueItem
import com.mnasat.nashmi.courier.revamp.order.newItemDetails.NewItemDetailsModel
import com.mnasat.nashmi.courier.socket.MessageResponse
import com.mnasat.nashmi.courier.ui.compensation.bean.*
import com.mnasat.nashmi.courier.ui.supportChat.model.ReceiveMessageResponse
import com.mnasat.nashmi.courier.utilis.DateUtils.toTimeDate
import org.json.JSONArray
import org.json.JSONObject
import java.lang.reflect.Type


object Parser {

    fun extractError(jsonString: String?): String? {
        try {
            val jsonObject: JSONObject? = JSONObject(jsonString)
            val message = jsonObject?.get("message")?.toString()

            return if (!message.isNullOrEmpty())
                message
            else
                null
        } catch (e: Exception) {
            return null
        }
    }

    fun getClientDataFromJson(jsonString: String): Response {


        val jsonObject: JSONObject? = JSONObject(jsonString)
        val response = Response()
        val user = User()
        val order = Order()
        val items = ArrayList<Item>()
        val pickupLocationObj = PickupLocation()
        val dropOffLocationObj = DropOffLocation()

        //parse store Info
        if (jsonObject != null && !jsonObject.isNull("storeInfo")) {
            val store = Store()
            val storeInfo = jsonObject.get("storeInfo") as JSONObject
            store.fullName = storeInfo.getString("fullName")
            store.phoneNumber = storeInfo.getString("phoneNumber").toString()
            store.profilePictureUrl = storeInfo.getString("profilePictureUrl")
            store.rate = storeInfo.getDouble("rate")
            order.store = store
        }

        //parse user info
        var buyerInfo: JSONObject? = null
        if (jsonObject != null && !jsonObject.isNull("buyerInfo"))
            buyerInfo = jsonObject.get("buyerInfo") as JSONObject
        user.fullName = buyerInfo?.getString("fullName")
        user.phoneNumber = buyerInfo?.getString("phoneNumber").toString()
        user.profilePictureUrl = buyerInfo?.getString("profilePictureUrl")
        user.rate = buyerInfo?.getDouble("rate")
        response.user = user


        //parse Items
        val userItems = jsonObject?.getJSONArray("items") as JSONArray
        for (i in 0 until userItems.length()) {

            val item = userItems.getJSONObject(i)
            val orderId = item.getString("orderId")
            val name = item.getString("name")
            val quantity = item.getString("quantity")
            val imageUrl = item.getString("imageUrl")
            val note = item.getString("note")
            val isExtra = item.getBoolean("isExtra")
            val userItem = Item()
            userItem.orderId = orderId
            userItem.name = name
            userItem.quantity = quantity.toInt()
            userItem.imageUrl = imageUrl
            userItem.note = note
            userItem.extra = isExtra
            items.add(userItem)
        }
        order.items = items

        var pickupLocation: JSONObject? = null
        if (jsonObject.get("pickupLocation") != null)
            pickupLocation = jsonObject.get("pickupLocation") as JSONObject
        val pickUpLong = pickupLocation?.get("longitude")
        val pickUpLat = pickupLocation?.get("latitude")

        pickupLocationObj.latitude = pickUpLat?.toString()?.toDouble()
        pickupLocationObj.longitude = pickUpLong?.toString()?.toDouble()

        val dropOffLocation = jsonObject.get("dropOffLocation") as JSONObject
        val dropOffLat = dropOffLocation.get("latitude")
        val dropOffLong = dropOffLocation.get("longitude")
        dropOffLocationObj.latitude = dropOffLat.toString()?.toDouble()
        dropOffLocationObj.longitude = dropOffLong.toString()?.toDouble()


        val pickupLocationDetails = jsonObject.get("pickupLocationDetails")
        val pickupGeoLocation = jsonObject.get("pickupGeoLocation")
        val dropOffGeoLocation = jsonObject.get("dropOffGeoLocation")
        val dropOffLocationDetails = jsonObject.get("dropOffLocationDetails")
        val orderType = jsonObject.get("orderType").toString()
        val extraFee = jsonObject.get("extraFee").toString()
        val extraStoreFee = jsonObject.get("extraStoreFee").toString()
        val orderId = jsonObject.get("id").toString()

        order.pickupLocation = pickupLocationObj
        order.dropOffLocation = dropOffLocationObj
        order.id = orderId

        order.extraFee = extraFee.toDouble()
        order.extraStoreFee = extraStoreFee.toDouble()
        order.orderType = orderType
        order.pickupGeoLocation = pickupGeoLocation.toString()
        order.pickupLocationDetails = pickupLocationDetails.toString()
        order.dropOffGeoLocation = dropOffGeoLocation.toString()
        order.dropOffLocationDetails = dropOffLocationDetails.toString()
        response.order = order

        if (!jsonObject.getDouble("deliveryFee").isNaN()) {
            val price = jsonObject.getDouble("deliveryFee")
            response.price = price
            response.order.deliveryFee = price
        }
        if (!jsonObject.getDouble("distance").isNaN()) {
            val distance = jsonObject.getDouble("distance")
            response.distance = distance
            response.order.distance = distance
        }
        val orderNumber = jsonObject.get("orderNumber").toString()
        response.orderNumber = orderNumber
        FastSave.getInstance().saveString(ORDER_NUMBER, orderNumber)
        return response
    }

    fun getSupportChatMessageFromJson(jsonObject: JsonObject): ReceiveMessageResponse {
        val messageResponse = ReceiveMessageResponse()
        messageResponse.chatSessionId = jsonObject.get("chatSessionId")?.asString ?: ""
        messageResponse.chatSessionNumber = jsonObject.get("chatSessionNumber")?.asString ?: ""
        messageResponse.id = jsonObject.get("id")?.asString ?: ""
        messageResponse.meesageType = jsonObject.get("meesageType")?.asInt ?: 0
        messageResponse.senderType = jsonObject.get("senderType")?.asInt ?: 0
        messageResponse.messageDate = jsonObject.get("messageDate")?.asString ?: ""

        when (messageResponse.meesageType) {
            MessageResponse.TEXT -> {
                messageResponse.message = jsonObject.get("message").asString
            }
            MessageResponse.IMAGE -> {
                messageResponse.imageUrl = jsonObject.get("imageUrl").asString

            }
            MessageResponse.LOCATION -> {
                val locationObject = jsonObject.get("locationUrl").asJsonObject
                messageResponse.locationUrl!!.latitude = locationObject.get("latitude").asDouble
                messageResponse.locationUrl!!.longitude = locationObject.get("longitude").asDouble
            }
            MessageResponse.VOICE -> {
                messageResponse.voiceNoteUrl = jsonObject.get("voiceNoteUrl").asString
            }
        }


        return messageResponse
    }

    fun getOrdersListQueueFromJson(jsonString: String): ArrayList<Response> {
        val jsonArray: JSONArray = JSONArray(jsonString)
        val taskQueueList = ArrayList<Response>()
        var jsonObject: JSONObject? = null

        for (j in 0 until jsonArray.length()) {
            jsonObject = jsonArray.getJSONObject(j)
            val order = getClientDataFromJson(jsonObject.toString())
            taskQueueList.add(order)
        }

        return taskQueueList
    }

    fun getQueueItemFromJson(jsonObject: JsonObject): QueueItem {
        val item = QueueItem()
        item.id = jsonObject.get("id").asString
        item.deliveryFee = jsonObject.get("deliveryFee").asDouble
        item.pickupLocationDetails = jsonObject.get("pickupLocationDetails").asString
        item.distance = jsonObject.get("distance").asDouble
        item.extraFee = jsonObject.get("extraFee").asDouble
        item.extraStoreFee = jsonObject.get("extraStoreFee").asDouble
        item.orderType = jsonObject.get("orderType").asInt
        val pickup = jsonObject.get("pickupLocation").asJsonObject
        item.pickupLocation.latitude = pickup.get("latitude").asDouble
        item.pickupLocation.longitude = pickup.get("longitude").asDouble
        return item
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

    fun getChatMessageFromJson(jsonObject: JsonObject): MessageResponse? {

        val messageResponse = MessageResponse()

        try {
            messageResponse.orderId = getJsonString(jsonObject, "orderId")
            messageResponse.connectionId = getJsonString(jsonObject, "connectionId")
            messageResponse.type = getJsonInt(jsonObject, "type") ?: 0


            messageResponse.isDriver = jsonObject.get("isDriver")?.let { if (it is JsonNull) null else it.asBoolean }
                    ?: false
            messageResponse.messageDate = getJsonString(jsonObject, "messageDate") ?: ""
            messageResponse.senderName = getJsonString(jsonObject, "senderName")
            messageResponse.senderType = getJsonInt(jsonObject, "senderType")

            if (!jsonObject.get("senderImageUrl").isJsonNull)
                messageResponse.senderImageUrl = getJsonString(jsonObject, "senderImageUrl")



            when (messageResponse.type) {

                MessageResponse.TEXT -> {
                    messageResponse.message = getJsonString(jsonObject, "message")
                }
                MessageResponse.IMAGE -> {
                    messageResponse.imageUrl = getJsonString(jsonObject, "imageUrl")
                }
                MessageResponse.LOCATION -> {
                    val locationObject = jsonObject.get("location")?.let { if (it is JsonNull) null else it.asJsonObject }
                    messageResponse.location?.latitude = getJsonDouble(locationObject, "latitude")
                            ?: 0.0
                    messageResponse.location?.longitude = getJsonDouble(locationObject, "longitude")
                            ?: 0.0
                }
                MessageResponse.VOICE -> {
                    messageResponse.voiceNoteUrl = getJsonString(jsonObject, "voiceNoteUrl")
                }
            }

            return messageResponse
        } catch (ex: Exception) {
            ex.printStackTrace()
            return null
        }
    }

    private fun getJsonDouble(jsonObject: JsonObject?, s: String): Double? {
        return jsonObject?.get(s)?.let {
            if (it is JsonNull) null
            else it.asDouble

        }
    }


    private fun getJsonInt(jsonObject: JsonObject, s: String): Int? {
        return jsonObject.get(s)?.let {
            if (it is JsonNull) null
            else it.asInt

        }
    }

    private fun getJsonString(jsonObject: JsonObject, s: String): String? {
        return jsonObject.get(s)?.let {
            if (it is JsonNull) null
            else it.asString

        }
    }

    fun getListOfOrdersHitMap(response: OrdersHitMapResponse): MutableMap<String, LatLng> {
        val ordersPoints = mutableMapOf<String, LatLng>()
        response.response?.forEach {
            ordersPoints[it.orderId] = LatLng(it.latitude, it.longitude)
        }

        return ordersPoints
    }

    fun getOrderStatusFromJson(jsonObject: JsonObject): Int {
        return jsonObject.get("status").asInt

    }

    fun getOrderId(jsonObject: JsonObject): String {
        return jsonObject.get("orderId").asString

    }

    fun getPaymentType(jsonObject: JsonObject): Int {
        return jsonObject.get("paymentType").asInt

    }

    fun getCompensationQuestions(response: GetCompensationQuestionsResponse?): ArrayList<Question>? {
        val questions = arrayListOf<Question>()
        response!!.response.forEach {
            val question = Question()
            question.text = it.qTitle
            question.id = it.id
            questions.add(question)
        }
        return questions
    }

    fun getMyOrdersToday(response: MyOrdersTodayResponse?): ArrayList<OrderItem>? {
        val orders = arrayListOf<OrderItem>()
        response!!.response.forEach {
            val orderItem = OrderItem()
            orderItem.id = it.id
            orderItem.orderNumber = it.orderNumber
            orders.add(orderItem)
        }
        return orders
    }


    fun getCompensationsList(response: CompensationListResponse?): java.util.ArrayList<CompensationItem> {
        val compensations = arrayListOf<CompensationItem>()
        response!!.response.items.forEach {
            val item = CompensationItem()
            item.id = it.id
            item.compensationNumber = it.compensationNumber
            item.status = it.compensationStatus
            item.date = it.createdAt.toTimeDate()
            item.orderNumber = it.orderNumber
            compensations.add(item)
        }
        return compensations
    }

    fun getCompensationsPolicies(response: CompensationPoliciesResponse?): ArrayList<Policy>? {
        val policies = arrayListOf<Policy>()
        response!!.response.forEach {
            val policy = Policy()
            policy.id = it.id
            policy.policy = it.policy
            policies.add(policy)
        }
        return policies
    }

    fun getCompensationDetails(response: CompensationDetailsResponse?): CompensationItem? {

        val item = CompensationItem()
        try {
            item.id = response!!.response.id
            item.orderNumber = response.response.orderNumber
            item.status = response.response.compensationStatus
            item.type = response.response.compensationType
            item.orderNumber = response.response.orderNumber
            item.compensationNumber = response.response.compensationNumber
            item.notes = response.response.compensationNotes
            item.date = response.response.createdAt

            if (item.status == CompensationStatus.ACCEPTED)
                item.amount = response.response.amount

            if (item.status == CompensationStatus.REJECTED)
                item.rejectedNotes = response.response.rejectedNotes

            response.response.compensationItems.forEach {
                val question = Question()
                question.id = it.compensationQuestion.id
                question.answer = it.answer
                question.text = it.compensationQuestion.qTitle
                item.questions.add(question)
            }

            response.response.compensationAttachment.forEach {
                val image = CompensationImage()
                image.id = it.compensationAttachmentType
                image.imageUrl = it.imageUrl
                item.images.add(image)
            }


        } catch (e: Exception) {
        }

        return item
    }

    fun createCompensationRequest(compensation: CompensationItem): CreateCompensationRequest {

        val request = CreateCompensationRequest()
        request.compensationNotes = compensation.notes
        request.orderId = compensation.orderId
        request.orderNumber = compensation.orderNumber
        request.compensationType = compensation.type

        compensation.images.forEach { image ->
            val attachment = CompensationAttachment(image.id, image.base64)
            request.compensationAttachment.add(attachment)
        }

        compensation.questions.forEach { question ->
            val questionItem = com.mnasat.nashmi.courier.model.compensation.create.request.CompensationItem(
                    question.answer, question.id)
            request.compensationItems.add(questionItem)
        }

        return request

    }

    fun parseItemDetails(itemDetail: String): NewItemDetailsModel? {
        val type: Type = object : TypeToken<NewItemDetailsModel>() {}.type
        return try {
            Gson().fromJson(itemDetail, type)
        } catch (e: Exception) {
            NewItemDetailsModel()
        }
    }
}
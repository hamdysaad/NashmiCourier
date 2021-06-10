package com.mnasat.nashmi.courier.presentation.utiles

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.Gson
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.mnasat.nashmi.courier.model.MyCustomDropoff
import com.mnasat.nashmi.courier.model.compensation.create.request.CompensationAttachment
import com.mnasat.nashmi.courier.model.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.model.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.model.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.model.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.model.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.*
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.revamp.order.ItemDetailsModel
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.domain.models.responses.ReceiveMessageResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.DropOffLocation
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Order
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.PickupLocation
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toTimeDate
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

    fun handleOrderDropOff(dropoff: String): String?{
        val type: Type = object : TypeToken<MyCustomDropoff>() {}.type
        return try {
            (Gson().fromJson(dropoff, type) as? MyCustomDropoff)?.dropOffAddress
        }catch (e : Exception){
            dropoff
        }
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

    fun getListOfOrdersHitMap(response: OrdersHitMapResponse): MutableMap<String, ShgardiLatLng> {
        val ordersPoints = mutableMapOf<String, ShgardiLatLng>()


        response.response?.forEach {
            ordersPoints[it.orderId] = ShgardiLatLng(it.latitude, it.longitude)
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

    fun parseItemDetails(itemDetail: String): ItemDetailsModel? {
        val type: Type = object : TypeToken<ItemDetailsModel>() {}.type
        return try {
            Gson().fromJson(itemDetail, type)
        } catch (e: Exception) {
            ItemDetailsModel()
        }
    }
}
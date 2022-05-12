package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.socket.BaseSocketMethods
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject

class AddOrderToOrderQueueUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<OrderModel? , CourierSocket>(socket) {


    override fun parseJsonToModel(it: JsonObject?): OrderModel? {
       return try {
            Gson().fromJson(it, OrderModel::class.java)
        } catch (ex: Exception) {
            ex.printStackTrace()
           null
        }
    }

    override fun setSocketListener(
        socketSocketListener: (JsonObject?) -> Unit,
        socket: CourierSocket
    ) {
        socket.addToOrderQueueCallback = socketSocketListener
    }


}
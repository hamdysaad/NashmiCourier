package com.mnasat.nashmi.courier.domain.usecases.orders.socket

import com.google.gson.Gson
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.socket.BaseSocketMethods
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForceAssignedSocketListener @Inject constructor(socket: CourierSocket) :
    BaseSocketMethods<OrderModel?, CourierSocket>(socket) {

    override fun parseJsonToModel(it: Any?): OrderModel? {
        return try {
            val gson = Gson()
            gson.fromJson(gson.toJson(it), OrderModel::class.java)
        } catch (ex: Exception) {
            ex.printStackTrace()
            null
        }
    }

    override fun setSocketListener(
        socketSocketListener: (Any?) -> Unit,
        socket: CourierSocket
    ) {
        socket.forceAssignedCallback = socketSocketListener
    }


}
package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.socket.BaseSocketMethods
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject

class OrderDeliveredConfirmationUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<String? , CourierSocket>(socket) {


    override fun parseJsonToModel(it: JsonObject?): String? {
       return  try {
           it?.get("orderId")?.asString
       } catch (ex: Exception) {
           ex.printStackTrace()
           null
       }
    }

    override fun setSocketListener(
        socketSocketListener: (JsonObject?) -> Unit,
        socket: CourierSocket
    ) {
        socket.userOrderDeliveredConfirmationCallback = socketSocketListener
    }


}
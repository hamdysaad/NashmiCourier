package com.mnasat.nashmi.courier.domain.usecases.orders

import com.shgardi.socket.BaseSocketMethods
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderCanceledUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<String? , CourierSocket>(socket) {


    override fun parseJsonToModel(it: Any?): String? {
       return  try {
          it?.toString()
       } catch (ex: Exception) {
           ex.printStackTrace()
           null
       }
    }

    override fun setSocketListener(
        socketSocketListener: (Any?) -> Unit,
        socket: CourierSocket
    ) {
        socket.orderedCanceledCallback = socketSocketListener
        socket.orderCanceledByDriverCallback = socketSocketListener
    }


}
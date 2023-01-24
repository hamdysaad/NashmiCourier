package com.mnasat.nashmi.courier.domain.usecases.orders.socket

import com.shgardi.socket.BaseSocketMethods
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.Reusable
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderPaidSocketListener @Inject constructor(socket: CourierSocket) : BaseSocketMethods<String? , CourierSocket>(socket) {


    override fun parseJsonToModel(it: Any?): String? {
       return  try {
           val gson = Gson()
           val jsonObject =  gson.fromJson(gson.toJson(it), JsonObject::class.java)
           jsonObject?.get("orderId")?.asString
       } catch (ex: Exception) {
           ex.printStackTrace()
           null
       }
    }

    override fun setSocketListener(
        socketSocketListener: (Any?) -> Unit,
        socket: CourierSocket
    ) {
        socket.userOrderPaidConfirmationCallback = socketSocketListener
    }



}
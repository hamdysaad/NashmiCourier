package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.socket.BaseSocketMethods
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AddToHitMapUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<Map<String?, ShgardiLatLng>?, CourierSocket>(socket) {

    override fun parseJsonToModel(it: Any?): Map<String?, ShgardiLatLng>?? {
        return try {
            val gson = Gson()
            val jsonObject =  gson.fromJson(gson.toJson(it), JsonObject::class.java)
            val orderId = jsonObject?.get("orderId")?.asString
            val latitude = jsonObject?.get("latitude")?.asDouble ?: 0.0
            val longitude = jsonObject?.get("longitude")?.asDouble ?: 0.0
            mutableMapOf(orderId to ShgardiLatLng(latitude, longitude))
        } catch (ex: Exception) {
            ex.printStackTrace()
            null
        }
    }

    override fun setSocketListener(
        socketSocketListener: (Any?) -> Unit,
        socket: CourierSocket
    ) {
        socket.addToHitMapCallback = socketSocketListener
    }


}
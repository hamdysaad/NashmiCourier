package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.socket.BaseSocketMethods
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject

class AddToHitMapUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<Map<String?, ShgardiLatLng>?, CourierSocket>(socket) {

    override fun parseJsonToModel(it: JsonObject?): Map<String?, ShgardiLatLng>?? {
        return try {
            val orderId = it?.get("orderId")?.asString
            val latitude = it?.get("latitude")?.asDouble ?: 0.0
            val longitude = it?.get("longitude")?.asDouble ?: 0.0
            mutableMapOf(orderId to ShgardiLatLng(latitude, longitude))
        } catch (ex: Exception) {
            ex.printStackTrace()
            null
        }
    }

    override fun setSocketListener(
        socketSocketListener: (JsonObject?) -> Unit,
        socket: CourierSocket
    ) {
        socket.addToHitMapCallback = socketSocketListener
    }


}
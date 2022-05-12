package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import base.shgardi.basestructure.socket.BaseSocketMethods
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.socket.CourierSocket
import javax.inject.Inject

class ReceiveIsSuspendedUseCase @Inject constructor(socket: CourierSocket) : BaseSocketMethods<IsCourierSuspended? , CourierSocket>(socket) {


    override fun parseJsonToModel(it: JsonObject?): IsCourierSuspended? {
       return try {
            Gson().fromJson(it, IsCourierSuspended::class.java)
        } catch (ex: Exception) {
            ex.printStackTrace()
           null
        }
    }

    override fun setSocketListener(
        socketSocketListener: (JsonObject?) -> Unit,
        socket: CourierSocket
    ) {
        socket.isCourierSuspendedCallback = socketSocketListener
    }


}
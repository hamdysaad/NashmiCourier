package com.mnasat.nashmi.courier.socket

import base.shgardi.basestructure.socket.BaseSocket
import base.shgardi.basestructure.socket.SocketMethodListener
import com.google.gson.JsonObject
import javax.inject.Inject

class CourierSocket @Inject constructor(): BaseSocket() {


    override fun getMethodsListeners(): MutableList<Pair<SocketMethodListener, () -> ((JsonObject) -> Unit)?>> {
        return super.getMethodsListeners()
    }


}
package base.shgardi.basestructure.socket

import base.shgardi.basestructure.data_layer.Resource

fun interface SocketConnectionListener {
    suspend fun onConnected(resource : Resource<Boolean>)
}
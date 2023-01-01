package base.shgardi.basestructure.socket

import base.shgardi.basestructure.data_layer.Resource

interface SocketService  {

    suspend fun invoke(event : String, param : Any) : Resource<Boolean>
}
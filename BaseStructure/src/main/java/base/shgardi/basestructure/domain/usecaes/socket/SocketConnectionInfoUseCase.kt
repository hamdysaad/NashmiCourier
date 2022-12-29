package base.shgardi.basestructure.domain.usecaes.socket

import base.shgardi.basestructure.socket.*
import com.google.gson.Gson
import com.google.gson.JsonObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketConnectionInfoUseCase @Inject constructor(
    socket: BaseSocket
) : BaseSocketMethods<String? , BaseSocket>(socket) {


    override fun setSocketListener(socketSocketListener: (Any?) -> Unit, socket: BaseSocket) {
        socket.connectionInfoListener = socketSocketListener
    }

    override fun parseJsonToModel(it: Any?): String? {
        return try {
            val gson = Gson()
            val json  = gson.toJson(it)
            json.toString()
        }catch (ex : Exception){
            ex.printStackTrace()
            null
        }
    }

}
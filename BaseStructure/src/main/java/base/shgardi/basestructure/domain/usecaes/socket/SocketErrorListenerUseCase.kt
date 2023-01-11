package base.shgardi.basestructure.domain.usecaes.socket

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.domain.models.SocketErrorModel
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.socket.*
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class SocketErrorListenerUseCase @Inject constructor(
    socket: BaseSocket,
    val refreshTokenUseCase: RefreshTokenUseCase,
    val socketConnectionUseCase: SocketConnectionUseCase
) : BaseSocketMethods<SocketErrorModel?, BaseSocket>(socket) {

    private var invocationTransaction: (suspend () -> Resource<Boolean>?)? = null

    override fun parseJsonToModel(it: Any?): SocketErrorModel? {
        val gson = Gson()
        val jsonObject = gson.toJson(it)
        return SocketErrorModel.toSocketErrorHandler(jsonObject.toString())
    }

    override fun setSocketListener(socketSocketListener: (Any?) -> Unit, socket: BaseSocket) {
        socket.socketErrorListener = socketSocketListener
    }

    @Synchronized
    override fun notifyObservers(data: SocketErrorModel?) {
        CoroutineScope(Dispatchers.IO).launch {
            super.notifyObservers(data)
            if (data?.isUnAuthorized() == true) {
                val refreshResult = refreshTokenUseCase.invoke().map { it != null }
                if (refreshResult.data == true) {
                    socketConnectionUseCase.reconnectSocket()
                    getReInvoke()?.invoke()
                }
                setOnInvoke(null)
            }else
                super.notifyObservers(data)
        }
    }

    fun setOnInvoke(callback: (suspend () -> Resource<Boolean>)?) {
        this.invocationTransaction = callback
    }

    private fun getReInvoke() = invocationTransaction

}
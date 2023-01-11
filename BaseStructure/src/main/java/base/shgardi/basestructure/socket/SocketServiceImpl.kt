package base.shgardi.basestructure.socket

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketConnectionUseCase
import base.shgardi.basestructure.domain.usecaes.socket.SocketErrorListenerUseCase
import com.google.gson.Gson
import kotlinx.coroutines.*
import timber.log.Timber
import javax.inject.Inject

class SocketServiceImpl @Inject constructor(
    private val baseSocket: BaseSocket,
    private val socketConnectionUseCase: SocketConnectionUseCase,
    private val socketErrorListenerUseCase: SocketErrorListenerUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase
) : SocketService {

    private var isInvokingJob: Job? = null
    private var isInvoking = false
    override suspend fun invoke(event: String, param: Any): Resource<Boolean> {
        while (socketConnectionUseCase.isConnecting()) delay(200L)
        while (isInvoking) delay(200L)
        while (refreshTokenUseCase.isRefreshingToken()) delay(200L)
        setInvoking(true)
        var retryCount = 1
        val max = 3
        var resource: Resource<Boolean>
        val returnCallback: (Resource<Boolean>) -> Resource<Boolean> = {
            setInvoking(false)
            socketErrorListenerUseCase.stateFlow.value = null
            it
        }
        socketErrorListenerUseCase.setOnInvoke { invoke(event, param) }
        do {
            resource = try {
                Timber.e("invokeing... Method $event parameter : ${Gson().toJson(param)}")
                baseSocket.invoke(event, param)
                Timber.e("invoke done")
                retryCount = max
                Timber.e("invokeing success Method $event parameter : ${Gson().toJson(param)}")
                Resource.success(true)
            } catch (ex: Exception) {
                
                ex.printStackTrace()
                Resource.error(ex.message)
            }

            if (resource.status == Status.SUCCESS) {
                retryCount = max
            } else if (resource.status == Status.ERROR) {
                retryCount++
                reconnect()
            }
        } while (retryCount < max)

        return returnCallback(resource)
    }

    private suspend fun reconnect() {
        Timber.e("reconnect socket isConnecting = ${socketConnectionUseCase.isConnecting()}")
        while (socketConnectionUseCase.isConnecting()) delay(200L)
        socketConnectionUseCase.reconnectSocket()
    }

    private fun setInvoking(b: Boolean) {
        isInvoking = b
        if (b) {
            isInvokingJob?.cancel()
            isInvokingJob = CoroutineScope(Dispatchers.IO).launch {
                delay(30 * 100L)
                isInvoking = false
            }
        }
    }
}
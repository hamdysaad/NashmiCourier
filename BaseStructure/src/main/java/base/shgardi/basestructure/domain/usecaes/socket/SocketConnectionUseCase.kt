package base.shgardi.basestructure.domain.usecaes.socket

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base.utiles.networkconnection.ConnectivityLiveData
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.socket.BaseSocket
import base.shgardi.basestructure.socket.InvalidAccessTokenException
import base.shgardi.basestructure.socket.InvalidSocketUrlException
import base.shgardi.basestructure.socket.UnAuthorizedException
import base.shgardi.basestructure.utils.isInternetConnected
import com.microsoft.signalr.OnClosedCallback
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocketConnectionUseCase @Inject constructor(
    private val app: App,
    private val socket: BaseSocket,
    private val auth: ShgardiAuthenticate,
    private val refreshTokenUseCase: RefreshTokenUseCase
) {

    private var scope: Job? = null
    private var connectionResourceJob: Job? = null
    private var connectionResource: Resource<Boolean>? = null

    private fun initObserveAuthAndNetwork() {
        CoroutineScope(Dispatchers.Main).launch {
            observeAuthentication()
            observeNetworkState()
        }
        initSocketConnectLoop()
    }

    private fun initSocketConnectLoop() {
        if (socket.enableTryConnection()) {
            scope?.cancel()
            scope = CoroutineScope(Dispatchers.IO).launch {
                while (true) {
                    delay(10 * 1000L)
                    connectSocket()
                }
            }
        }
    }

    private var onClosedCallback = OnClosedCallback {
        onSocketConnectionClosed(it)
    }

    private fun onSocketConnectionClosed(it: java.lang.Exception?) {
        Timber.e("onSocketConnectionClosed , $it")
        reconnect()
    }

    fun connect(dispatcher: CoroutineDispatcher = Dispatchers.IO) = flow {
        emit(Resource.loading())
        val connection = connectSocket()
        emit(connection)
        initObserveAuthAndNetwork()
    }.flowOn(dispatcher)

    private fun observeNetworkState() {
        ConnectivityLiveData(app).observeForever {
            Timber.e("ConnectivityLiveData , $it")
            if (it.isConnected) {
                reconnect()
            }
        }
    }

    private fun observeAuthentication() {
        auth.getOnAuthenticatedAbservable().observeForever {
            Timber.e("auth observer , $it")
            reconnect()
        }
    }

    fun reconnect() {
        CoroutineScope(Dispatchers.IO).launch {
            while (isConnecting()) delay(200L)
            connectSocket()
        }
    }

    suspend fun reconnectSocket() {
        while (isConnecting()) delay(200L)
        disConnect()
        connectSocket()
    }

    fun connectSocket() = synchronized(this) {
        runBlocking {
            val max = 3
            var retry = 1
            var resource: Resource<Boolean>

            Timber.e("connectionResource ${getConnectResource()}")
            while (isConnecting()) {
                Timber.e("isConnecting ${isConnecting()}")
                delay(200L)
            }
            //set loading
//            setConnectionResource(Resource.loading())
            if (isConnected()) {
                setConnectionResource(Resource.success(true))
                return@runBlocking getConnectResource()
            }

            if (auth.isLoggedIn().not()) {
                setConnectionResource(Resource.error(null))
                return@runBlocking getConnectResource()
            }

            do {
                resource = try {
                    val socketUrl = app.getSocketUrl()
                    val token = auth.getAccessToken()
                    socket.connect(socketUrl, token)
                    addOnSocketClosed()
                    Resource.success(true)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                    when (ex) {
                        is InvalidSocketUrlException -> return@runBlocking Resource.error(ex.message)
                        is InvalidAccessTokenException -> return@runBlocking Resource.error(ex.message)
                        is UnAuthorizedException -> return@runBlocking Resource.error(ex.message)
                        else -> Resource.error(ex.message)
                    }
                }

                if (resource.status == Status.SUCCESS)
                    retry = max

                if (resource.status == Status.ERROR) {
                    resource = refreshToken()
                    if (resource.status == Status.ERROR)
                        retry = max
                    else
                        retry++
                }
                Timber.e("retry : $retry , max : $max")
            } while (retry < max)

            setConnectionResource(resource)
            resource
        }
    }

    private fun setConnectionResource(resource: Resource<Boolean>) {
        connectionResource = resource
        if (resource.status == Status.LOADING) {
            connectionResourceJob?.cancel()
            connectionResourceJob = CoroutineScope(Dispatchers.IO).launch {
                delay(30 * 1000L)
                connectionResource = Resource.error(null)
            }
        }
    }

    private fun isConnected() = socket.isConnected()

    private fun addOnSocketClosed() {
        socket.addOnSocketClosedListener(onClosedCallback)
    }

    suspend fun refreshToken(): Resource<Boolean> {
        if (isInternetConnected(app).not()) return Resource.error(null)
        return refreshTokenUseCase.invoke().map { it?.accessToken?.isNotEmpty() == true }
    }

    fun disConnect() {
        connectionResource = null
        socket.disConnect()
    }

    fun isConnecting(): Boolean {
        Timber.e("socket is connecting = ${socket.isConnecting()}")
        Timber.e("socket is connecting isRefreshingToken = ${refreshTokenUseCase.isRefreshingToken()}")
        return socket.isConnecting() || refreshTokenUseCase.isRefreshingToken()
    }

    private fun getConnectResource() = connectionResource

}
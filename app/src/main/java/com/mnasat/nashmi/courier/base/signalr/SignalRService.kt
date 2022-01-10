package com.mnasat.nashmi.courier.base.signalr

import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.base.NashmiApplication
import com.mnasat.nashmi.courier.base.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants.SOCKET_URL
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_TAG
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.KoinComponent
import org.koin.core.inject
import timber.log.Timber

open class SignalRService : KoinComponent {


    var onSocketErrorHandler: ((JsonObject) -> Unit)? = null

    val auth by inject<Auth>()

    val unAuthorizeIntercepter by inject<UnAuthorizeIntercepter>()


    var isSoketError: Boolean = false


    var soketError: JsonObject? = null

    private var hubConnection: com.microsoft.signalr.HubConnection? = null

    val receivedOrder by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val receiveMessage by lazy { MutableSharedFlow<MessageResponse?>(0, extraBufferCapacity = 10) }
    val storePickupConfirmation by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val StoreNotConfirmedPickup by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val orderStatusUpdated by lazy {
        MutableSharedFlow<Resource<OrderModel?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val orderHitMap by lazy { PublishSubject.create<JsonObject?>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject?>() }
    val isCourierSuspended by lazy { MutableSharedFlow<IsCourierSuspended?>(0, extraBufferCapacity = 10) }
    val orderDismissed by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderedCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val driverChanged by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val storeOrderCanceled by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderDropOffUpdated by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val invoiceIssued by lazy {
        MutableSharedFlow<Resource<JsonObject?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject?>() }
    val closeOrderBySystem by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject?>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject?>() }
    val removeOrderFromListQueue by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }
    val itemAddedToListQueue by lazy { MutableSharedFlow<JsonObject?>(0, extraBufferCapacity = 10) }
    val addToOrderQueue by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val addToHitMap by lazy {
        MutableSharedFlow<MutableMap<String, LatLng>?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val driverAcceptedOrder by lazy {
        MutableSharedFlow<Resource<Boolean?>>(
                0,
                extraBufferCapacity = 10
        )
    }
    val userOrderDeliveredConfirmation by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val userOrderPaymentTypeUpdated by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val userOrderPaidConfirmation by lazy {
        MutableSharedFlow<JsonObject?>(
                0,
                extraBufferCapacity = 10
        )
    }
    val socketErrorHandler by lazy { MutableSharedFlow<String?>(0, extraBufferCapacity = 10) }


    companion object {
        val connected = SingleLiveEvent<Boolean>()
        private var instance: SignalRService? = null
        var connectionId: String = ""

        //start service from any activity
        @Synchronized
        fun getInstance(): SignalRService? {
            if (instance == null) {
                Timber.e("getInstance")
                instance = SignalRService()
                instance?.reconnect()
            }
            return instance
        }

    }

    open fun getConnId(): String? {
        return connectionId
    }

    internal inline fun <reified T> subscribe(event: String, callback: Action1<T>) {
        hubConnection?.on(event, callback, T::class.java)
        Timber.e("subscribe=$event")
    }


    fun remove(event: String) {
        Timber.e("remove method  $event")
        hubConnection?.remove(event)

    }

    @Synchronized
    fun invokeMethod(
            event: String,
            parameters: Any,
            onSuccess: () -> Unit,
            onError: (String?) -> Unit
    ) {

        Timber.e("invokeing... Method $event parameter : ${Gson().toJson(parameters)}")
        isSoketError = false
        soketError = null


        runBlocking(Dispatchers.IO) {

            CoroutineScope(Dispatchers.IO).launch {
                try {

                    if (hubConnection?.connectionState == HubConnectionState.DISCONNECTED)
                        return@launch

                    hubConnection?.invoke(event, parameters)
                            ?.doOnComplete {


                                if (isObjectNotReference(soketError)) {
                                    onError.invoke(
                                            Gson().fromJson(
                                                    soketError,
                                                    SocketErrorHandler::class.java
                                            )?.message
                                    )
                                    return@doOnComplete
                                }

                                if (!isConnected() || isUnauthorized(soketError)) {
                                    refreshToken(
                                            onSuccess = {
                                                CoroutineScope(Dispatchers.IO).launch {
                                                    openSocket(0) {
                                                        invokeMethod(event, parameters, onSuccess, onError)
                                                    }
                                                }
                                            },
                                            onFailed = {
                                                onError.invoke(
                                                        Gson().fromJson(
                                                                soketError,
                                                                SocketErrorHandler::class.java
                                                        )?.message
                                                )
                                            }
                                    )
                                    return@doOnComplete
                                }

                                onSuccess.invoke()
                                Timber.e("invokeing success Method $event parameter : ${Gson().toJson(parameters)}")

                            }
                            ?.doOnError {
                                Timber.e("invokeing error $it Method $event parameter : ${Gson().toJson(parameters)}")
                                onError.invoke(Gson().fromJson(soketError, base.shgardi.basestructure.base.utiles.signalR.SocketErrorHandler::class.java)?.message)
                            }
                            ?.subscribe()


                } catch (ex: Exception) {
                    ex.printStackTrace()
                    openSocket(0,
                            onConnected = {
                                invokeMethod(event, parameters, onSuccess, onError)
                            },
                            onError = {
                                onError(null)
                            }
                    )
                }
            }
        }

    }

    internal fun subscribeAction1Object(event: String, callback: Action1<Any>) {
        hubConnection?.on(event, callback, Any::class.java)
        Timber.e("subscribe=$event")
    }

    @Synchronized
    fun openSocket(count: Int = 0, onError: (() -> Unit)? = null , onConnected: (() -> Unit)? = null) {

        if (count > 20) {
            onError?.invoke()
            return
        }

        if (auth.isLoggedIn().not()) return

        Timber.e("openSocket")

        try {
            hubConnection = HubConnectionBuilder.create(getSocketUrl())
                    .withAccessTokenProvider(Single.just(auth.getAccessToken()))
                    .shouldSkipNegotiate(true)
                    .build()


            listenMethods()

            Timber.e("connecting...")
            hubConnection?.start()?.blockingAwait()

            if (isConnected()) {

                /*ON CONNECTION CLOSED*/
                hubConnection?.onClosed {

                    Timber.e("connection closed")
                    it?.printStackTrace()
                    Timber.e("Exception message  ${it?.message}")
                    Timber.e("Exception ${Gson().toJson(it)}")

                    connected.postValue(false)

                    onExceptionConnection(it)
                }

                Timber.e("connected")
                connected.postValue(true)
                onConnected?.invoke()

            } else if (count < 20)
                openSocket(count + 1, onConnected)

        } catch (e: Exception) {
            e.printStackTrace()
            Timber.e("Exception message  ${e.message}")
            Timber.e("Exception ${Gson().toJson(e)}")

            if (count < 20) onExceptionConnection(e, count + 1)
        }
    }

    open fun getSocketUrl(): String? {
        return SOCKET_URL
    }

    open fun listenMethods() {
        initialListener()
    }

    @Synchronized
    fun onExceptionConnection(it: java.lang.Exception?, count: Int = 0) {
        Timber.e("onExceptionConnection")
        Timber.e("onExceptionConnection ${soketError.toString()}")
        try {
            if (it?.message?.contains("401 Unauthorized") == true /*|| it?.message?.contains("transport") == true*/) {
                Timber.e("401")
                refreshToken(
                        onSuccess = {
                            CoroutineScope(Dispatchers.IO).launch { openSocket(count) }
                        })
            } else
                CoroutineScope(Dispatchers.IO).launch { openSocket(count) }
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }

    private fun refreshToken(onSuccess: (Auth?) -> Unit, onFailed: (() -> Unit)? = null) {
        unAuthorizeIntercepter.callRefreshAuthData(onSuccess, onFailed)
    }


    private fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }

    @Synchronized
    fun invokeMethod(
            event: String,
            parameters: Any,
            onSuccess: () -> Unit,
            onError: (String?) -> Unit,
            count: Int = 0
    ) {

        Timber.e("invokeing... Method $event parameter : ${Gson().toJson(parameters)}")

        isSoketError = false
        soketError = null


        runBlocking(Dispatchers.IO) {

            CoroutineScope(Dispatchers.IO).launch {

                try {

                    onSocketErrorHandler = {

                    }

                    hubConnection?.invoke(event, parameters)?.blockingAwait()

                    if (!isInvokeError()) {
                        Timber.e(
                                "$SOCKET_TAG invoke Successfully : $event parameter : ${
                                    Gson().toJson(
                                            parameters
                                    )
                                }"
                        )
                        onSuccess.invoke()
                        return@launch
                    } else {


                        if (count > 10) {
                            onError.invoke(
                                    Gson().fromJson(
                                            soketError,
                                            SocketErrorHandler::class.java
                                    )?.message
                            )
                            return@launch
                        }


                        if (isObjectNotReference(soketError)) {
                            reconnect()
                            invokeMethod(event, parameters, onSuccess, onError, count + 1)
                            return@launch
                        }

                        if (!isConnected() || isUnauthorized(soketError)) {
                            refreshToken(
                                    onSuccess = {
                                        GlobalScope.launch(Dispatchers.IO) { openSocket() }
                                        invokeMethod(event, parameters, onSuccess, onError, count + 1)
                                    },
                                    onFailed = {
                                        onError.invoke(
                                                Gson().fromJson(
                                                        soketError,
                                                        SocketErrorHandler::class.java
                                                )?.message
                                        )
                                    }
                            )
                            return@launch
                        }


                        openSocket()
                        invokeMethod(event, parameters, onSuccess, onError, count + 1)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    Timber.e("$SOCKET_TAG  ${e.localizedMessage}")
                    Timber.e("$SOCKET_TAG socket not connected : $event")

                    if (count > 10) {
                        onError.invoke(null)
                        return@launch
                    }

                    openSocket()
                    invokeMethod(event, parameters, onSuccess, onError, count + 1)
                }

            }
        }

    }

    private fun isObjectNotReference(soketError: JsonObject?): Boolean {
        try {
            return Gson().fromJson(soketError, SocketErrorHandler::class.java)?.errorType == 2
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

        return false
    }

    private fun isUnauthorized(soketError: JsonObject?): Boolean {
        try {
            return Gson().fromJson(soketError, SocketErrorHandler::class.java)?.errorType == 0
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

        return false
    }

    private fun isInvokeError(): Boolean {
        return isSoketError
    }

    fun reconnect() {
        GlobalScope.launch(Dispatchers.IO) {
            instance?.openSocket()
        }
    }

    fun stopSocket() {
        hubConnection?.stop()
    }

}

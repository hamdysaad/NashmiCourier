package com.mnasat.nashmi.courier.base.signalr

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.distinctUntilChanged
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
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_TAG
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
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

    val receivedOrder by lazy { SingleLiveEvent<OrderModel?>() }
    val receiveMessage by lazy { SingleLiveEvent<MessageResponse?>() }
    val storePickupConfirmation by lazy { SingleLiveEvent<String?>() }
    val StoreNotConfirmedPickup by lazy { SingleLiveEvent<JsonObject?>() }
    val orderStatusUpdated by lazy { SingleLiveEvent<Resource<OrderModel?>>() }
    val orderHitMap by lazy { PublishSubject.create<JsonObject?>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject?>() }
    val orderDismissed by lazy { SingleLiveEvent<String?>() }
    val orderedCanceled by lazy { SingleLiveEvent<String?>() }
    val driverChanged by lazy { SingleLiveEvent<String?>() }
    val storeOrderCanceled by lazy { SingleLiveEvent<String?>() }
    val orderDropOffUpdated by lazy { SingleLiveEvent<String?>() }
    val invoiceIssued by lazy { SingleLiveEvent<Resource<JsonObject?>>() }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject?>() }
    val closeOrderBySystem by lazy { SingleLiveEvent<String?>() }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject?>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject?>() }
    val removeOrderFromListQueue by lazy { SingleLiveEvent<String?>() }
    val itemAddedToListQueue by lazy { SingleLiveEvent<JsonObject?>() }
    val addToOrderQueue by lazy { SingleLiveEvent<OrderModel?>() }
    val addToHitMap by lazy { SingleLiveEvent<MutableMap<String, LatLng>?>() }
    val driverAcceptedOrder by lazy { SingleLiveEvent<Resource<Boolean?>>() }
    val userOrderDeliveredConfirmation by lazy { SingleLiveEvent<JsonObject?>() }
    val userOrderPaymentTypeUpdated by lazy { SingleLiveEvent<JsonObject?>() }
    val userOrderPaidConfirmation by lazy { SingleLiveEvent<JsonObject?>() }
    val socketErrorHandler by lazy { SingleLiveEvent<String?>() }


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
            GlobalScope.launch(Dispatchers.IO) {
                if (hubConnection?.connectionState == HubConnectionState.DISCONNECTED)
                    return@launch

                hubConnection?.invoke(event, parameters)?.doOnComplete {
                    onSuccess.invoke()
                }?.doOnError {
                    onError.invoke(
                        Gson().fromJson(
                            soketError,
                            base.shgardi.basestructure.base.utiles.signalR.SocketErrorHandler::class.java
                        )?.message
                    )
                }?.subscribe()

                if (isObjectNotReference(soketError)) {

                    onError.invoke(
                        Gson().fromJson(
                            soketError,
                            SocketErrorHandler::class.java
                        )?.message
                    )
                    return@launch
                }

                if (!isConnected() || isUnauthorized(soketError)) {
                    refreshToken(
                        onSuccess = {
                            GlobalScope.launch(Dispatchers.IO) { openSocket() }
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


            }
        }

    }

    internal fun subscribeAction1Object(event: String, callback: Action1<Any>) {
        hubConnection?.on(event, callback, Any::class.java)
        Timber.e("subscribe=$event")
    }

    @Synchronized
    fun openSocket(count: Int = 0) {
        if (!isInternetConnected(context = NashmiApplication.context)) return

        if (count > 20) return

        if (auth.getAccessToken().isNullOrEmpty()) return

        if (isConnected()) return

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

            } else if (count < 20)
                openSocket(count + 1)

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
                        GlobalScope.launch(Dispatchers.IO) { openSocket(count) }
                    })

            } else GlobalScope.launch(Dispatchers.IO) { openSocket(count) }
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

            GlobalScope.launch(Dispatchers.IO) {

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

package com.mnasat.nashmi.courier.service.signalr

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App_base.auth.Auth
import base.shgardi.basestructure.App_base.auth.AuthData
import base.shgardi.basestructure.App_base.data.UnAuthorizeIntercepter
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.service.signalr.extenstions.subscribeConnectionInfo
import com.mnasat.nashmi.courier.service.signalr.extenstions.subscribeSocketError
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.*
import org.koin.core.KoinComponent
import org.koin.core.inject
import timber.log.Timber

class SignalRService : KoinComponent {


    var onSocketErrorHandler: ((JsonObject) -> Unit)? = null

    val auth by inject<Auth>()

    val unAuthorizeIntercepter by inject<UnAuthorizeIntercepter>()


    var isSoketError: Boolean = false


    var soketError: JsonObject? = null

    private var hubConnection: com.microsoft.signalr.HubConnection? = null

    val receivedOrder by lazy { MutableLiveData<OrderModel?>() }
    val receiveMessage by lazy { MutableLiveData<JsonObject?>() }
    val orderStatusUpdated by lazy { MutableLiveData<Resource<OrderModel?>>() }
    val orderHitMap by lazy { PublishSubject.create<JsonObject?>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject?>() }
    val orderDismissed by lazy { MutableLiveData<String?>() }
    val orderedCanceled by lazy { MutableLiveData<String?>() }
    val storeOrderCanceled by lazy { MutableLiveData<String?>() }
    val invoiceIssued by lazy { MutableLiveData<Resource<JsonObject?>>() }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject?>() }
    val closeOrderBySystem by lazy { MutableLiveData<String?>() }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject?>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject?>() }
    val removeOrderFromListQueue by lazy { MutableLiveData<String?>() }
    val itemAddedToListQueue by lazy { MutableLiveData<JsonObject?>() }
    val addToOrderQueue by lazy { MutableLiveData<OrderModel?>() }
    val addToHitMap by lazy { MutableLiveData<MutableMap<String, LatLng>?>() }
    val driverAcceptedOrder by lazy { MutableLiveData<Resource<Boolean?>>() }
    val userOrderDeliveredConfirmation by lazy { MutableLiveData<JsonObject?>() }
    val userOrderPaymentTypeUpdated by lazy { MutableLiveData<JsonObject?>() }
    val userOrderPaidConfirmation by lazy { MutableLiveData<JsonObject?>() }


    companion object {
        val connected = MutableLiveData<Boolean>()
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


    fun sendMessage(event: String, parameters: Any) {

        FailedMessage.event = event
        FailedMessage.parameters = parameters

        try {
            if (hubConnection?.connectionState == HubConnectionState.CONNECTED) {
                hubConnection?.invoke(event, parameters)
                Timber.e("$SOCKET_TAG invoke Successfully : $event")
            } else {
                openSocket()
            }
        } catch (e: RuntimeException) {
            onInvokeError(e)
        }
    }


    private fun onInvokeError(e: RuntimeException) {
        e.printStackTrace()
        Timber.e("$SOCKET_TAG invoke failed")
        openSocket()
    }


    private fun sendFailedMessageIfFound() {
        if (FailedMessage.event.isEmpty()) {
            return
        }

        if (hubConnection?.connectionState == HubConnectionState.CONNECTED)
            hubConnection?.invoke(FailedMessage.event, FailedMessage.parameters)
        FailedMessage.clear()
    }


    internal inline fun <reified T> subscribe(event: String, callback: Action1<T>) {

        hubConnection?.on(event, callback, T::class.java)
        Timber.e("subscribe=$event")

    }


    fun remove(event: String) {
        Timber.e("remove method  $event")
        hubConnection?.remove(event)

    }


    internal fun subscribeAction1Object(event: String, callback: Action1<Any>) {
        hubConnection?.on(event, callback, Any::class.java)
        Timber.e("subscribe=$event")
    }

    @Synchronized
    fun openSocket() {

        if (auth.getAccessToken().isNullOrEmpty()) return

        if(isConnected()) return

        Timber.e("openSocket")
        try {
            hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                    .withAccessTokenProvider(Single.just(auth.getAccessToken()))
                    .shouldSkipNegotiate(true)
                    .build()


            initialListener()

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

            } else openSocket()

        } catch (e: Exception) {
            e.printStackTrace()
            Timber.e("Exception message  ${e.message}")
            Timber.e("Exception ${Gson().toJson(e)}")

            onExceptionConnection(e)
        }
    }

    @Synchronized
    fun onExceptionConnection(it: java.lang.Exception?) {
        Timber.e("onExceptionConnection")
        Timber.e("onExceptionConnection ${soketError.toString()}")
        try {


            /*if(isUnauthorized(soketError)){
                refreshToken(
                        onSuccess = {
                            openSocket()
                        })
            }else openSocket()*/

            if (it?.message?.contains("401 Unauthorized") == true /*|| it?.message?.contains("transport") == true*/) {
                Timber.e("401")
                refreshToken(
                        onSuccess = {
                            openSocket()
                        })

            } else openSocket()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }

    }

    private fun refreshToken(onSuccess: (AuthData?) -> Unit, onFailed: (() -> Unit)? = null) {
        unAuthorizeIntercepter.callRefreshAuthData(onSuccess, onFailed)
    }


    private fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }

    @Synchronized
    fun invokeMethod(event: String, parameters: Any, onSuccess: () -> Unit, onError: (String?) -> Unit, count: Int = 0) {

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
                        Timber.e("$SOCKET_TAG invoke Successfully : $event parameter : ${Gson().toJson(parameters)}")
                        onSuccess.invoke()
                        return@launch
                    } else {

                        if (!isConnected() || isUnauthorized(soketError)) {
                            refreshToken(
                                    onSuccess = {
                                        openSocket()
                                        invokeMethod(event, parameters, onSuccess, onError, count + 1)
                                    },
                                    onFailed = {
                                        onError.invoke(Gson().fromJson(soketError, SocketErrorHandler::class.java)?.message)
                                    }
                            )
                            return@launch
                        }

                        if (count > 10) {
                            onError.invoke(Gson().fromJson(soketError, SocketErrorHandler::class.java)?.message)
                            return@launch
                        }

                        openSocket()
                        invokeMethod(event, parameters, onSuccess, onError, count + 1)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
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

    private fun isUnauthorized(soketError: JsonObject?): Boolean {
        try {
            return Gson().fromJson(soketError, SocketErrorHandler::class.java)?.type == 0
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

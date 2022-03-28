package com.mnasat.nashmi.courier.base.signalr

import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.utiles.signalr.SignalRService
import base.shgardi.basestructure.base.utiles.signalr.SocketErrorHandler
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.microsoft.signalr.HubConnectionBuilder
import com.mnasat.nashmi.courier.base.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import timber.log.Timber

open class CourierSignalRService(val app : App?) : SignalRService(), KoinComponent {

    override val tryCount: Int
        get() = 5

    var conntectingOpening = false
    var onSocketErrorHandler: ((JsonObject) -> Unit)? = null
    var soketError: JsonObject? = null
    val receivedOrder by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
    val forceAssigned by lazy { MutableSharedFlow<OrderModel?>(0, extraBufferCapacity = 10) }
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

    override suspend fun openSocket(count: Int, onError: (() -> Unit)?, onConnected: (() -> Unit)?) {
        Timber.e("openSocket count : $count")
        Timber.e("openSocket auth.isLoggedIn().not() : ${auth.isLoggedIn().not()}")
        val url = getSocketUrl()

        Timber.e("openSocket url : $url")

        if (count > tryCount) {
            onError?.invoke()
            conntecting = false
            conntectingOpening = false
            return
        }

        if (isLoggedIn().not()) {
            onError?.invoke()
            conntecting = false
            conntectingOpening = false
            return
        }

        if(conntectingOpening) return

        conntectingOpening = true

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
                    conntectingOpening = false
                    Timber.e("connection closed")
                    it?.printStackTrace()
                    Timber.e("Exception message  ${it?.message}")
                    Timber.e("Exception ${Gson().toJson(it)}")
                    onExceptionConnection(it, count, onError, onConnected)
                }

                Timber.e("connected")
                onConnected?.invoke()
                conntecting = false
                conntectingOpening = false
            } else if (count < tryCount) {
                conntectingOpening = false
                openSocket(count + 1, onConnected)
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Timber.e("Exception message  ${e.message}")
            Timber.e("Exception ${Gson().toJson(e)}")
            conntectingOpening = false
            onExceptionConnection(e, count, onError, onConnected)
        }
    }

    fun reconnect() {
        Timber.e("reconnect")
        connectToSocket()
    }


    override fun invokeMethod(event: String, parameters: Any, onSuccess: () -> Unit, onError: (String?) -> Unit , count: Int) {
        Timber.e("invokeMethod event : $event")
        Timber.e("invokeing... $count , Method $event parameter : ${Gson().toJson(parameters)}")
        isSoketError = false
        socketError = null

        if (count > tryCount) {
            onError("Can't invoke")
            return
        }

        if(conntectingOpening) return

        CoroutineScope(Dispatchers.IO).launch {
            try {
                hubConnection!!.invoke(event, parameters)
                    ?.doOnComplete {

                        if (isObjectNotReference(socketError)) {
                            onError.invoke(
                                Gson().fromJson(
                                    socketError,
                                    SocketErrorHandler::class.java
                                )?.message
                            )
                            return@doOnComplete
                        }

                        if (isUnauthorized(socketError)) {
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
                                            socketError,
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
                        onError.invoke(Gson().fromJson(socketError, SocketErrorHandler::class.java)?.message)
                    }
                    ?.subscribe()


            } catch (ex: Exception) {
                ex.printStackTrace()
                openSocket(
                    count = count+1,
                    onConnected = {
                        invokeMethod(event, parameters, onSuccess, onError, count+1)
                    },
                    onError = { onError.invoke("Can't connect to socket") }
                )
            }
        }
    }

    override fun onExceptionConnection(it: Exception?, count: Int, onError: (() -> Unit)?, onConnected: (() -> Unit)?) {
        Timber.e("onExceptionConnection count : $count")

        try {
            if (it?.message?.contains("401 Unauthorized") == true /*|| it?.message?.contains("transport") == true*/) {
                Timber.e("401")
                refreshToken(
                    onSuccess = {
                        CoroutineScope(Dispatchers.IO).launch {
                            openSocket(
                                count + 1,
                                onError,
                                onConnected
                            )
                        }
                    },
                    onFailed = {
                        CoroutineScope(Dispatchers.IO).launch {
                            openSocket(
                                count + 1,
                                onError,
                                onConnected
                            )
                        }
                    })
            } else
                CoroutineScope(Dispatchers.IO).launch {
                    openSocket(
                        count + 1,
                        onError,
                        onConnected
                    )
                }
        }
        catch (ex: java.lang.Exception) {
            ex.printStackTrace()
            CoroutineScope(Dispatchers.IO).launch { openSocket(count + 1, onError, onConnected) }
        }
    }

    override fun stopSocket() {
        Timber.e("stopSocket")
        conntectingOpening = false
        super.stopSocket()
    }

    override fun connectToSocket() {
        Timber.e("connectToSocket")
//        if(isConnected()) return
        super.connectToSocket()
    }

    override fun getSocketUrl(): String {
        return app?.getSocketUrl() ?: ""
    }

    companion object {
        val connected = SingleLiveEvent<Boolean>()
        private var instance : CourierSignalRService? = null
        var connectionId: String = ""

        //start service from any activity
        @Synchronized
        fun getInstance(app: App) = instance ?:  CourierSignalRService(app)
    }

    override fun listenMethods() {
        super.listenMethods()
        initialListener()
    }

}

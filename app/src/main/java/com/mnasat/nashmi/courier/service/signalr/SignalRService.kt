package com.mnasat.nashmi.courier.service.signalr

import android.util.Log
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.Resource
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.refreshAccessToken
import com.mnasat.nashmi.courier.service.signalr.enums.SocketMethodListener
import com.mnasat.nashmi.courier.service.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.service.signalr.extenstions.subscribeConnectionInfo
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.syncRefreshToken
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import kotlinx.coroutines.*
import timber.log.Timber


/*
*
2020-07-16 22:48:48.511 3868-4170/com.mnasat.nashmi.courier E/testSocket: ADD_TO_HIT_MAP listener={"orderId":"c41896b7-0820-40cc-bac6-c321aaa91c9b","latitude":29.971616744995117,"longitude":31.247035980224609}
2020-07-16 22:48:48.525 3868-4170/com.mnasat.nashmi.courier E/testSocket: ITEM_ADDED_TO_LIST_QUEUE listener={"orderId":"c41896b7-0820-40cc-bac6-c321aaa91c9b","latitude":29.971616744995117,"longitude":31.247035980224609}
2020-07-16 22:48:48.537 3868-4170/com.mnasat.nashmi.courier E/testSocket: ADD_TO_ORDER_QUEUE listener={"id":"c41896b7-0820-40cc-bac6-c321aaa91c9b","pickupLocationDetails":"Al Wahy","pickupLocation":{"latitude":29.971616744995117,"longitude":31.247035980224609},"distance":0.75599998235702515,"deliveryFee":14.0,"extraFee":0.0,"extraStoreFee":0.0,"orderType":1,"finalTotal":14.0}
2020-07-16 22:48:48.546 3868-3868/com.mnasat.nashmi.courier V/orderQueueTest: ADD_TO_ORDER_QUEUE
2020-07-16 22:48:48.556 3868-4170/com.mnasat.nashmi.courier E/testSocket: RECEIVED_ORDER listener={"id":"c41896b7-0820-40cc-bac6-c321aaa91c9b","pickupLocation":{"latitude":29.971616744995117,"longitude":31.247035980224609},"pickupLocationDetails":"Al Wahy","pickupGeoLocation":"Misr Helwan Agriculture Rd, Maadi, Cairo Governorate, Egypt","dropOffLocation":{"latitude":29.977958679199219,"longitude":31.244537353515625},"dropOffLocationDetails":"Masr - Helwan Agriculture Rd, Al Isaweyah, El Basatin, Cairo Governorate, Egypt","dropOffGeoLocation":"Masr - Helwan Agriculture Rd, Al Isaweyah, El Basatin, Cairo Governorate, Egypt","imageBase64String":null,"imageUrl":null,"promoCode":null,"buyerInfo":{"id":"8691a521-9102-4ced-b1f9-28150a8d3f0f","fullName":"Hamza","phoneNumber":"+201012341234","profilePictureUrl":"UsersProfileImages/5506c860-32ad-4f11-982c-512d9269e244.jpg","rate":0.0},"storeInfo":null,"items":[{"orderId":"c41896b7-0820-40cc-bac6-c321aaa91c9b","name":"jvjvj","quantity":1,"imageUrl":"","note":null,"isExtra":false,"extraPrice":0.0,"isFromCatalog":false}],"distance":0.75599998235702515,"orderNumber":"2007162348WCVU","deliveryFee":14.0,"deliveryFeeAfterDiscount":14.0,"notes":"","extraFee":0.0,"extraStoreFee":0.0,"orderType":1,"paymentType":1,"areaId":10,"areaOfWorkId":2,"buyerId":"8691a521-9102-4ced-b1f9-28150a8d3f0f","storeId":null,"orderStatus":2}
2020-07-16 22:48:48.561 3868-3868/com.mnasat.nashmi.courier V/orderQueueTest: ADD_TO_ORDER_QUEUE
2020-07-16 22:48:48.565 3868-3868/com.mnasat.nashmi.courier I/chatty: uid=10552(com.mnasat.nashmi.courier) identical 3 lines
2020-07-16 22:48:48.566 3868-3868/com.mnasat.nashmi.courier V/orderQueueTest: ADD_TO_ORDER_QUEUE
* */

class SignalRService {

    var isSoketError: Boolean = false

    private var socketStatus: SocketStatus? = null

    private var hubConnection: com.microsoft.signalr.HubConnection? = null

    val receivedOrder by lazy { MutableLiveData<OrderModel?>() }

    val receiveMessage by lazy { MutableLiveData<JsonObject>() }

    val orderStatusUpdated by lazy { MutableLiveData<Resource<OrderModel?>>() }

    val orderHitMap by lazy { PublishSubject.create<JsonObject>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject>() }

    val orderDismissed by lazy { MutableLiveData<String?>() }
    val orderedCanceled by lazy { MutableLiveData<String?>() }

    val storeOrderCanceled by lazy { MutableLiveData<String?>() }
    val invoiceIssued by lazy { MutableLiveData<Resource<JsonObject?>>() }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject>() }
    val closeOrderBySystem by lazy { MutableLiveData<String?>() }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject>() }
    val removeOrderFromListQueue by lazy { MutableLiveData<String?>() }
    val itemAddedToListQueue by lazy { MutableLiveData<JsonObject?>() }
    val addToOrderQueue by lazy { MutableLiveData<OrderModel?>() }
    val addToHitMap by lazy { MutableLiveData<MutableMap<String, LatLng>?>() }
    val driverAcceptedOrder by lazy { MutableLiveData<Resource<Boolean?>>() }
    val userOrderDeliveredConfirmation by lazy { MutableLiveData<JsonObject>() }
    val userOrderPaymentTypeUpdated by lazy { PublishSubject.create<JsonObject>() }
    val userOrderPaidConfirmation by lazy { MutableLiveData<JsonObject>() }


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
                GlobalScope.launch(Dispatchers.IO) {
                    instance?.openSocket()
                }
            }

            return instance
        }

    }

    /*private fun initConnection() {


        initHubConnection()

        subscribe(SocketMethodListener.CONNECTION_INFO.method, Action1 { infoObject: JsonObject? ->

            Timber.e("$SOCKET_TAG ${SocketMethodListener.CONNECTION_INFO.method} ${Gson().toJson(infoObject)}")

            try {
                connectionId = infoObject?.get("connectionId")!!.asString
            } catch (ex: java.lang.Exception) {
                ex.printStackTrace()
                openSocket()
            }
        })

        openSocket()
    }*/

    private fun initHubConnection() {
        hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                .shouldSkipNegotiate(true)
                .build()

        hubConnection?.keepAliveInterval = 500  // 1000 seconds
        hubConnection?.serverTimeout = 10000000      // 1000 seconds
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
        Log.e(SOCKET_TAG, "subscribe=$event")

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

        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNullOrEmpty()) return

//        runBlocking {
//            GlobalScope.launch(Dispatchers.IO) {
//                suspend {
        Timber.e("openSocket")
        try {
            hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                    .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                    .shouldSkipNegotiate(true)
                    .build()

            hubConnection?.keepAliveInterval =  500//10000000  // 1000 seconds
            hubConnection?.serverTimeout = 10000000      // 1000 seconds

            subscribeConnectionInfo()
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
            } else
                openSocket()

        } catch (e: Exception) {
            e.printStackTrace()
            Timber.e("Exception message  ${e.message}")
            Timber.e("Exception ${Gson().toJson(e)}")

            onExceptionConnection(e)
        }
//                }

//            }
//        }
    }

    @Synchronized
    fun onExceptionConnection(it: java.lang.Exception?) {
        Timber.e("onExceptionConnection")
        if (it?.message?.contains("401") == true || it?.message?.contains("transport") == true) {
            Timber.e("401 or transport")

//            runBlocking {
//                GlobalScope.launch(Dispatchers.IO) {
                    syncRefreshToken()
                    openSocket()
//                }
//            }


        } else openSocket()
    }


    private fun isConnected(): Boolean {
        return hubConnection?.connectionState == HubConnectionState.CONNECTED
    }


    fun closeSocket() {
        hubConnection?.stop()
    }


    @Synchronized
    fun invokeMethod(event: String, parameters: Any, onSuccess: () -> Unit, onError: (String?) -> Unit, count: Int = 0) {

        Timber.e("invokeing... Method $event parameter : ${Gson().toJson(parameters)}")

        isSoketError = false

        runBlocking {

            GlobalScope.launch(Dispatchers.IO) {


        try {

            hubConnection?.invoke(event, parameters)?.blockingAwait()

            if (!isInvokeError()) {
                Timber.e("$SOCKET_TAG invoke Successfully : $event parameter : ${Gson().toJson(parameters)}")
                onSuccess.invoke()
                return@launch
            } else {

                if (count > 10) {
                    onError.invoke(null)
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

    private fun isInvokeError(): Boolean {
        return isSoketError
    }

}

package com.mnasat.nashmi.courier.service.signalr

import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.utilis.ISSUE_INVOICE
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject
import java.util.concurrent.TimeUnit


class SignalRService {

    private var mListener: SocketInterface? = null

    private lateinit var hubConnection: com.microsoft.signalr.HubConnection

    val receivedOrder by lazy { PublishSubject.create<JsonObject>() }
    val receiveMessage by lazy { PublishSubject.create<JsonObject>() }
    val socketError by lazy { PublishSubject.create<JsonObject>() }
    val orderStatusUpdated by lazy { PublishSubject.create<JsonObject>() }
    val orderHitMap by lazy { PublishSubject.create<JsonObject>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject>() }
    val orderDismissed by lazy { PublishSubject.create<String>() }
    val orderedCanceled by lazy { PublishSubject.create<Any>() }
    val storeOrderCanceled by lazy { PublishSubject.create<JsonObject>() }
    val invoiceIssued by lazy { PublishSubject.create<JsonObject>() }
    val invoiceIssuedUpdated by lazy { PublishSubject.create<JsonObject>() }
    val closeOrderBySystem by lazy { PublishSubject.create<JsonObject>() }
    val orderReassignedBySupport by lazy { PublishSubject.create<JsonObject>() }
    val receiveListQueue by lazy { PublishSubject.create<JsonObject>() }
    val removeOrderFromListQueue by lazy { PublishSubject.create<JsonObject>() }
    val itemAddedToListQueue by lazy { PublishSubject.create<JsonObject>() }
    val addToOrderQueue by lazy { PublishSubject.create<JsonObject>() }
    val addToHitMap by lazy { PublishSubject.create<JsonObject>() }
    val driverAcceptedOrder by lazy { PublishSubject.create<Boolean>() }
    val userOrderDeliveredConfirmation by lazy { PublishSubject.create<JsonObject>() }
    val userOrderPaymentTypeUpdated by lazy { PublishSubject.create<JsonObject>() }
    val userOrderPaidConfirmation by lazy { PublishSubject.create<JsonObject>() }


    companion object {
        val connected = MutableLiveData<Boolean>()
        var instance: SignalRService? = null
        var connectionId: String = ""

        //start service from any activity
        @Synchronized
        fun createInstance() {
            if (instance == null) {
                instance = SignalRService()
                instance?.openSocket()
            }
        }


    }

    fun setListener(listener: SocketInterface) {
        mListener = listener
    }


    fun sendMessage(event: String, parameters: Any) {

        FailedMessage.event = event
        FailedMessage.parameters = parameters

        try {
            if (hubConnection.connectionState == HubConnectionState.CONNECTED) {
                hubConnection.invoke(event, parameters)
                Log.e(SOCKET_TAG, "invoke Successfully : $event")
                if (mListener != null && event == ISSUE_INVOICE)
                    mListener?.onSocketInvokeSuccess()
            } else {
                if (mListener != null)
                    mListener?.onSocketInvokeFailed()
                openSocket()
            }
        } catch (e: RuntimeException) {
            onInvokeError(e)
        }
    }

    private fun onInvokeError(e: RuntimeException) {
        if (mListener != null)
            mListener?.onSocketInvokeFailed()
        e.printStackTrace()
        Log.e(SOCKET_TAG, "invoke failed")
        openSocket()
    }


    private fun sendFailedMessageIfFound() {
        if (FailedMessage.event.isEmpty()) {
            return
        }

        if (hubConnection.connectionState == HubConnectionState.CONNECTED)
            hubConnection.invoke(FailedMessage.event, FailedMessage.parameters)
        FailedMessage.clear()
    }


    internal inline fun <reified T> subscribe(event: String, callback: Action1<T>) {

        hubConnection.on(event, callback, T::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")

    }


    internal fun subscribeAction1Object(event: String, callback: Action1<Object>) {
        hubConnection.on(event, callback, Object::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }


    @Synchronized
    fun openSocket() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") == "") return

        hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                .shouldSkipNegotiate(true)
                .build()


//        hubConnection.keepAliveInterval = 500 // 1000 seconds
//        hubConnection.serverTimeout = 10000000      // 1000 seconds

        try {
            hubConnection.start().retry(100).delay(5000, TimeUnit.MILLISECONDS).blockingAwait()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        hubConnection.onClosed {
            Log.e(SOCKET_TAG, "connection closed")
//            openSocket()
            connected.postValue(false)
        }
        connected.postValue(true)
        initialListener()

    }

    fun closeSocket() {
        try {
            if (hubConnection.connectionState == HubConnectionState.CONNECTED)
                hubConnection.stop()
        } catch (e: Exception) {

        }
    }

    interface SocketInterface {
        fun onSocketInvokeSuccess()
        fun onSocketInvokeFailed()
    }

}

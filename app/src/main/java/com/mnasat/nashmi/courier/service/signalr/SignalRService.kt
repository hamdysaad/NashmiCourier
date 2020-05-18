package com.mnasat.nashmi.courier.service.signalr

import android.annotation.SuppressLint
import android.content.Intent
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.signalr.extenstions.initialListener
import com.mnasat.nashmi.courier.ui.supportChat.socket.extenstions.initialListener
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.isInternetConnected
import io.reactivex.Single
import io.reactivex.subjects.PublishSubject


class SignalRService : LifecycleService() {


    private lateinit var hubConnection: com.microsoft.signalr.HubConnection

    val receivedOrder by lazy { PublishSubject.create<JsonObject>() }
    val receiveMessage by lazy { PublishSubject.create<JsonObject>() }
    val orderStatusUpdated by lazy { PublishSubject.create<JsonObject>() }
    val orderHitMap by lazy { PublishSubject.create<JsonObject>() }
    val orderDecline by lazy { PublishSubject.create<JsonObject>() }
    val orderDismissed by lazy { PublishSubject.create<JsonObject>() }
    val orderedCanceled by lazy { PublishSubject.create<JsonObject>() }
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


    companion object {
        val connected = MutableLiveData<Boolean>()
        var instance: SignalRService? = null
        var connectionId: String = ""

        //start service from any activity
        fun startSignalRService() {
            try {
                val socketServiceIntent = Intent(context, SignalRService::class.java)
                context.startService(socketServiceIntent)
            } catch (e: Exception) {
            }

        }
    }

    override fun onCreate() {
        super.onCreate()
    }


    @SuppressLint("MissingSuperCall")
    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
        } catch (e: Exception) {
        }

        Log.e(SOCKET_TAG, "service destroyed")

    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        instance = this
        openSocket()
        return START_NOT_STICKY
    }


    fun sendMessage(event: String, parameters: Any) {
        FailedMessage.event = event
        FailedMessage.parameters = parameters

        try {
            if (hubConnection.connectionState == HubConnectionState.CONNECTED) {
                hubConnection.invoke(event, parameters)
                Log.e(SOCKET_TAG, "invoke Successfully : $event")
            }
        } catch (e: RuntimeException) {
            onInvokeError(e)
        }
    }

    private fun onInvokeError(e: RuntimeException) {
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


    internal fun subscribe(event: String, callback: Action1<JsonObject>) {

        hubConnection.on(event, callback, JsonObject::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")

    }


    internal fun subscribeAction1Object(event: String, callback: Action1<Object>) {
        hubConnection.on(event, callback, Object::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }

    internal fun restartService() {
        if (!isInternetConnected(NashmiApplication.instance?.applicationContext!!))
            return
        stopSelf()
        startSignalRService()

    }

    @Synchronized
    private fun openSocket() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") == "") return

        hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                .build()


        hubConnection.keepAliveInterval = 10000000  // 1000 seconds
        hubConnection.serverTimeout = 10000000      // 1000 seconds

        try {
            hubConnection.start().blockingAwait()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        hubConnection.onClosed {
            Log.e(SOCKET_TAG, "connection closed")
            openSocket()
            connected.postValue(false)
        }
        connected.postValue(true)
        initialListener()

    }

}

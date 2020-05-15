package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.system.Os.socket
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.microsoft.signalr.Action
import com.microsoft.signalr.Action1
import com.microsoft.signalr.HubConnectionBuilder
import com.microsoft.signalr.HubConnectionState
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SOCKET_URL
import com.mnasat.nashmi.courier.socket.CONNECTION_INFO
import com.mnasat.nashmi.courier.socket.INVALID_TOKEN
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.mnasat.nashmi.courier.utilis.isInternetConnected
import io.reactivex.Single
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit


class SignalRService : LifecycleService() {


    private lateinit var hubConnection: com.microsoft.signalr.HubConnection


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


    fun subscribe(event: String, callback: Action1<JsonObject>) {
        hubConnection.on(event, callback, JsonObject::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }

    fun subscribe(event: String, callback: Action) {
        hubConnection.on(event, callback)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }

    fun subscribeString(event: String, callback: Action1<String>) {
        hubConnection.on(event, callback, String::class.java)
        Log.e(SOCKET_TAG, "subscribe=$event")
    }


    private fun subscribeConnectionInfo() {

        hubConnection.on(CONNECTION_INFO, { infoObject: JsonObject ->
            Log.e(SOCKET_TAG, "$infoObject")
            connectionId = infoObject.get("connectionId").asString
        }, JsonObject::class.java)

    }

    private fun subscribeSocketError() {
        hubConnection.on(SOCKET_ERROR, { infoObject: JsonObject ->
            val errorType = infoObject.get("errorType").asInt
            if (errorType == INVALID_TOKEN) {
                GlobalScope.launch(Dispatchers.Main) {
                    refreshAccessToken()
                    restartService()
                }
            }
        }, JsonObject::class.java)
    }

    private fun restartService() {
        if (!isInternetConnected(NashmiApplication.instance?.applicationContext!!))
            return
        stopSelf()
        startSignalRService()

    }

    @Synchronized
    private fun openSocket() {
        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") == "") return
        if (!this::hubConnection.isInitialized)
            hubConnection = HubConnectionBuilder.create(SOCKET_URL)
                    .withAccessTokenProvider(Single.just(FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")))
                    .build()


        val start = hubConnection.start()
        start.doOnError { Log.e(SOCKET_TAG, "socket error" + it.printStackTrace()) }
        start.doOnEvent { Log.e(SOCKET_TAG, "socket error" + it.printStackTrace()) }



        hubConnection.keepAliveInterval = 100000
        hubConnection.onClosed {
            Log.e(SOCKET_TAG, "connection closed")
            openSocket()
            connected.postValue(false)
        }




        sendFailedMessageIfFound()
        subscribeConnectionInfo()
        subscribeSocketError()

        connected.postValue(true)

//        Handler(Looper.getMainLooper()).postDelayed({
//            Log.e(SOCKET_TAG, if (hubConnection.connectionState === HubConnectionState.CONNECTED) "connection connected" else "connection error")
//            connected.postValue(hubConnection.connectionState === HubConnectionState.CONNECTED)
//        }, 3000)

    }

}

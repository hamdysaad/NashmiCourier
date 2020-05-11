package com.mnasat.nashmi.courier.ui.supportChat.socket

import android.annotation.SuppressLint
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls.SUPPORT_SOCKET_URL
import com.mnasat.nashmi.courier.service.FailedMessage
import com.mnasat.nashmi.courier.service.refreshAccessToken
import com.mnasat.nashmi.courier.socket.INVALID_TOKEN
import com.mnasat.nashmi.courier.socket.SOCKET_TAG
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.utilis.CONNECTION_INFO
import com.mnasat.nashmi.courier.utilis.SOCKET_ERROR
import com.mnasat.nashmi.courier.utilis.SoundUtils
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import com.smartarmenia.dotnetcoresignalrclientjava.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@SuppressLint("Registered")
class SupportChatSocketService : LifecycleService(), HubConnectionListener {


    private lateinit var connectivityReceiver: SocketConnectivityReceiver
    private lateinit var connection: HubConnection
    var isConnected: Boolean = false

    companion object {
        var instance: SupportChatSocketService? = null
        val connected = MutableLiveData<Boolean>()
        var connectionId: String = ""
    }

    override fun onCreate() {
        super.onCreate()
        connectivityReceiver = SocketConnectivityReceiver()

    }


    @SuppressLint("MissingSuperCall")
    override fun onBind(intent: Intent): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            connection.disconnect()
        } catch (e: Exception) {
        }
        Log.e(SOCKET_TAG, "service destroyed")

        unregisterReceiver(connectivityReceiver)
    }

    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        instance = this
        doConnectSocket()
        return START_NOT_STICKY
    }

    fun sendMessage(event: String, parameters: Any) {
        FailedMessage.event = event
        FailedMessage.parameters = parameters

        try {
            connection.invoke(event, parameters)
            SoundUtils.playSendChatMessageSound()
            Log.e(SOCKET_TAG, "invoke Successfully")
        } catch (e: RuntimeException) {
            onInvokeError(e)
        }
    }

    private fun onInvokeError(e: RuntimeException) {
        e.printStackTrace()
        Log.e(SOCKET_TAG, "invoke failed")
        restartService()
    }

    private fun subscribeSocketError() {
        connection.subscribeToEvent(SOCKET_ERROR) {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            if (errorType == INVALID_TOKEN) {
                GlobalScope.launch(Dispatchers.Main) {
                    refreshAccessToken()
                    restartService()
                }
            }

        }
    }

    override fun onConnected() {
        isConnected = true
        connected.postValue(true)
        sendFailedMessageIfFound()
        Log.e(SOCKET_TAG, "socket connected")
    }

    private fun sendFailedMessageIfFound() {
        if (FailedMessage.event.isEmpty()) {
            return
        }

        connection.invoke(FailedMessage.event, FailedMessage.parameters)
        FailedMessage.clear()

    }

    override fun onMessage(message: HubMessage?) {
        message!!.arguments
    }

    override fun onDisconnected() {
        isConnected = false
        Log.e(SOCKET_TAG, "socket disConnected")

    }

    override fun onError(exception: java.lang.Exception?) {
    }


    fun subscribe(event: String, eventListener: HubEventListener) {
        connection.subscribeToEvent(event, eventListener)
    }


    @Synchronized
    private fun doConnectSocket() {
        try {
            if (!this::connection.isInitialized) {
                val accessToken = FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
                connection = WebSocketHubConnectionP2(SUPPORT_SOCKET_URL, "Bearer $accessToken")
                connectSocket()
                listenBroadcastNetworkChangeListener()
            } else if (!connection.isConnected) {
                connectSocket();
            }
        } catch (e: java.lang.Exception) {
        }
    }

    private fun listenBroadcastNetworkChangeListener() {
        //Do register after 2sec to connection is prepare
        Handler().postDelayed({
            //listen on internet connectivity
            registerReceiver(connectivityReceiver, IntentFilter("android.net.conn.CONNECTIVITY_CHANGE"))
            connectivityReceiver.isConnect.observe(this, Observer { isConnect ->
                if (isConnect) {
                    doConnectSocket()
                }
            })
        }, 2000)
    }

    private fun connectSocket() {
        connection.connect()
        connection.addListener(this)
        subscribeConnectionInfo()
        subscribeSocketError()

    }


    private fun subscribeConnectionInfo() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            connectionId = infoObject!!.get("connectionId").asString
            Log.e(SOCKET_TAG, "connectionId=$connectionId")


        }
        connection.subscribeToEvent(CONNECTION_INFO, eventListener)
    }

    fun restartService() {
        stopSelf()
        startSupportChatSocketService()
    }
}

//start service from any activity
fun startSupportChatSocketService() {
    val socketServiceIntent = Intent(context, SupportChatSocketService::class.java)
    context.startService(socketServiceIntent)
}
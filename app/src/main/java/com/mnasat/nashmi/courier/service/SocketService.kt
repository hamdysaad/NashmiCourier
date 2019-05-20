package com.mnasat.nashmi.courier.service

import android.app.*
import android.content.Intent
import android.util.Log
import android.os.*
import android.support.v4.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import android.content.ComponentName
import android.content.ServiceConnection
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.ResponseListener
import com.smartarmenia.dotnetcoresignalrclientjava.*
import retrofit2.Response
import java.lang.Exception

class SocketService : Service(), HubConnectionListener {
    private val myBinder = LocalBinder()
    var mainActivity: MainActivity? = null
    var connection: HubConnection? = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
    private var event: String? = null
    private var parameters: Any? = null
    val SOCKET_TAG = "testSocket"
    private var socketServiceRepo: SocketServiceRepo = SocketServiceRepo()


    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        val SERVER_URL = "http://stage.nashmi.co/socket"
        var TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        var instance: SocketService? = null

        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                instance = (service as LocalBinder).getService()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                instance = null
            }
        }
    }

    fun subscribe(event: String, eventListener: HubEventListener) {
        connection?.subscribeToEvent(event, eventListener)
    }

    fun sendMessage(event: String, parameters: Any) {
        this.event = event
        this.parameters = parameters
        try {
            if (!isSocketConnected) {
                reconnect()
            } else {
                connection?.invoke(this.event, this.parameters)
            }
            Log.d("CustomLocationService", "" + event)
        } catch (e: RuntimeException) {
            e.printStackTrace()
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty())
//                reconnect()
//            refreshToken()
            else {
                stopSelf()
                logOut()
            }
        }
    }

    override fun onConnected() {
        Log.d("Socket Service", "connected")
        isSocketConnected = true
        if (event != null && parameters != null) {
            sendMessage(event!!, parameters!!)
        }
        updateDriverLocation()
        subscribeSocketError()
        thread = Thread(UpdateLocationThread(baseContext, firstLat!!, firstLong!!))
        thread?.start()
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        isSocketConnected = false
        Log.d("Socket Service", "disconnected")
        subscribeSocketError()
        thread?.interrupt()
    }

    override fun onError(exception: Exception?) {
        Log.e("CustomLocationService", "Socket Exception Error")

        exception!!.printStackTrace()

        /*
        isSocketConnected = false
        if (NetworkingUtils.isNetworkConnected) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                callingRefreshTokenApi()
            }
        }*/
    }


    internal inner class ConnectSocket : Runnable {
        override fun run() {
            connection!!.connect()
        }
    }

    fun setActivity(parent: MainActivity) {
        mainActivity = parent
    }

    inner class LocalBinder : Binder() {
        fun getService(): SocketService {
            return this@SocketService
        }
    }

    override fun onBind(intent: Intent): IBinder {
        return myBinder
    }

    var firstLat: Double? = null
    var firstLong: Double? = null
    private lateinit var notificationManager: NotificationManagerCompat
    private var thread: Thread? = null
    var sendDriverLocationModel = SendDriverLocationModel()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val b = intent?.extras
        firstLat = b?.getDouble(USER_CURRENT_LAT)
        firstLong = b?.getDouble(USER_CURRENT_LONG)

        val connect = ConnectSocket()
        Thread(connect).start()
        FastSave.getInstance().saveString(USER_CACHED_LAT, firstLat.toString())
        FastSave.getInstance().saveString(USER_CACHED_LNG, firstLong.toString())
        if (!isSocketConnected) {
            doConnectSocket()
        }
        connection?.addListener(this)
        subscribeToReceivedOrder()
        subscribeToConnectionInfo()
        subscribeSocketError()

        val notificationIntent = Intent()
        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(notificationIntent), 0)
        val foregroundNotification = createNotification(this, CHANNEL_ID, pendingIntent, "Nashmi Service"
                , "Background service is running"
                , false)
        notificationManager.notify(1, foregroundNotification)
        this.startForeground(1, foregroundNotification)

        return START_STICKY
    }

    private fun subscribeSocketError() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            val message = infoObject.get("message").asString
            Log.e("CustomLocationService", "errorType=$errorType")
            Log.e("CustomLocationService", "message=$message")
            if (errorType == UNAUTHORIZED) {
                if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                    callingRefreshTokenApi()
                } else {
                    logOut()
                    stopSelf()
                    return@HubEventListener
                }
            }
        }
        subscribe(SOCKET_ERROR, eventListener)
    }

    private fun callingRefreshTokenApi() {
        val isTokenBeingRefreshed: String = FastSave.getInstance().getString(IS_TOKEN_BEING_REFRESHED, "")
        if (isTokenBeingRefreshed.isNotEmpty() || isTokenBeingRefreshed == "false")
            socketServiceRepo.refreshToken(object : ResponseListener {
                override fun onSuccess(response: Response<*>) {
                    reconnect()
                }

                override fun onFailure(response: Response<*>) {
                }

                override fun onFailure() {
                    logOut()
                    stopSelf()
                }

            })
    }

    @Synchronized
    fun reconnect() {
        Log.e(SOCKET_TAG, "reconnect")
        isSocketConnected = false
        doConnectSocket()
    }

    private fun doConnectSocket() {
        if (!isSocketConnected) {
            connection = WebSocketHubConnectionP2(SERVER_URL, "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
            val connect = ConnectSocket()
            Thread(connect).start()
            connection?.addListener(this)
//            subscribeConnectionInfo()
            subscribeSocketError()
            isSocketConnected = true
            if (event != null && parameters != null)
                sendMessage(event!!, parameters!!)
        }
    }

    private fun subscribeToReceivedOrder() {
        val receiveMessageListner = HubEventListener {
            val jsonData = it!!.arguments[0]
            val jsonObject: JsonObject? = jsonData.asJsonObject
            var mainActivityIntent = Intent(this, MainActivity::class.java)
            mainActivityIntent.putExtra(NOTIFICATION_DATA, jsonObject.toString())
            mainActivityIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(mainActivityIntent)
        }
        subscribe(RECEIVED_ORDER, receiveMessageListner)
    }

    private fun subscribeToConnectionInfo() {
        val connectionListner = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            connectionId = infoObject!!.get("connectionId").asString
            Log.e("CustomLocationService", "connectionId=$connectionId")
        }
        subscribe(CONNECTION_INFO, connectionListner)
    }


    override fun onCreate() {
        super.onCreate()
        notificationManager = NotificationManagerCompat.from(this)

    }

    fun disConnectSocket() {
        if (connection != null/* && connection!!.isConnected*/) {
            connection!!.disconnect()
            Log.d("CustomLocationService", "OnDestroy : Connection is closed")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (connection != null) {
            try {
                if (isSocketConnected) {
                    connection!!.disconnect()
                    Log.d("CustomLocationService", "OnDestroy : Connection is closed")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("CustomLocationService", "connection is null")
            }
        }
        try {
            thread?.interrupt()
        } catch (ex: InterruptedException) {
            return
        }
        stopSelf()
        Log.d("CustomLocationService", "OnDestroy : Service is destroyed")
    }

    private fun updateDriverLocation() {
        val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        location.latitude = firstLat
        location.longitude = firstLong
        sendDriverLocationModel.location = location
        sendDriverLocationModel.orderId = ""
        Log.v("Send lat", location.latitude.toString())
        Log.v("Send long", location.longitude.toString())
        Log.v("Send order Id", sendDriverLocationModel.orderId.toString())
        sendMessage("UpdateDriverLocation", sendDriverLocationModel)
    }
}

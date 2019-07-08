package com.mnasat.nashmi.courier.service

import android.app.*
import android.arch.lifecycle.LifecycleService
import android.arch.lifecycle.Observer
import android.content.Intent
import android.util.Log
import android.os.*
import android.support.v4.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import android.content.ComponentName
import android.content.IntentFilter
import android.content.ServiceConnection
import android.net.ConnectivityManager
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
import com.smartarmenia.dotnetcoresignalrclientjava.*
import java.lang.Exception
import android.support.v4.content.LocalBroadcastManager


class SocketService : LifecycleService(), HubConnectionListener {

    private var isServiceFinished: Boolean = false
    private val TAG = SocketService::class.java.simpleName
    private val myBinder = LocalBinder()
    var mainActivity: MainActivity? = null
    var connection: HubConnection? = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
    private var event: String? = null
    private var parameters: Any? = null
    val SOCKET_TAG = "testSocket"
    var isFirstLaunch: Int = 0
    var isServiceTokenRefreshed = false
    private var socketServiceRepo: SocketServiceRepo = SocketServiceRepo()
    private lateinit var connectivityReceiver: SocketConnectivityReceiver

    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        //        val SERVER_URL = "http://dev.nashmi.co/socket"
        val SERVER_URL = "http://stage.nashmi.co/socket"
        //        val SERVER_URL = "http://192.168.43.96/socket"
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

    fun sendMessage(event: String?, parameters: Any?) {
        this.event = event
        this.parameters = parameters
        try {
            connection?.invoke(this.event, this.parameters)
            Log.d(TAG, "" + event)
        } catch (e: RuntimeException) {
            e.printStackTrace()
            if (!isServiceFinished) {
                connection?.connect()
            }
        }
    }

    override fun onConnected() {
        Log.d("Socket Service", "connected")
        isSocketConnected = true
        isFirstLaunch++
        /*if (event != null && parameters != null) {
            sendMessage(event!!, parameters!!)
        }*/
        if (event != null && parameters != null)
            sendMessage(event, parameters)
        subscribeSocketError()
        Log.d("Socket Service", "First Location Update")
        if (isFirstLaunch < 2)
            updateDriverLocation()

        thread = Thread(UpdateLocationThread(baseContext, firstLat!!, firstLong!!))
        thread?.start()
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        isSocketConnected = false
        Log.d("Socket Service", "disconnected")
//        subscribeSocketError()
//        thread?.interrupt()

        if (!isServiceFinished && !isSocketConnected) {
            try {
                Thread.sleep(3000)
                doConnectSocket()
            }catch (e: InterruptedException){

            }
        }
    }

    override fun onError(exception: Exception?) {
        Log.e(TAG, "Socket Exception Error")
        exception!!.printStackTrace()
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
        isFirstLaunch = 0
        /*val connect = ConnectSocket()
        Thread(connect).start()*/
        connection!!.connect()

        FastSave.getInstance().saveString(USER_CACHED_LAT, firstLat.toString())
        FastSave.getInstance().saveString(USER_CACHED_LNG, firstLong.toString())

        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, Observer { isConnect ->
            Thread.sleep(2000)
            if (!isConnect!! && !isSocketConnected) {
               doConnectSocket()
            }
        })
        connection?.addListener(this)
        subscribeToReceivedOrder()
        subscribeToConnectionInfo()

        val notificationIntent = Intent()
        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(notificationIntent), 0)
        val foregroundNotification =
                createNotification(this, CHANNEL_ID, pendingIntent, "Nashmi Service", "Background service is running", false)
        notificationManager.notify(1, foregroundNotification)
        this.startForeground(1, foregroundNotification)

        return START_STICKY
    }

    private fun subscribeSocketError() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            val message = infoObject.get("message").asString
            Log.e(TAG, "errorType=$errorType")
            Log.e(TAG, "message=$message")
            if (errorType == UNAUTHORIZED /*|| errorType == DISALLOWED_OPERATION*/) {
                if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
                    try {
                        syncRefreshToken()
                        if (event != null && parameters != null) {
                            sendMessage(event!!, parameters!!)
                        }
//                        reconnect()
                    } catch (e: InterruptedException) {
                        e.printStackTrace()
                    }

                } else {
                    logOut()
                    stopSelf()
                    return@HubEventListener
                }
            }
        }
        subscribe(SOCKET_ERROR, eventListener)
    }


    private fun doConnectSocket() {
        if (!isSocketConnected) {
            Thread.sleep(2000)
            TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
            connection = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
            connection!!.connect()
            connection?.addListener(this)
            subscribeSocketError()
        }
    }

    private fun subscribeToReceivedOrder() {
        val receiveMessageListner = HubEventListener {
            val jsonData = it!!.arguments[0]
            val jsonObject: JsonObject? = jsonData.asJsonObject
            Log.d(TAG, "Order received")
            onOrderReceived(jsonObject.toString())
        }

        subscribe(RECEIVED_ORDER, receiveMessageListner)
    }


    private fun onOrderReceived(orderDetails : String) {
        val mainActivityIntent = Intent(ORDER_DETAILS)
        mainActivityIntent.putExtra(NOTIFICATION_DATA, orderDetails)
        LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
    }

    private fun subscribeToConnectionInfo() {
        val connectionListner = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            connectionId = infoObject!!.get("connectionId").asString
            Log.e(TAG, "connectionId=$connectionId")
        }
        subscribe(CONNECTION_INFO, connectionListner)
    }


    override fun onCreate() {
        super.onCreate()
        notificationManager = NotificationManagerCompat.from(this)
        connectivityReceiver = SocketConnectivityReceiver()
    }

    fun disConnectSocket() {
        if (connection != null/* && connection!!.isConnected*/) {
            connection!!.disconnect()
            Log.d(TAG, "OnDestroy : Connection is closed")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceFinished = true
        unregisterReceiver(connectivityReceiver)
        if (connection != null) {
            try {
                if (isSocketConnected) {
                    connection!!.disconnect()
                    Log.d(TAG, "OnDestroy : Connection is closed")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e(TAG, "connection is null")
            }
        }
        try {
            thread?.interrupt()
        } catch (ex: InterruptedException) {
            return
        }
        stopSelf()
        Log.d(TAG, "OnDestroy : Service is destroyed")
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

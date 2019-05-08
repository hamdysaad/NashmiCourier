package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.util.Log
import android.os.*
import android.support.v4.app.NotificationCompat
import android.support.v4.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import android.app.NotificationManager
import android.app.NotificationChannel
import android.content.ComponentName
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
import android.content.ServiceConnection
import android.os.Build
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.gson.JsonObject
import com.smartarmenia.dotnetcoresignalrclientjava.*
import java.lang.Exception
import android.widget.Toast
import com.mnasat.nashmi.courier.socket.SOCKET_URL


class CustomLocationTestService : Service(), HubConnectionListener {

    private val myBinder = LocalBinder()
    var mainActivity: MainActivity? = null
    var connection: HubConnection? = null
    private var event: String? = null
    private var parameters: Any? = null
    val SOCKET_TAG = "testSocket"

    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        val SERVER_URL = "http://stage.nashmi.co/socket"
        var TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")

        var instance: CustomLocationTestService? = null
        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                instance = (service as CustomLocationTestService.LocalBinder).service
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
                connection?.invoke(event, parameters)
            }
            Log.d("CustomLocationService", "" + event)

        } catch (e: RuntimeException) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN,"").isNotEmpty())
            onError(e)
            else{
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

        thread = Thread(CustomThread(baseContext, firstLat!!, firstLong!!))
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
        Log.e("CustomLocationService", "Error")
        isSocketConnected = false
        exception!!.printStackTrace()
        /*if (thread != null)
            thread!!.interrupt()*/

        if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "").isNotEmpty()) {
            refreshToken()

            if (mainActivity != null) {
                mainActivity?.runOnUiThread {
                    //                    connection?.connect()
                    try {
                        Thread.sleep(500)
                        reconnect()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }/*else{
            logOut()
            stopSelf()
        }*/
    }

    fun setActivity(parent: MainActivity) {
        mainActivity = parent
    }

    inner class LocalBinder : Binder() {
        val service: CustomLocationTestService
            get() {
                return this@CustomLocationTestService

            }
    }

    class CustomThread(var context: Context, firstLati: Double, firstLongi: Double) : Runnable {
        private val TAG = "BOOMBOOMTESTGPS"
        private var mLocationManager: LocationManager? = null
        private val LOCATION_INTERVAL = 20000L
        private val LOCATION_DISTANCE = 50f
        var sendDriverLocationModel = SendDriverLocationModel()
        var firstLat: Double? = firstLati
        var firstLong: Double? = firstLongi
        private lateinit var driverLocation: Location


        inner class LocationListener(provider: String) : android.location.LocationListener {
            internal var mLastLocation: Location

            init {
                Log.e(TAG, "LocationListener $provider")
                mLastLocation = Location(provider)
            }

            override fun onLocationChanged(location: Location) {
                Log.d(TAG, "onLocationChanged: ${location.longitude}")
                Log.d(TAG, "onLocationChanged: ${location.latitude}")
                mLastLocation.set(location)

                firstLat = location.latitude
                firstLong = location.longitude
                driverLocation = location
                if (context != null) {

                    updateDriverLocation()


                }
            }

            override fun onProviderDisabled(provider: String) {
                Log.e(TAG, "onProviderDisabled: $provider")
            }

            override fun onProviderEnabled(provider: String) {
                Log.e(TAG, "onProviderEnabled: $provider")
                updateDriverLocation()

            }

            override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {
                Log.e(TAG, "onStatusChanged: $provider")
            }
        }


        private var mHandler: Handler? = null


        override fun run() {

            var mLocationListeners = arrayOf(LocationListener(LocationManager.GPS_PROVIDER))

            Looper.prepare()
            initializeLocationManager()

            mHandler = @SuppressLint("HandlerLeak")
            object : Handler() {
                override fun handleMessage(msg: Message) {
                    try {

                        mLocationManager?.requestLocationUpdates(
                                LocationManager.GPS_PROVIDER, LOCATION_INTERVAL, LOCATION_DISTANCE,
                                mLocationListeners[0])

                    } catch (ex: java.lang.SecurityException) {
                        Log.i(TAG, "fail to request location update, ignore", ex)
                    } catch (ex: IllegalArgumentException) {
                        Log.d(TAG, "gps provider does not exist " + ex.message)
                    }

                }

            }

            Looper.loop()
        }


        private fun initializeLocationManager() {
            Log.e(TAG, "initializeLocationManager")
            if (mLocationManager == null) {
                mLocationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            }
        }

        private fun updateDriverLocation() {

            val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()

            location.latitude = firstLat
            location.longitude = firstLong

            if (!location.latitude.isNaN() && !location.longitude.isNaN() && location.latitude != 0.0 && location.longitude != 0.0) {
                sendDriverLocationModel.location = location
                sendDriverLocationModel.orderId = ""

                Log.v("Send lat", location.latitude.toString())
                Log.v("Send long", location.longitude.toString())
                Log.v("Send order Id", sendDriverLocationModel.orderId.toString())
                CustomLocationTestService.instance!!.sendMessage("UpdateDriverLocation", sendDriverLocationModel)
            }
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

        connection = WebSocketHubConnectionP2(CustomLocationTestService.SERVER_URL, CustomLocationTestService.TOKEN)
        FastSave.getInstance().saveString(USER_CACHED_LAT, firstLat.toString())
        FastSave.getInstance().saveString(USER_CACHED_LNG, firstLong.toString())
        if (!isSocketConnected) {
            connection?.connect()
        }
        connection?.addListener(this)

        //listening to method inside socket
        subscribeToReceivedOrder()
        subscribeToConnectionInfo()
        subscribeSocketError()

        val notificationIntent = Intent()
        //PENDING_INTENT_REQUEST_CODE    PendingIntent.FLAG_UPDATE_CURRENT
        var pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(notificationIntent), 0)
        var foregroundNotification = createNotification(
                CHANNEL_ID
                , pendingIntent
                , "Nashmi Service"
                , "Doing background work"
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
                if (FastSave.getInstance().getString(USER_ACCESS_TOKEN,"").isNotEmpty()) {
                    refreshToken()
                    try {
                        Thread.sleep(500)
                        reconnect()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }else {
                    stopSelf()
                    logOut()
                    return@HubEventListener
                }
//                 connection?.connect()

            }
        }
        subscribe(SOCKET_ERROR, eventListener)
    }

    fun reconnect() {
        Log.e(SOCKET_TAG, "reconnect")
        isSocketConnected = false
        doConnectSocket()

    }

    private fun doConnectSocket() {
        if (!isSocketConnected) {
            connection = WebSocketHubConnectionP2(CustomLocationTestService.SERVER_URL, "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, ""))
            connection?.connect()
            connection?.addListener(this)
//            subscribeConnectionInfo()
//            subscribeSocketError()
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
//            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M)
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

    fun createNotification(channelType: String, pendingIntent: PendingIntent, title: String, text: String, setAutoCancel: Boolean): Notification {
        return NotificationCompat.Builder(this, channelType)
                .setContentTitle(title)
                .setContentText(text)
                .setContentIntent(pendingIntent)
                .setAutoCancel(setAutoCancel)
                .setSmallIcon(R.drawable.ic_map_pin)
                .setChannelId(channelType)
                .setOngoing(true)
                .build()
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
                if (connection!!.isConnected) {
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
            // do nothing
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

package com.mnasat.nashmi.courier.service

import android.app.*
import android.content.Intent
import android.util.Log
import android.os.*
import androidx.core.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import android.content.ComponentName
import android.content.IntentFilter
import android.content.ServiceConnection
import android.location.Location
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.smartarmenia.dotnetcoresignalrclientjava.*
import java.lang.Exception
import android.location.LocationListener;
import android.location.LocationManager
import android.net.ConnectivityManager
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.recievers.SocketConnectivityReceiver
import java.util.*

class SocketService : LifecycleService(), HubConnectionListener, LocationListener {

    override fun onLocationChanged(location: Location?) {
        this.location = location
        fn_update(location!!)
    }

    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {

    }

    override fun onProviderEnabled(provider: String?) {

    }

    override fun onProviderDisabled(provider: String?) {

    }

    private var isServiceFinished: Boolean = false
    private val TAG = SocketService::class.java.simpleName
    private val myBinder = LocalBinder()
    var mainActivity: MainActivity? = null
    var connection: HubConnection? = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
    private var event: String? = null
    private var parameters: Any? = null
    var isFirstLaunch: Int = 0
    var locationManager: LocationManager? = null
    var location: Location? = null
    private val mHandler = Handler()
    private var mTimer: Timer? = null
    var notify_interval: Long = 20000
    var isGPSEnable = false
    private lateinit var connectivityReceiver: SocketConnectivityReceiver


    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        //        val SERVER_URL = "http://dev.nashmi.co/socket"
        val SERVER_URL = "https://api.nashmi.co/socket"
        //        val SERVER_URL = "http://stage.nashmi.co/socket"
        var TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
        var instance: SocketService? = null

        val mConnection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName, service: IBinder) {
                instance = (service as LocalBinder).getService()
            }

            override fun onServiceDisconnected(name: ComponentName) {
                instance?.cancelTimer()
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
            if (NetworkingUtils.isNetworkConnected && !isSocketConnected)
                doConnectSocket()
            /* if (!isServiceFinished) {
                 doConnectSocket()
             }*/
        }
    }

    override fun onConnected() {
        Log.d("Socket Service", "connected")
        isSocketConnected = true
        isFirstLaunch++

//        isSocketConnectedLiveData.postValue(isSocketConnected)
        subscribeToReceivedOrder()
        subscribeToConnectionInfo()

        mTimer = Timer()
        try {
            mTimer?.schedule(TimerTaskToGetLocation(), 20, notify_interval)
        } catch (e: IllegalStateException) {
            e.printStackTrace()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

        sendMessage(event, parameters)
        subscribeSocketError()
        Log.d("Socket Service", "First Location Update")
        if (isFirstLaunch < 2)
            updateDriverLocation()

        /* thread = Thread(UpdateLocationThread(baseContext, firstLat!!, firstLong!!))
         thread?.start()*/
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        cancelTimer()
        isSocketConnected = false
//        isSocketConnectedLiveData.postValue(isSocketConnected)
        Log.d("Socket Service", "disconnected")

        if (!isServiceFinished && !isSocketConnected) {
            try {
                Thread.sleep(3000)
                doConnectSocket()
            } catch (e: InterruptedException) {

            }

        }
    }

    override fun onError(exception: Exception?) {
        Log.e(TAG, "onError :Socket Exception Error")
        exception!!.printStackTrace()
        isSocketConnected = false


        if (exception is java.lang.RuntimeException) {
            Thread.sleep(3000)
            doConnectSocket()
        }

        if (!isServiceFinished && !isSocketConnected) {
            try {
                Thread.sleep(3000)
                doConnectSocket()
            }catch (e: InterruptedException){
                e.printStackTrace()
            }


        }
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
//    var isSocketConnectedLiveData = MutableLiveData<Boolean>()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val b = intent?.extras
        firstLat = b?.getDouble(USER_CURRENT_LAT)
        firstLong = b?.getDouble(USER_CURRENT_LONG)
        isFirstLaunch = 0

//        connection!!.connect()
        FastSave.getInstance().saveString(USER_CACHED_LAT, firstLat.toString())
        FastSave.getInstance().saveString(USER_CACHED_LNG, firstLong.toString())

//        connection?.addListener(this)


        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, androidx.lifecycle.Observer {
            if (!it!!) {
                doConnectSocket()
            }
        })

        val notificationIntent = Intent()
        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(notificationIntent), 0)
        val foregroundNotification =
                createNotification(this, CHANNEL_ID, pendingIntent, "Nashmi Service", "Background service is running", false)
        notificationManager.notify(1, foregroundNotification)
        this.startForeground(1, foregroundNotification)

        return START_NOT_STICKY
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
                        if (isSocketConnected && event != null && parameters != null) {
                            sendMessage(event!!, parameters!!)
                        }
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
            TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")
            connection = WebSocketHubConnectionP2(SERVER_URL, TOKEN)
            connection!!.connect()
            connection?.addListener(this)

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

    private fun onOrderReceived(orderDetails: String) {
        val mainActivityIntent = Intent(ORDER_DETAILS)
        mainActivityIntent.putExtra(NOTIFICATION_DATA, orderDetails)
        androidx.localbroadcastmanager.content.LocalBroadcastManager.getInstance(applicationContext).sendBroadcast(mainActivityIntent)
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
        fn_getlocation()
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

        unregisterReceiver(connectivityReceiver)
        cancelTimer()

        stopForeground(true)
        stopSelf()
        Log.d(TAG, "OnDestroy : Service is destroyed")
    }

    private fun cancelTimer(){
        mTimer?.cancel()
        mTimer?.purge()
    }

    fun updateDriverLocation() {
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


    fun updateDriverLocationThread(latitude: Double, longitude: Double) {
        val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        location.latitude = latitude
        location.longitude = longitude
        sendDriverLocationModel.location = location
        sendDriverLocationModel.orderId = FastSave.getInstance().getString(ORDER_ID, "")
        Log.v("Send lat", location.latitude.toString())
        Log.v("Send long", location.longitude.toString())
        Log.v("Send order Id", sendDriverLocationModel.orderId.toString())
        sendMessage("UpdateDriverLocation", sendDriverLocationModel)
    }


    private fun fn_getlocation() {
        locationManager = applicationContext.getSystemService(LOCATION_SERVICE) as LocationManager
        isGPSEnable = locationManager!!.isProviderEnabled(LocationManager.GPS_PROVIDER)

        if (isGPSEnable) {
            location = null
            locationManager!!.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 50f, this)
            if (locationManager != null) {
                location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                if (location != null) {
                    Log.e("latitude", location!!.getLatitude().toString() + "")
                    Log.e("longitude", location!!.getLongitude().toString() + "")
//                        fn_update(location!!)
                }
            }
        }
    }


    private inner class TimerTaskToGetLocation : TimerTask() {
        override fun run() {
            if (location != null)
                try {
                    if (locationManager != null)
                        location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    mHandler.post { fn_update(location!!) }
                } catch (e: NullPointerException) {
                    e.printStackTrace()
                }

        }
    }

    private fun fn_update(location: Location) {
        updateDriverLocationThread(location.latitude, location.longitude)
    }
}

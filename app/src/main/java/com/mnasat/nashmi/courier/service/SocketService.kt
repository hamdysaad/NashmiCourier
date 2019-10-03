package com.mnasat.nashmi.courier.service

import android.app.*
import android.content.*
import android.graphics.Color
import android.util.Log
import android.os.*
import androidx.core.app.NotificationManagerCompat
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.utilis.*
import android.location.Location
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.smartarmenia.dotnetcoresignalrclientjava.*
import java.lang.Exception
import android.location.LocationListener;
import android.location.LocationManager
import android.net.ConnectivityManager
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.recievers.ConnectivityReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import java.util.*

const val SERVICE_NOTIFICATION_ID = "8953"
class SocketService : LifecycleService(), HubConnectionListener, LocationListener {

    override fun onLocationChanged(location: Location?) {
        this.location = location
        if (isSocketConnected)
            Handler(LOOPER).postDelayed({
                Log.d(TAG, "Update driver location from location changed")
                fn_update(location!!)
            }, LOCATION_CHANGE_DELAY)

        if (location != null)
            onLocationUpdated(location)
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
    private lateinit var connectivityReceiver: ConnectivityReceiver
    val LOOPER = Looper.getMainLooper()
    val TIMER_DELAY = 20000L
    val RECONNECT_DELAY = 3000L
    val SEND_MESSAGE_DELAY = 500L
    val LOCATION_CHANGE_DELAY = 1000L
    val RESET_COUNTER = 0
    val mNotificationId = 560


    companion object {
        var connectionId: String = ""
        var isSocketConnected = false
        //        val SERVER_URL = "https://api.nashmi.co/socket"
        val SERVER_URL = ApiUrls.BASE_URL + "socket"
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
            if (NetworkingUtils.isNetworkConnected && e.message!!.trim() == "Notconnected")
                doConnectSocket()
        } catch (e: OutOfMemoryError) {
            e.printStackTrace()
        }
    }

    override fun onConnected() {
        Log.d("Socket Service", "connected")

        isSocketConnected = true
        isFirstLaunch++

        subscribeToReceivedOrder()
        subscribeToConnectionInfo()

        Handler(LOOPER).postDelayed({
            if (event != null && parameters != null)
                sendMessage(event, parameters)
        }, SEND_MESSAGE_DELAY)

        if (mTimer == null)
            mTimer = Timer()


        Handler(LOOPER).postDelayed({
            try {
                mTimer?.schedule(TimerTaskToGetLocation(), TIMER_DELAY, notify_interval)
            } catch (e: IllegalStateException) {
                e.printStackTrace()
            } catch (e: NullPointerException) {
                e.printStackTrace()
            } catch (e: Exception) {
            }
        }, SEND_MESSAGE_DELAY)

        subscribeSocketError()
    }

    override fun onMessage(message: HubMessage?) {
    }

    override fun onDisconnected() {
        cancelTimer()
        isSocketConnected = false
        isFirstLaunch = RESET_COUNTER
        Log.d("Socket Service", "disconnected")

        if (!isServiceFinished && !isSocketConnected) {
            try {
                Handler(LOOPER).postDelayed({
                    if (NetworkingUtils.isNetworkConnected) {
                        doConnectSocket()
                    }

                }, RECONNECT_DELAY)
            } catch (e: InterruptedException) {
            }
        }
    }

    override fun onError(exception: Exception?) {
        Log.e(TAG, "onError :Socket Exception Error")
        exception!!.printStackTrace()
        isSocketConnected = false

        if ((!isServiceFinished && !isSocketConnected) || exception is java.lang.RuntimeException) {
            try {
                Handler(LOOPER).postDelayed({
                    if (NetworkingUtils.isNetworkConnected) {
                        doConnectSocket()
                    }
                }, RECONNECT_DELAY)
            } catch (e: InterruptedException) {
                e.printStackTrace()
            }
        }
    }

    inner class LocalBinder : Binder() {
        fun getService(): SocketService {
            return this@SocketService
        }
    }

    override fun onBind(intent: Intent): IBinder {
        return myBinder
    }

    private lateinit var notificationManager: NotificationManagerCompat
    var sendDriverLocationModel = SendDriverLocationModel()


    override fun onCreate() {
        super.onCreate()
        notificationManager = NotificationManagerCompat.from(this)
        connectivityReceiver = ConnectivityReceiver()
        fn_getlocation()
        connection!!.connect()
        connection?.addListener(this)

        //for first connection
        isFirstLaunch = RESET_COUNTER
        //for network connection
        var socketConnectionCounter = RESET_COUNTER
        //listen on internet connectivity
        val filter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        registerReceiver(connectivityReceiver, filter)
        connectivityReceiver.isConnect.observe(this, androidx.lifecycle.Observer {
            if (!it!!) {
                Handler(LOOPER).postDelayed({
                    if (!isSocketConnected && isFirstLaunch == RESET_COUNTER && socketConnectionCounter == RESET_COUNTER) {
                        doConnectSocket()
                        socketConnectionCounter++
                    }
                }, SEND_MESSAGE_DELAY)
            } else {
                isFirstLaunch = RESET_COUNTER
                socketConnectionCounter = RESET_COUNTER
            }
        })

        startForegroundNotification()
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        startForegroundNotification()
        return START_NOT_STICKY
    }


    private fun startForegroundNotification() {
        val intent = Intent()
        val pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(intent), 0)
        try {
            val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(getString(R.string.nasmi_service))
                    .setContentText(getString(R.string.nashmi_service_running))
                    .setAutoCancel(false)
                    .setLights(Color.RED, 1000, 1000)
                    .setDefaults(0)
                    .setContentIntent(pendingIntent)

            val notificationManager: NotificationManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                val importance = NotificationManager.IMPORTANCE_LOW
                val notificationChannel = NotificationChannel(SERVICE_NOTIFICATION_ID, getString(R.string.app_name2), importance)
                notificationChannel.enableLights(true)
                notificationChannel.lightColor = Color.RED
                notificationChannel.enableVibration(true)
                notificationChannel.setSound(null, null)
                notificationChannel.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                assert(notificationManager != null)
                notificationBuilder.setChannelId(SERVICE_NOTIFICATION_ID)
                notificationManager.createNotificationChannel(notificationChannel)
            }

            notificationManager.notify(mNotificationId, notificationBuilder.build())
            startForeground(mNotificationId, notificationBuilder.build())
        } catch (e: Exception) {

        }
    }


    private fun subscribeSocketError() {
        val eventListener = HubEventListener {
            val infoObject: JsonObject? = it!!.arguments[0].asJsonObject
            val errorType = infoObject!!.get("errorType").asInt
            val message = infoObject.get("message").asString
            Log.e(TAG, "errorType=$errorType")
            Log.e(TAG, "message=$message")
            if (errorType == UNAUTHORIZED /*|| errorType == DISALLOWED_OPERATION*/) {
                try {
                    syncRefreshToken()
                    Handler(LOOPER).postDelayed({
                        if (isSocketConnected && event != null && parameters != null) {
                            sendMessage(event!!, parameters!!)
                        }
                    }, SEND_MESSAGE_DELAY)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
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

    //to update map
    private fun onLocationUpdated(location: Location) {
        val mainActivityIntent = Intent(UPDATE_LOCATION)
        mainActivityIntent.putExtra(UPDATED_LOCATION_LAT, location.latitude.toString())
        mainActivityIntent.putExtra(UPDATED_LOCATION_LNG, location.longitude.toString())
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


    fun disConnectSocket() {
        if (connection != null/* && connection!!.isConnected*/) {
            connection!!.disconnect()
            Log.d(TAG, "OnDestroy : Connection is closed")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceFinished = true
        isFirstLaunch = RESET_COUNTER
        try {
            connection!!.disconnect()
            connection!!.removeListener(this)
            isSocketConnected = false
            Log.d(TAG, "OnDestroy : Connection is closed")
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(TAG, "connection is null")
        }
        cancelTimer()
        locationManager?.removeUpdates(this)
        unregisterReceiver(connectivityReceiver)

        //to make sure that stopSelf and StopForeground gets called after notification is shown
        Handler().postDelayed({
            stopForeground(true)
            stopSelf()
            Log.d(TAG, "OnDestroy : Service is destroyed")
        }, 300)

    }

    private fun cancelTimer() {
        mTimer?.cancel()
        mTimer?.purge()
        mTimer = null
    }


    fun updateDriverLocation(latitude: Double, longitude: Double) {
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

        try {
            if (isGPSEnable) {
                location = null
                locationManager!!.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 50f, this)
                if (locationManager != null) {
                    location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    if (location != null) {
                        Log.e("latitude", location!!.getLatitude().toString() + "")
                        Log.e("longitude", location!!.getLongitude().toString() + "")
                    }
                }
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        }

    }


    private inner class TimerTaskToGetLocation : TimerTask() {
        override fun run() {
            if (location != null)
                try {
                    if (locationManager != null)
                        location = locationManager!!.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    if (isSocketConnected)
                        mHandler.post {
                            Log.d(TAG, "Update driver location from timer")
                            if (location != null) {
                                fn_update(location!!)
                                onLocationUpdated(location!!)
                            }

                        }
                } catch (e: NullPointerException) {
                    e.printStackTrace()
                }
        }
    }

    private fun fn_update(location: Location) {
        if (isSocketConnected)
            updateDriverLocation(location.latitude, location.longitude)
    }
}

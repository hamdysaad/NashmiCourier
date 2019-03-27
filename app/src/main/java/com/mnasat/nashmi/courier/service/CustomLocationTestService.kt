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
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import org.json.JSONObject
import java.util.*
import android.app.NotificationManager
import android.app.NotificationChannel
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.Build
import com.appizona.yehiahd.fastsave.FastSave
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.receive_user.Body
import com.mnasat.nashmi.courier.model.receive_user.ReceiveUserResponse
import com.smartarmenia.dotnetcoresignalrclientjava.*
import java.lang.Exception


//import android.support.test.internal.runner.junit4.statement.UiThreadStatement.runOnUiThread


class CustomLocationTestService : Service(), HubConnectionListener {


    private val myBinder = LocalBinder()
    val connection: HubConnection =
            WebSocketHubConnectionP2(CustomLocationTestService.SERVER_URL, CustomLocationTestService.TOKEN) as HubConnection
//            WebSocketHubConnectionP2("http://10.1.10.64:59327/tracking", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIrMjAxMDE2NjYzMzYzIiwianRpIjoiN2MxNzAyYzYtODVjYy00OWFkLWE4NWEtZTUzMWRhMzM0MjQ1IiwiVXNlcm5hbWUiOiIrMjAxMDE2NjYzMzYzIiwiVXNlcklkIjoiZjA0MDIyOTAtNDFhNi00OTMxLThhOWQtZjZjNDk3Y2U4MTQ5IiwiZXhwIjoxNTg1MDUzNDA5LCJpc3MiOiJodHRwOi8vc3RhZ2UubmFzaG1pLmNvLyIsImF1ZCI6Imh0dHA6Ly9zdGFnZS5uYXNobWkuY28vIn0.RrSYIektVRyMOYRV8XfpyDFhSkC2gU_hsWL0UfYbsbA") as HubConnection

    companion object {


        var isRunning = false
        val SERVER_URL = "http://stage.nashmi.co/socket"
        val TOKEN = "Bearer " + FastSave.getInstance().getString(USER_ACCESS_TOKEN, "")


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


    internal inner class connectSocket : Runnable {
        override fun run() {
            connection.connect()
        }
    }

    fun subscribe(event: String, eventListener: HubEventListener) {
        connection.subscribeToEvent(event, eventListener)
    }


    fun sendMessage(event: String, parameters: Any) {
        try {
            connection.invoke(event, parameters)
            Log.d("CustomLocationService", "" + event)

        } catch (e: RuntimeException) {
            onError(e)
        }
    }

    override fun onConnected() {
        Log.d("Socket Service", "connected")

        updateDriverLocation()

        thread = Thread(CustomThread(baseContext, firstLat!!, firstLong!!))
        thread.start()
    }

    override fun onMessage(message: HubMessage?) {


    }

    override fun onDisconnected() {
        Log.d("Socket Service", "disconnected")
    }

    override fun onError(exception: Exception?) {
        exception!!.printStackTrace()
    }


    inner class LocalBinder : Binder() {
        val service: CustomLocationTestService
            get() {
                return this@CustomLocationTestService

            }
    }

    class CustomThread(/*activity: MainActivity, */var context: Context, firstLati: Double, firstLongi: Double) : Runnable {
        private val TAG = "BOOMBOOMTESTGPS"


        private var mLocationManager: LocationManager? = null
        private val LOCATION_INTERVAL = 20000L
        private val LOCATION_DISTANCE = 50f


        internal var timer: Timer? = null
        val postDriverLocation = JSONObject()
        var sendDriverLocationModel = SendDriverLocationModel()

        lateinit var runnable: Runnable
        var firstLat: Double? = firstLati
        var firstLong: Double? = firstLongi
        /*
        var activity: MainActivity = activity
*/


        private lateinit var driverLocation: Location


        //        inner class LocationListener(provider: String) : android.location.LocationListener {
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

                    /* if (firstLat != null && firstLong != null) {
                         var distance = getDistance(firstLat!!, firstLong!!, location.latitude, location.longitude)
                         if (distance > 50) {

                             updateDriverLocation()
                         }
                     }

                     Timer().schedule(object : TimerTask() {
                         override fun run() {
                             updateDriverLocation()
                         }
                     }, 20000)*/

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

//        var mLocationListeners = arrayOf(LocationListener(LocationManager.GPS_PROVIDER))


        private var mHandler: Handler? = null


        override fun run() {
            var mLocationListeners = arrayOf(LocationListener(LocationManager.GPS_PROVIDER))

            Looper.prepare()
            initializeLocationManager()

            mHandler = @SuppressLint("HandlerLeak")
            object : Handler() {
                override fun handleMessage(msg: Message) {
                    try {
//                activity.runOnUiThread {
                        mLocationManager?.requestLocationUpdates(
                                LocationManager.GPS_PROVIDER, LOCATION_INTERVAL, LOCATION_DISTANCE,
                                mLocationListeners[0])
//                }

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
//            sendDriverLocationModel.toString()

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
    private lateinit var mSocketService: SocketService
    private lateinit var thread: Thread

    var sendDriverLocationModel = SendDriverLocationModel()

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val b = intent?.extras
        firstLat = b?.getDouble(USER_CURRENT_LAT)
        firstLong = b?.getDouble(USER_CURRENT_LONG)

        connection.addListener(this)
        if (!connection.isConnected) {
            val connect = connectSocket()
            Thread(connect).start()
        }

        //this code should be inside subscribe listener
//        val notificationIntent = Intent(this,MainActivity::class.java)


        //listening to method inside socket
        val receiveMessageListner = HubEventListener {


            val jsonData = it!!.arguments[0]
            val jsonObject: JsonObject? = jsonData.asJsonObject
//            val jsonObject: JsonObject? = jsonData.asJsonObject
//            val body : Body  = jsonObject.get("body") as Body


/*
            val notificationClickIntent = Intent(this, MainActivity::class.java)
//            notificationClickIntent.putExtra(NOTIFICATION_DATA,body)
            //receive the data from listener and send it with the intent
            notificationClickIntent.putExtra(NOTIFICATION_INTENT, "notification_intent")
            var pendingNotificationClickIntent = PendingIntent.getActivities(this, 2, arrayOf(notificationClickIntent), PendingIntent.FLAG_UPDATE_CURRENT)
            var notificationClick = createNotification(CHANNEL_CLICK
                    , pendingNotificationClickIntent
                    , "New Order"
                    , "Click to see"
                    , true)
            notificationManager.notify(66, notificationClick)*/

            var intent = Intent(this, MainActivity::class.java)
            intent.putExtra(NOTIFICATION_DATA, jsonObject.toString())
            startActivity(intent)

        }

        subscribe("RecievedOrder", receiveMessageListner)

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

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            var notificationChannel = NotificationChannel(CHANNEL_ID, "Nashmi", NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "Notification Channel"

            var manager: NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (connection.isConnected) {
            connection.disconnect()
        }
        try {
            thread.interrupt()

        } catch (ex: InterruptedException) {
            // do nothing
            return
        }


        stopSelf()
    }


    private fun updateDriverLocation() {
        val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        location.latitude = firstLat
        location.longitude = firstLong
        sendDriverLocationModel.location = location
        sendDriverLocationModel.orderId = ""
//        sendDriverLocationModel.toString()

        Log.v("Send lat", location.latitude.toString())
        Log.v("Send long", location.longitude.toString())
        Log.v("Send order Id", sendDriverLocationModel.orderId.toString())
        sendMessage("UpdateDriverLocation", sendDriverLocationModel)
    }

}

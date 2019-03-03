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
import android.os.Build
import com.google.gson.JsonObject
import com.mnasat.nashmi.courier.model.receive_user.Body
import com.mnasat.nashmi.courier.model.receive_user.ReceiveUserResponse
import com.smartarmenia.dotnetcoresignalrclientjava.HubEventListener


//import android.support.test.internal.runner.junit4.statement.UiThreadStatement.runOnUiThread


class CustomLocationService : Service() {


    class CustomThread(/*activity: MainActivity, */var context: Context, firstLati: Double, firstLongi: Double) : Runnable {
        private val TAG = "BOOMBOOMTESTGPS"


        private var mLocationManager: LocationManager? = null
        private val LOCATION_INTERVAL = 10000L
        private val LOCATION_DISTANCE = 10f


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


        inner class LocationListener(provider: String) : android.location.LocationListener {
            internal var mLastLocation: Location

            init {
                Log.e(TAG, "LocationListener $provider")
                mLastLocation = Location(provider)
            }

            override fun onLocationChanged(location: Location) {
                Log.e(TAG, "onLocationChanged: $location")
                mLastLocation.set(location)

                driverLocation = location
                if (context != null) {
                    if (firstLat != null && firstLong != null) {
                        var distance = getDistance(firstLat!!, firstLong!!, location.latitude, location.longitude)
                        if (distance > 50) {

                            updateDriverLocation()
                        }
                    }

                    Timer().schedule(object : TimerTask() {
                        override fun run() {
                            updateDriverLocation()
                        }
                    }, 20000)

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

        var mLocationListeners = arrayOf(LocationListener(LocationManager.GPS_PROVIDER))


        private var mHandler: Handler? = null


        override fun run() {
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
            /*val location : com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()

            if (driverLocation.latitude !=0.0 && driverLocation.longitude != 0.0 ) {
                location.latitude = driverLocation.latitude
                location.longitude = driverLocation.longitude
            }else{
                location.latitude = firstLat
                location.longitude = firstLong
            }*/

            val body : com.mnasat.nashmi.courier.model.send_driver_location.Body =  com.mnasat.nashmi.courier.model.send_driver_location.Body()
            val location : com.mnasat.nashmi.courier.model.send_driver_location.Location =  com.mnasat.nashmi.courier.model.send_driver_location.Location()
/*
        if (driverLocation.latitude !=0.0 && driverLocation.longitude != 0.0 ) {
            location.latitude = driverLocation.latitude
            location.longitude = driverLocation.longitude
        }else{*/
            sendDriverLocationModel.type = "tracking"
            sendDriverLocationModel.subtype = "tracking"
            location.latitude = firstLat
            location.longitude = firstLong
//        }
            body.location = location
            sendDriverLocationModel.body = body
//            sendDriverLocationModel.location = location

            Log.d("Send lat",driverLocation.latitude.toString())
            Log.d("Send long",driverLocation.longitude.toString())
            NashmiApplication.socketService!!.sendMessage("UpdateDriverLocation", sendDriverLocationModel)
        }
    }


    override fun onBind(intent: Intent): IBinder {
        TODO("Return the communication channel to the service.")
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





        updateDriverLocation()


        thread = Thread(CustomThread(baseContext, firstLat!!, firstLong!!))
        thread.start()
        //this code should be inside subscribe listener
//        val notificationIntent = Intent(this,MainActivity::class.java)


        //listening to method inside socket
        val receiveMessageListner = HubEventListener {



            val jsonData = it!!.arguments[0]
//            val jsonObject: JSONObject = JSONObject(jsonData.asString)
            val jsonObject: JsonObject? = jsonData.asJsonObject
//            val body : Body  = jsonObject.get("body") as Body
           /* val pickUpLat = body.orderRequest.pickupLatitude
            val pickUpLong = body.orderRequest.pickupLongitude
            val dropOffLat = body.orderRequest.dropOffLatitude
            val dropOffLong = body.orderRequest.dropOffLongitude
            val orderId = body.orderRequest.orderId
            val userRate = body.orderRequest.userRate*/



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
            notificationManager.notify(66, notificationClick)

        }

        NashmiApplication.socketService!!.subscribe("ReceiveOrder", receiveMessageListner)
//        NashmiApplication.socketService!!.subscribe("ReceiveOrder", receiveMessageListner)

        val notificationIntent = Intent()
        //PENDING_INTENT_REQUEST_CODE    PendingIntent.FLAG_UPDATE_CURRENT
        var pendingIntent = PendingIntent.getActivities(this, 0, arrayOf(notificationIntent), 0)
        var foregroundNotification = createNotification(
                CHANNEL_ID
                , pendingIntent
                , "Nashmi Service"
                , "Important notification"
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


//        mSocketService = NashmiApplication.socketService!!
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
        try {
            thread.interrupt()

        } catch (ex: InterruptedException) {
            // do nothing
            return
        }


        /*  if (mLocationManager != null) {
              for (i in 0 until mLocationListeners.size) {
                  try {
                      mLocationManager!!.removeUpdates(mLocationListeners[i])
                  } catch (ex: Exception) {
                      Log.i(TAG, "fail to remove location listners, ignore", ex)
                  }

              }


          }*/

        stopSelf()
    }


    private fun updateDriverLocation() {
        val body : com.mnasat.nashmi.courier.model.send_driver_location.Body =  com.mnasat.nashmi.courier.model.send_driver_location.Body()
        val location : com.mnasat.nashmi.courier.model.send_driver_location.Location =  com.mnasat.nashmi.courier.model.send_driver_location.Location()
/*
        if (driverLocation.latitude !=0.0 && driverLocation.longitude != 0.0 ) {
            location.latitude = driverLocation.latitude
            location.longitude = driverLocation.longitude
        }else{*/
        sendDriverLocationModel.type = "tracking"
        sendDriverLocationModel.subtype = "tracking"
            location.latitude = firstLat
            location.longitude = firstLong
//        }
        body.location = location
        sendDriverLocationModel.body = body
        Log.v("Send lat",location.latitude.toString())
        Log.v("Send long",location.longitude.toString())
        NashmiApplication.socketService!!.sendMessage("UpdateDriverLocation", sendDriverLocationModel)
    }

}

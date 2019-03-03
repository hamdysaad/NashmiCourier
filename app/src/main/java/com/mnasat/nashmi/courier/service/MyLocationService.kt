package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.IBinder
import android.os.Bundle
import android.location.LocationManager
import android.util.Log
import android.content.Context.LOCATION_SERVICE
import android.os.Build
import android.support.v4.app.NotificationCompat
import android.support.v4.app.NotificationManagerCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import org.json.JSONObject
import java.util.*


class MyLocationService : Service() {





    private val TAG = "BOOMBOOMTESTGPS"
    private var mLocationManager: LocationManager? = null
    private val LOCATION_INTERVAL = 10000L
    private val LOCATION_DISTANCE = 10f
    private lateinit var mSocketService: SocketService


    internal var timer: Timer? = null
    val postDriverLocation = JSONObject()
    var sendDriverLocationModel = SendDriverLocationModel()

    lateinit var runnable: Runnable

    var firstLat :Double? =null
    var firstLong :Double? =null

    private lateinit var driverLocation: Location
    private lateinit var notificationManager: NotificationManagerCompat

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
            if (baseContext != null) {
               if (firstLat !=null && firstLong !=null){
                 var distance = getDistance(firstLat!!,firstLong!!,location.latitude,location.longitude)
                   if (distance > 50){
                     /*  sendDriverLocationModel.location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
                       sendDriverLocationModel.location.longitude = location.longitude
                       sendDriverLocationModel.location.latitude = location.latitude
                       sendMessage("UpdateDriverLocation",sendDriverLocationModel)*/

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
        }

        override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {
            Log.e(TAG, "onStatusChanged: $provider")
        }
    }

    var mLocationListeners = arrayOf(LocationListener(LocationManager.GPS_PROVIDER))


    override fun onBind(intent: Intent): IBinder {
        TODO("Return the communication channel to the service.")
    }



    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val b = intent?.extras
        firstLat = b?.getDouble(USER_CURRENT_LAT)
        firstLong = b?.getDouble(USER_CURRENT_LONG)


        //this code should be inside subscribe listener
//        val notificationIntent = Intent(this,MainActivity::class.java)

        createNotificationChannel()
        val notificationIntent = Intent()
        var pendingIntent = PendingIntent.getActivities(this,PENDING_INTENT_REQUEST_CODE, arrayOf(notificationIntent),PendingIntent.FLAG_UPDATE_CURRENT)
        var notification = NotificationCompat.Builder(this,CHANNEL_ID)
                .setContentTitle("Nashmi")
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

        notificationManager.notify(99,notification)
        startForeground(99,notification)
        return START_STICKY
    }


    override fun onCreate() {
        super.onCreate()

        initializeLocationManager()
        mSocketService = NashmiApplication.socketService!!
        notificationManager = NotificationManagerCompat.from(this)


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


    override fun onDestroy() {
        super.onDestroy()
        if (mLocationManager != null) {
            for (i in 0 until mLocationListeners.size) {
                try {
                    mLocationManager!!.removeUpdates(mLocationListeners[i])
                } catch (ex: Exception) {
                    Log.i(TAG, "fail to remove location listners, ignore", ex)
                }

            }


        }

        stopSelf()
    }


    private fun initializeLocationManager() {
        Log.e(TAG, "initializeLocationManager")
        if (mLocationManager == null) {
            mLocationManager = applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        }
    }

    private fun updateDriverLocation(){
       /* sendDriverLocationModel.location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        sendDriverLocationModel.location.longitude = driverLocation.longitude
        sendDriverLocationModel.location.latitude = driverLocation.latitude*/
        NashmiApplication.socketService!!.sendMessage("UpdateDriverLocation",sendDriverLocationModel)
    }
    private fun createNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            var notificationChannel = NotificationChannel(CHANNEL_ID,"Nashmi", NotificationManager.IMPORTANCE_HIGH)
            notificationChannel.description = "Notification Channel"

            var manager : NotificationManager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(notificationChannel)
        }
    }

}

package com.mnasat.nashmi.courier.service

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.support.v4.app.JobIntentService
import android.support.v4.app.NotificationManagerCompat
import android.util.Log
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.utilis.USER_CURRENT_LAT
import com.mnasat.nashmi.courier.utilis.USER_CURRENT_LONG
import com.mnasat.nashmi.courier.utilis.getDistance
import org.json.JSONObject
import java.util.*

class CustomJobIntentService : JobIntentService() {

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

    private  var driverLocation: Location? = null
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


    companion object {
        fun enqueueWork(context: Context,work: Intent){
            enqueueWork(context,CustomJobIntentService::class.java,123,work)
        }
    }

    override fun onHandleWork(intent: Intent) {
        val b = intent?.extras
        firstLat = b?.getDouble(USER_CURRENT_LAT)
        firstLong = b?.getDouble(USER_CURRENT_LONG)


        driverLocation = Location("")

        driverLocation?.latitude = firstLat!!
        driverLocation?.longitude = firstLong!!

        if (isStopped) return
        if (baseContext != null) {
            if (firstLat !=null && firstLong !=null && driverLocation !=null){
                var distance = getDistance(firstLat!!,firstLong!!,driverLocation!!.latitude,driverLocation!!.longitude)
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

    override fun onStopCurrentWork(): Boolean {
        //to start the service again don't return false
        return super.onStopCurrentWork()
    }

    private fun initializeLocationManager() {
        Log.e(TAG, "initializeLocationManager")
        if (mLocationManager == null) {
            mLocationManager = applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        }
    }

    private fun updateDriverLocation(){
     /*   sendDriverLocationModel.location = com.mnasat.nashmi.courier.model.send_driver_location.Location()
        sendDriverLocationModel.location.longitude = driverLocation?.longitude
        sendDriverLocationModel.location.latitude = driverLocation?.latitude*/
        NashmiApplication.socketService!!.sendMessage("UpdateDriverLocation",sendDriverLocationModel)
    }
}

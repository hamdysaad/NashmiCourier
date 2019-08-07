package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel

class UpdateLocationThread(var context: Context, firstLati: Double, firstLongi: Double) : Runnable {

    private val TAG = UpdateLocationThread::class.java.simpleName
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
//                SocketService.instance?.updateDriverLocationThread(firstLat!!,firstLong!!)
            }
        }

        override fun onProviderDisabled(provider: String) {
            Log.e(TAG, "onProviderDisabled: $provider")
        }

        override fun onProviderEnabled(provider: String) {
            Log.e(TAG, "onProviderEnabled: $provider")
//            updateDriverLocation()
        }

        override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {
            Log.e(TAG, "onStatusChanged: $provider")
        }
    }


    private var mHandler: Handler? = null


    override fun run() {

        Log.d(TAG,"Thread started")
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

     /*   val location: com.mnasat.nashmi.courier.model.send_driver_location.Location = com.mnasat.nashmi.courier.model.send_driver_location.Location()

        location.latitude = firstLat
        location.longitude = firstLong

        if (!location.latitude.isNaN() && !location.longitude.isNaN() && location.latitude != 0.0 && location.longitude != 0.0) {
            sendDriverLocationModel.location = location
            sendDriverLocationModel.orderId = ""

            Log.v("Send lat", location.latitude.toString())
            Log.v("Send long", location.longitude.toString())
            Log.v("Send order Id", sendDriverLocationModel.orderId.toString())
            Log.d(TAG, "First Thread Location Update :"+" Lat:"+location.latitude.toString()+" Lng:"+location.longitude.toString())
            SocketService.instance!!.sendMessage("UpdateDriverLocation", sendDriverLocationModel)
        }*/


    }
}

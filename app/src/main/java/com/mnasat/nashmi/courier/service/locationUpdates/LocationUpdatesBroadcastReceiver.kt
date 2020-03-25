package com.mnasat.nashmi.courier.service.locationUpdates

import android.content.BroadcastReceiver
import android.content.Context
import com.google.android.gms.location.LocationResult
import android.content.Intent
import android.location.Location
import android.util.Log
import androidx.lifecycle.MutableLiveData


class LocationUpdatesBroadcastReceiver : BroadcastReceiver(){
    private val TAG = "LUBroadcastReceiver"

    companion object{
        val locationLiveData = MutableLiveData<Location>()
    }

    val ACTION_PROCESS_UPDATES = "com.mnasat.nashmi.courier.service.locationUpdates.locationupdatespendingintent.action" + ".PROCESS_UPDATES"

    override fun onReceive(context: Context, intent: Intent?) {
//        Log.d("TestingLocation", "locationBroadcast onRecieve")
        if (intent != null) {
            val action = intent.action
            if (ACTION_PROCESS_UPDATES == action) {
                val result = LocationResult.extractResult(intent)
                if (result != null) {
                   val location = result.lastLocation
                    locationLiveData.value = location
//                    Log.d("TestingLocation", "locationBroadcast onRecieve success "+location.toString())
//                    Log.d("TestingLocation", "locationBroadcast onRecieve liveData "+locationLiveData.value.toString())

                }
            }
        }
    }
}
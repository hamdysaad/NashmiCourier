package com.mnasat.nashmi.courier.service

import android.annotation.SuppressLint
import android.app.IntentService
import android.content.Intent
import android.location.Address
import android.location.Geocoder
import android.os.Bundle
import android.support.v4.os.ResultReceiver
import com.mnasat.nashmi.courier.utilis.*
import java.util.*


class FetchAddressIntentService : IntentService("FetchAddressIntentService") {

    @SuppressLint("RestrictedApi")
    override fun onHandleIntent(intent: Intent?) {

        //get data from activity
        val lat: Double = intent!!.getDoubleExtra(TAG_FETCHED_LAT, DEFAULT_FETCHED_LAT)
        val lng: Double = intent.getDoubleExtra(TAG_FETCHED_LNG, DEFAULT_FETCHED_LNG)
        val rec: ResultReceiver = intent.getParcelableExtra(TAG_FETCHED_RESULT_RECEIVER)

        //fetch addresses
        val geocoder = Geocoder(this, Locale.getDefault())

        //get from location function need internet
        if(!isInternetConnected(baseContext))
        {
            return
        }

        val addresses: List<Address> = geocoder.getFromLocation(lat, lng, 1)

        //check if fetching address failed
        if (addresses.isNotEmpty()) {
            //fetch city name
            val cityName = addresses[0].getAddressLine(0)


            //send cityName to activity to update UI
            val bundle = Bundle()
            bundle.putString(TAG_CITY_NAME, cityName)
            rec.send(RC_FETSH_ADDRESS_RECEIVER, bundle)
        }


    }

}
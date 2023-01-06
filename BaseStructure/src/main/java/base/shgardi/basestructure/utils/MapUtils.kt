package base.shgardi.basestructure.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.net.Uri
import android.util.Log
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data.chat.responses.ChatMessagesResponse
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.libraries.places.api.model.RectangularBounds
import java.util.*


object MapUtils {

    const val TAG = "LocationUtil"

    fun openGoogleMap(context: Context, locationURL: Any) {
        try {
            val location = locationURL as ChatMessagesResponse.Location
            Log.e("location", "${location.latitude}")
            Log.e("location", "${location.longitude}")
            val uri =
                "http://maps.google.com/maps?q=" + location.latitude.toFloat() + "," + location.longitude!!.toFloat() + "(" + "" + ")&iwloc=A&hl=es"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            context.startActivity(intent)

        } catch (e: java.lang.Exception) {
            e.printStackTrace()
            Log.e(TAG, "Exception: " + e.message)
        }
    }
}

fun GoogleMap.setCameraPosition(
    latLngs: ArrayList<LatLng>,
    animateCamera: Boolean = true,
    padding: Int = 100
) {
    if (latLngs.isEmpty()) {
        return
    }

    val boundsBuilder = LatLngBounds.Builder()

    latLngs.forEach { latLng ->
        boundsBuilder.include(latLng)
    }

    val bounds = boundsBuilder.build()

    try {
        val cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, padding)
        if (animateCamera) {
            animateCamera(cameraUpdate)
        } else {
            moveCamera(cameraUpdate)
        }
    } catch (e: Exception) {

    }
}

fun GoogleMap.setNashmiStyle(activity: Activity) {
    val tag = "MapStyle"
    try {
        // Customise the styling of the base map using a JSON object defined
        // in a raw resource file.

        val jsonFile =
            if (isNightMode(activity)) R.raw.mapstyle_night else R.raw.mapstyle
        val styleOption = MapStyleOptions.loadRawResourceStyle(activity, jsonFile)
        val success = this.setMapStyle(styleOption)
        if (!success) {
            Log.e(tag, "Style parsing failed.")
        }
    } catch (e: Resources.NotFoundException) {
        Log.e(tag, "Can't find style. Error: ", e)
    }

}

fun LatLng.transformToRectangularBound(): RectangularBounds {
    val southLat = this.latitude + 0.009 * 2
    val southLng = this.longitude + 0.009 * 2

    val northLat = this.latitude - 0.009 * 2
    val northLng = this.longitude - 0.009 * 2

    return RectangularBounds.newInstance(
        LatLngBounds(
            LatLng(northLat, northLng),
            LatLng(southLat, southLng)
        )
    )

}

fun GoogleMap.disable() {
    uiSettings.setAllGesturesEnabled(false)
}


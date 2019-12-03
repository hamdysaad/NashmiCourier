package com.mnasat.nashmi.courier.utilis

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import androidx.core.app.ActivityCompat
import android.util.Log
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.CURRENT_LOCATION_MARKER
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationFragment
import java.io.IOException
import java.util.*

object MapUtils {

    fun openGoogleMap(context: Context, latitude: Double, longitude: Double) {
        val uri = String.format(Locale.ENGLISH, "geo:%f,%f", latitude, longitude)
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
        context.startActivity(intent)
    }


}
fun openGoogleMap(context: Context, latitude: Double, longitude: Double) {
    val uri = String.format(Locale.ENGLISH, "geo:%f,%f", latitude, longitude)
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    context.startActivity(intent)
}


fun setMapStyle(googleMap: GoogleMap, activity: Activity, TAG: String) {
    try {
        // Customise the styling of the base map using a JSON object defined
        // in a raw resource file.
        val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(activity, R.raw.mapstyle))
        if (!success) {
            Log.e(TAG, "Style parsing failed.")
        }
    } catch (e: Resources.NotFoundException) {
        Log.e(TAG, "Can't find style. Error: ", e)
    }
}


fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng, activity: Activity, map: GoogleMap) {
    GoogleDirection.withServerKey(activity.getString(R.string.google_maps_server_key_for_directions))
            .from(pickupLocation)
            .to(dropOffLocation)
            .execute(object : DirectionCallback {

                override fun onDirectionSuccess(direction: Direction, rawBody: String) {
                    if (direction.isOK) {
                        // Do something

//                            addIconToMap(dropOffLocation, R.drawable.ic_home_pin)
                        Log.d("PickupLocation fragment", "Direction success")
                        val leg: Leg = direction.routeList[0].legList[0]
                        val directionPositionList: java.util.ArrayList<LatLng> = leg.directionPoint
                        val polylineOptions: PolylineOptions = DirectionConverter.createPolyline(activity, directionPositionList, 5, activity!!.resources.getColor(R.color.yellow_orange))
                        map.addPolyline(polylineOptions)
                       // isDirectionDrawn = true

                    } else {
                        // Do something
                        Log.d("PickupLocation fragment", "" + direction.errorMessage)
                    }
                }

                override fun onDirectionFailure(t: Throwable) {
                    // Do something
                    Log.d("PickupLocation fragment", "" + t.localizedMessage)
                }
            })
}





@SuppressLint("LogNotTimber")
fun getAddress(latLng: LatLng, activity: Activity): String {
    val geocoder = Geocoder(activity)
    val addresses: List<Address>?
    val address: Address?
    var addressText = ""
    try {
        addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
        if (null != addresses && !addresses.isEmpty()) {
            address = addresses[0]
            addressText = address.getAddressLine(0)
        }
    } catch (e: IOException) {
        Log.e("MapsActivity", e.localizedMessage)
    }
    return addressText
}


fun placeMarkerOnMap(location: LatLng, type: Int, map: GoogleMap, activity: Activity, icon: Int) {
//    map.clear()
    val markerOptions = MarkerOptions().position(location)
    val titleStr = getAddress(location, activity)  // add these two lines
    markerOptions.title(titleStr)
    if (type == 1) { //user current location
//        markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin));
        markerOptions.icon(BitmapDescriptorFactory.fromResource(icon))
    }
    map.addMarker(markerOptions)
}

fun placeCustomMarkerOnMap(location: LatLng, type: Int, map: GoogleMap, activity: Activity, icon: Int, markerTag: Int): Marker {
    val markerOptions = MarkerOptions().position(location)
    val titleStr = getAddress(location, activity)  // add these two lines
    markerOptions.title(titleStr)

    markerOptions.icon(BitmapDescriptorFactory.fromResource(icon))
    val marker = map.addMarker(markerOptions)
    marker.tag = markerTag
    if (markerTag == CURRENT_LOCATION_MARKER)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 15f))

    if (type != 1)
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(location, 14f))
    return marker
}


fun placeMarkerVectorOnMap(location: LatLng, type: Int, map: GoogleMap, activity: Activity, icon: Int) {
//    map.clear()
    val markerId = 1
    val markerOptions = MarkerOptions().position(location)
    val titleStr = getAddress(location, activity)  // add these two lines
    markerOptions.title(titleStr)
    if (type == 1) { //user current location
        markerOptions.icon(bitmapDescriptorFromVector(activity, icon))
    }
    val marker = map.addMarker(markerOptions)
    marker.tag = markerId
}


fun placeStoreMarkerVectorOnMap(location: LatLng, type: Int, map: GoogleMap, activity: Activity, icon: Int): Marker {
//    map.clear()
    val markerId = 1
    val markerOptions = MarkerOptions().position(location)
    val titleStr = getAddress(location, activity)  // add these two lines
    markerOptions.title(titleStr)
    if (type == 1) { //user current location
        markerOptions.icon(bitmapDescriptorFromVector(activity, icon))
    }
    val marker = map.addMarker(markerOptions)
    return marker
}

fun placeMarkerVectorOnMap(location: LatLng, type: Int, map: GoogleMap, activity: Activity, icon: Int, markerId: Int): Marker {
//    map.clear()
    val markerOptions = MarkerOptions().position(location)
    val titleStr = getAddress(location, activity)  // add these two lines
    markerOptions.title(titleStr)
    if (type == 1) { //user current location
        markerOptions.icon(bitmapDescriptorFromVector(activity, icon))
    }
    val marker = map.addMarker(markerOptions)
    marker.tag = markerId
    return marker
}


private fun bitmapDescriptorFromVector(context: Context, vectorResId: Int): BitmapDescriptor? {
    return ContextCompat.getDrawable(context, vectorResId)?.run {
        setBounds(0, 0, intrinsicWidth, intrinsicHeight)
        val bitmap = Bitmap.createBitmap(intrinsicWidth, intrinsicHeight, Bitmap.Config.ARGB_8888)
        draw(Canvas(bitmap))
        BitmapDescriptorFactory.fromBitmap(bitmap)
    }
}


fun startLocationUpdates(activity: Activity, locationCallback: LocationCallback, locationRequest: LocationRequest, fusedLocationClient: FusedLocationProviderClient) {
    if (ActivityCompat.checkSelfPermission(activity,
                    android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(activity,
                arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                PickupLocationFragment.LOCATION_PERMISSION_REQUEST_CODE)
        return
    }
    fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null /* Looper */)
}

fun calcDistanceBetweenTwoLocations(pickupLocationLat: Double?, pickupLocationLng: Double?,
                                    dropoffLocationLat: Double?, dropoffLocationLng: Double?): Float {
    val firstLocation = Location("")
    if (pickupLocationLat != null && pickupLocationLng != null && dropoffLocationLat != null && dropoffLocationLng != null) {
        firstLocation.latitude = pickupLocationLat
        firstLocation.longitude = pickupLocationLng

        val secondLocation = Location("")
        secondLocation.latitude = dropoffLocationLat
        secondLocation.longitude = dropoffLocationLng

        return firstLocation.distanceTo(secondLocation) / 1000
    } else {
        return 0.0f
    }
}


fun isDriverInRange(pickupLocationLat: Double?, pickupLocationLng: Double?,
                    dropoffLocationLat: Double?, dropoffLocationLng: Double?): Boolean {
    /*val firstLocation = Location("")
    if (pickupLocationLat != null && pickupLocationLng != null && dropoffLocationLat != null && dropoffLocationLng != null) {
        firstLocation.latitude = pickupLocationLat
        firstLocation.longitude = pickupLocationLng

        val secondLocation = Location("")
        secondLocation.latitude = dropoffLocationLat
        secondLocation.longitude = dropoffLocationLng

        return firstLocation.distanceTo(secondLocation) <= 500
    } else
        return false*/

    val distance = FloatArray(2)
    Location.distanceBetween(pickupLocationLat!!, pickupLocationLng!!,
            dropoffLocationLat!!, dropoffLocationLng!!, distance)

    return distance[0] <= 500
}


fun loadNavigationView(sourceLat: String, sourceLng: String, destinationLat: String, destinationLng: String, activity: Activity) {
//    val uri = """http://maps.google.com/maps?saddr=$sourceLat,$sourceLng&daddr=$destinationLat,$destinationLng"""
    val uri = """http://maps.google.com/maps?daddr=$destinationLat,$destinationLng"""
    val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
    mapIntent.setPackage("com.google.android.apps.maps")
    if (mapIntent.resolveActivity(activity!!.packageManager) != null) {
        mapIntent.setClassName("com.google.android.apps.maps", "com.google.android.maps.MapsActivity")
        activity.startActivity(mapIntent)
    }
}

/* @SuppressLint("LogNotTimber")
     fun getGoogleDirections(pickupLocation: LatLng, dropOffLocation: LatLng) {
         model.getDirectionLiveData(pickupLocation.latitude.toString()
                 + ","
                 + pickupLocation.longitude, dropOffLocation.latitude.toString() + "," + dropOffLocation.longitude,
                 getString(R.string.google_maps_key))
                 .observe(this, Observer {
                     model.getPoylineLiveData(it!!).observe(this, Observer {
                         if (polylineArray != null) {
                             for (polyline in polylineArray!!) {
                                 polyline.remove()
                             }
                         }
                         if (it != null) {
                             polylineArray = ArrayList(it.size)
                             Log.d("reached here", "reached here")
                             for (i in 0 until it.size) {
                                 val options = PolylineOptions()
                                 options.color(Color.YELLOW)
                                 options.width(10f)
                                 options.addAll(PolyUtil.decode(it[i]))
                                 polylineArray!![i] = map!!.addPolyline(options)
                             }
                         }
                     })
                 })
     }*/
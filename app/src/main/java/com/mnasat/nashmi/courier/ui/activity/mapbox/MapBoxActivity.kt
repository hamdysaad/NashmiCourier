package com.mnasat.nashmi.courier.ui.activity.mapbox

import android.annotation.SuppressLint
import android.location.Location
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import com.mapbox.android.core.location.LocationEngine
import com.mapbox.android.core.location.LocationEngineProvider
import com.mapbox.android.core.permissions.PermissionsListener
import com.mapbox.android.core.permissions.PermissionsManager
import com.mapbox.api.directions.v5.models.DirectionsResponse
import com.mapbox.geojson.Point
import com.mapbox.mapboxsdk.Mapbox
import com.mapbox.mapboxsdk.camera.CameraUpdateFactory
import com.mapbox.mapboxsdk.constants.Style
import com.mapbox.mapboxsdk.geometry.LatLng
import com.mapbox.mapboxsdk.maps.MapView
import com.mapbox.mapboxsdk.maps.MapboxMap
import com.mapbox.mapboxsdk.maps.OnMapReadyCallback

import com.mnasat.nashmi.courier.R

import com.mapbox.mapboxsdk.plugins.locationlayer.LocationLayerPlugin

import com.mapbox.services.android.navigation.ui.v5.NavigationLauncher
import com.mapbox.services.android.navigation.ui.v5.NavigationLauncherOptions
import com.mnasat.nashmi.courier.utilis.*


class MapBoxActivity : AppCompatActivity(), OnMapReadyCallback/*, PermissionsListener, ConnectivityListener*/ {

    private lateinit var mapView: MapView
    private lateinit var map: MapboxMap
    private var origin: Point? = null
    private var destination: Point? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Mapbox.getInstance(this, getString(R.string.map_box_access_token))
        setContentView(R.layout.activity_mapbox)
        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)
//        mapView.getMapAsync(this)

        val intent = intent
        if (intent != null && intent.getDoubleExtra(PICKUP_LAT,0.0) != 0.0 ) {
            val pickupLat = intent.getDoubleExtra(PICKUP_LAT,0.0)
            val pickupLng = intent.getDoubleExtra(PICKUP_LNG,0.0)
            val dropOffLat = intent.getDoubleExtra(DROPOFF_LAT,0.0)
            val dropOffLng = intent.getDoubleExtra(DROPOFF_LNG,0.0)
            origin = Point.fromLngLat(pickupLng, pickupLat)
            destination = Point.fromLngLat(dropOffLng, dropOffLat)
            navigate()
        }else if (intent.getDoubleExtra(CURRENT_LAT,0.0) != 0.0){
            val currentLocationLat = intent.getDoubleExtra(CURRENT_LAT,0.0)
            val currentLocationLng = intent.getDoubleExtra(CURRENT_LNG,0.0)
            val pickupLat = intent.getDoubleExtra(PICKUP_LAT,0.0)
            val pickupLng = intent.getDoubleExtra(PICKUP_LNG,0.0)
            origin = Point.fromLngLat(currentLocationLng, currentLocationLat)
            destination = Point.fromLngLat(pickupLng, pickupLat)
            navigate()
        }


    }


    override fun onMapReady(mapboxMap: MapboxMap) {
        map = mapboxMap
        //  enableLocation()
        mapboxMap.setStyle(Style.SATELLITE) {
            // Map is set up and the style has loaded. Now you can add data or make other map adjustments
            navigate()
        }
    }

    private fun navigate() {
        val styleId = resources.getIdentifier("NavigationViewStyle", "style", packageName)

        var options: NavigationLauncherOptions = NavigationLauncherOptions
                .builder()
                .origin(origin)
                .destination(destination)
                .shouldSimulateRoute(false)
                .build()

        NavigationLauncher.startNavigation(this, options)
        finish()
    }


    override fun onStart() {
        super.onStart()
        mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        super.onDestroy()
        mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }
}

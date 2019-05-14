package com.mnasat.nashmi.courier.ui.activity.mapbox

import android.annotation.SuppressLint
import android.location.Location
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import com.mapbox.android.core.location.LocationEngine
import com.mapbox.android.core.location.LocationEngineListener
import com.mapbox.android.core.location.LocationEnginePriority
import com.mapbox.android.core.location.LocationEngineProvider
import com.mapbox.android.core.permissions.PermissionsListener
import com.mapbox.android.core.permissions.PermissionsManager
import com.mapbox.api.directions.v5.models.DirectionsResponse
import com.mapbox.api.directions.v5.models.DirectionsRoute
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
import com.mapbox.mapboxsdk.plugins.locationlayer.modes.CameraMode
import com.mapbox.mapboxsdk.plugins.locationlayer.modes.RenderMode

import com.mapbox.services.android.navigation.ui.v5.NavigationLauncher
import com.mapbox.services.android.navigation.ui.v5.NavigationLauncherOptions
import com.mapbox.services.android.navigation.ui.v5.route.NavigationMapRoute
import com.mapbox.services.android.navigation.v5.navigation.NavigationRoute
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


class MapBoxActivityTest : AppCompatActivity(), OnMapReadyCallback, PermissionsListener, LocationEngineListener {


    private lateinit var mapView: MapView
    private lateinit var map: MapboxMap
    private lateinit var permissionsManager: PermissionsManager
    private  var locationEngine: LocationEngine? = null
    private  var locationLayerPlugin: LocationLayerPlugin? = null
    private lateinit var originLocation: Location
    private lateinit var navigationMapRoute :NavigationMapRoute
    private var TAG = MapBoxActivityTest::class.java.simpleName

    var DEFAULT_INTERVAL_IN_MILLISECONDS = 1000L
    var DEFAULT_MAX_WAIT_TIME = DEFAULT_INTERVAL_IN_MILLISECONDS * 5


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Mapbox.getInstance(this, getString(R.string.map_box_access_token))
        setContentView(R.layout.activity_mapbox)
        mapView = findViewById(R.id.mapView)
        mapView.onCreate(savedInstanceState)
//        mapView.getMapAsync(this)
        navigate()
    }


    override fun onMapReady(mapboxMap: MapboxMap) {
        map = mapboxMap
        enableLocation()
        mapboxMap.setStyle(Style.MAPBOX_STREETS) {
            // Map is set up and the style has loaded. Now you can add data or make other map adjustments
            navigate()
        }
    }

    private fun enableLocation() {
        if (PermissionsManager.areLocationPermissionsGranted(this)) {
            initializeLocationEngine()
            initializeLocationLayer()
        } else {
            permissionsManager = PermissionsManager(this)
            permissionsManager.requestLocationPermissions(this)
        }

    }

    @SuppressLint("MissingPermission")
    private fun initializeLocationEngine() {
        locationEngine = LocationEngineProvider(this).obtainBestLocationEngineAvailable()
        locationEngine?.priority = LocationEnginePriority.HIGH_ACCURACY
        locationEngine?.activate()

        var lastLocation: Location = locationEngine!!.lastLocation
        if (lastLocation != null) {
            originLocation = lastLocation
            setCameraPosition(lastLocation)
        } else {
            locationEngine?.addLocationEngineListener(this)
        }
    }

    @SuppressLint("MissingPermission")
    private fun initializeLocationLayer() {
        locationLayerPlugin = LocationLayerPlugin(mapView, map, locationEngine)
        locationLayerPlugin?.setLocationLayerEnabled(true)
        locationLayerPlugin?.cameraMode = CameraMode.TRACKING
        locationLayerPlugin?.renderMode = RenderMode.GPS

    }

    private fun setCameraPosition(location: Location) {
        map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), 13.0))
    }

    override fun onExplanationNeeded(permissionsToExplain: MutableList<String>?) {

        //Present toast or dialog
    }

    override fun onPermissionResult(granted: Boolean) {
        if (granted) {
            enableLocation()
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        permissionsManager.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onLocationChanged(location: Location?) {
        if (location != null) {
            originLocation = location
            setCameraPosition(location)
        }
    }

    @SuppressLint("MissingPermission")
    override fun onConnected() {
        locationEngine?.requestLocationUpdates()
    }


    private fun getRoute(originPoint: Point, destinationPoint: Point) {
        NavigationRoute.builder()
                .accessToken(Mapbox.getAccessToken()!!)
                .origin(originPoint)
                .destination(destinationPoint)
                .build()
                .getRoute(object : Callback<DirectionsResponse> {
                    override fun onResponse(call: Call<DirectionsResponse>,
                                            response: Response<DirectionsResponse>) {

                        if (response.body() == null){
                            Log.d(TAG,"Check User Access token")
                            return

                        }else if (response.body()!!.routes().size ==0){
                            Log.d(TAG,"No routes found")
                            return
                        }

                        var currentRoute : DirectionsRoute = response.body()!!.routes()[0]
                        if (navigationMapRoute !=null){
                            navigationMapRoute.removeRoute()
                        }else{
                            navigationMapRoute = NavigationMapRoute(null,mapView,map)
                        }
                        navigationMapRoute.addRoute(currentRoute)
                    }

                    override fun onFailure(call: Call<DirectionsResponse>, t: Throwable) {
                        Log.d(TAG,"Error" + t.message)

                    }

                })
    }

    private fun navigate() {
        val origin = Point.fromLngLat(-77.03613, 38.90992)
        val destination = Point.fromLngLat(-77.0365, 38.8977)
        var options: NavigationLauncherOptions = NavigationLauncherOptions
                .builder()
                .origin(origin)
                .destination(destination)
                .shouldSimulateRoute(true)
                .build()

        NavigationLauncher.startNavigation(this, options)
    }


    @SuppressLint("MissingPermission")
    override fun onStart() {
        super.onStart()
//        if (locationEngine != null)
        locationEngine?.requestLocationUpdates()
//        if (locationLayerPlugin != null)
        locationLayerPlugin?.onStart()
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
//        if (locationEngine != null)
        locationEngine?.removeLocationUpdates()
//        if (locationLayerPlugin != null)
        locationLayerPlugin?.onStop()
        mapView.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        super.onDestroy()
//        if (locationEngine != null)
        locationEngine?.deactivate()
        mapView.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        mapView.onLowMemory()
    }
}

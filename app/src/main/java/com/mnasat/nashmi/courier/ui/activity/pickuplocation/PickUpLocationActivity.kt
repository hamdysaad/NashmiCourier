package com.mnasat.nashmi.courier.ui.activity.pickuplocation

import android.annotation.SuppressLint
import android.app.ActionBar
import android.app.Activity
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.support.v4.app.ActivityCompat
import android.support.v4.app.ActivityOptionsCompat
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.location.places.ui.PlacePicker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.service.FetchAddressIntentService
import com.mnasat.nashmi.courier.service.FetchAddressResultReceiver
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import java.io.IOException

class PickUpLocationActivity : BaseActivity(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener, FetchAddressResultReceiver.Receiver {


    private var mReceiver: FetchAddressResultReceiver? = null

    private lateinit var map: GoogleMap
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var lastLocation: Location
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest
    private var locationUpdateState = false

    companion object {
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
        const val REQUEST_CHECK_SETTINGS = 2
        private const val PLACE_PICKER_REQUEST = 3


    }


    @SuppressLint("MissingPermission")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pick_up_location)
        supportActionBar!!.setDisplayOptions(ActionBar.DISPLAY_SHOW_CUSTOM)
        supportActionBar!!.setCustomView(R.layout.action_bar_pickup_location)
        supportActionBar!!.elevation = 0F


        val mapFragment = supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)

                lastLocation = p0.lastLocation
            }
        }

        createLocationRequest()

        btn_send_pickedup_location.setOnClickListener {
            val returnIntent = Intent()
            val fullAddress: String = tv_pickup_address.text.toString() + "\n" + et_house_building_flat.text.toString()
            returnIntent.putExtra(RESULT_FULL_ADDRESS, fullAddress)
            setResult(Activity.RESULT_OK, returnIntent)
            finish()
        }

        linear_layout_search_area.setOnClickListener {
            progress_bar_pickup_location.visibility = View.VISIBLE
            loadPlacePicker()
        }

        btn_detect_location.setOnClickListener {
            detectLocation()
        }

        et_house_building_flat.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
                btn_send_pickedup_location.isEnabled = !et_house_building_flat.text.toString().isEmpty()
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }
        })


        mReceiver = FetchAddressResultReceiver(Handler())


    }


    @SuppressLint("MissingPermission")
    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap


        //enable zoom
        map.setOnMarkerClickListener(this)

        //Called after the camera position has changed.
        map.setOnCameraChangeListener {
            //get the LatLng from center of screen
            googleMap.cameraPosition?.target?.let {
                val intent = Intent(this, FetchAddressIntentService::class.java)
                intent.putExtra(TAG_FETCHED_LAT, it.latitude)
                intent.putExtra(TAG_FETCHED_LNG, it.longitude)
                intent.putExtra(TAG_FETCHED_RESULT_RECEIVER, mReceiver)

                //start intent service or append task to it if already open
                startService(intent)

            }
        }


        setUpMap()
    }


    override fun onMarkerClick(p0: Marker?) = false

    private fun setUpMap() {
        if (ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            return
        }

        map.isMyLocationEnabled = true

        //Changing the Map Type
        map.mapType = GoogleMap.MAP_TYPE_NORMAL


        detectLocation()
    }

    private fun placeMarkerOnMap(location: LatLng) {
        map.clear()
        val markerOptions = MarkerOptions().position(location)

        val titleStr = getAddress(location)  // add these two lines
        markerOptions.title(titleStr)

        map.addMarker(markerOptions)
    }

    private fun getAddress(latLng: LatLng): String {
        val geocoder = Geocoder(this)
        val addresses: List<Address>?
        val address: Address?
        var addressText = ""

        try {
            addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
            if (null != addresses && !addresses.isEmpty()) {
                address = addresses[0]
                for (i in 0 until address.maxAddressLineIndex) {
                    addressText += if (i == 0) address.getAddressLine(i) else "\n" + address.getAddressLine(i)
                }
            }
        } catch (e: IOException) {
            Log.e("MapsActivity", e.localizedMessage)
        }

        return addressText
    }

    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                    LOCATION_PERMISSION_REQUEST_CODE)
            return
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null /* Looper */)
    }

    private fun createLocationRequest() {
        locationRequest = LocationRequest()
        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(this)
        val task = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            locationUpdateState = true
            startLocationUpdates()
        }
        task.addOnFailureListener { e ->
            // 6
            if (e is ResolvableApiException) {
                // Location settings are not satisfied, but this can be fixed
                // by showing the user a dialog.
                try {
                    // Show the dialog by calling startResolutionForResult(),
                    // and check the result in onActivityResult().
                    e.startResolutionForResult(this@PickUpLocationActivity,
                            REQUEST_CHECK_SETTINGS)
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == Activity.RESULT_OK) {
                locationUpdateState = true
                startLocationUpdates()
            }
        }

        if (requestCode == PLACE_PICKER_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {

                val place = PlacePicker.getPlace(data, this)
                placeMarkerOnMap(place.latLng)
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(place.latLng, 15f))
            }
            progress_bar_pickup_location.visibility = View.INVISIBLE

        }
    }

    override fun onPause() {
        super.onPause()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        mReceiver!!.setReceiver(null)
    }

    public override fun onResume() {
        super.onResume()
        if (!locationUpdateState) {
            startLocationUpdates()
        }

        mReceiver!!.setReceiver(this)

    }

    private fun loadPlacePicker() {
        val builder = PlacePicker.IntentBuilder()

        try {

            val bundle: Bundle = ActivityOptionsCompat.makeCustomAnimation(baseContext, R.anim.slide_up_info, R.anim.slide_down_info).toBundle()!!;
            val intent: Intent = builder.build(this@PickUpLocationActivity)
            startActivityForResult(intent, PLACE_PICKER_REQUEST, bundle)

        } catch (e: GooglePlayServicesRepairableException) {
            e.printStackTrace()
        } catch (e: GooglePlayServicesNotAvailableException) {
            e.printStackTrace()
        }
    }

    override fun onReceiveResult(resultCode: Int, resultData: Bundle) {

        if (resultCode == RC_FETSH_ADDRESS_RECEIVER) {
            mReceiver = FetchAddressResultReceiver(Handler())
            mReceiver!!.setReceiver(this)
            tv_pickup_address.text = resultData.getString(TAG_CITY_NAME)
        }


    }


    @SuppressLint("MissingPermission")
    private fun detectLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener(this) { location ->
            // Got last known location. In some rare situations this can be null.
            if (location != null) {
                lastLocation = location
                val currentLatLng = LatLng(location.latitude, location.longitude)
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            }
        }
    }
}


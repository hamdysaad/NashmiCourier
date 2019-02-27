package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.support.v4.app.ActivityCompat
import android.support.v4.app.ActivityOptionsCompat
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import com.google.android.gms.common.GooglePlayServicesNotAvailableException
import com.google.android.gms.common.GooglePlayServicesRepairableException
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.location.places.ui.PlacePicker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.*
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.pickuplocation.PickUpLocationActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import java.io.IOException


class PickupLocationFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener, FetchAddressResultReceiver.Receiver {


    private var mReceiver: FetchAddressResultReceiver? = null

    private var map: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var lastLocation: Location? = null
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest
    private var locationUpdateState = false
    private var name: String? = null
    private var isMapInitialized: Boolean = false

    lateinit var model: PickupLocationViewModel



    companion object {
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
        const val REQUEST_CHECK_SETTINGS = 2
        private const val PLACE_PICKER_REQUEST = 3


    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)

                lastLocation = p0.lastLocation
            }
        }
    }

    lateinit var rootView: View

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        // Inflate the layout for this fragment
        rootView = inflater.inflate(R.layout.activity_pick_up_location, container, false)

        val mapFragment = this.childFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)


        model = ViewModelProviders.of(this).get(PickupLocationViewModel::class.java)
        model.getDriverStatus()

        model.isOnline.observe(this, Observer<Boolean> {
            if (it != null && it == true) {

            } else {

            }
        })

        model.driverStatus.observe(this, Observer {
            Log.d("PickupLocationFragment", it)
        })

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        createLocationRequest()

        linear_layout_search_area.setOnClickListener {
            progress_bar_pickup_location.visibility = View.VISIBLE
            loadPlacePicker()
        }

        btn_detect_location.setOnClickListener {
            detectLocation()
        }


        toggleSwitch.setOnToggledListener { toggleableView, isOn ->
            val driverStatusModel = ChangeDriverStatusModel()
            driverStatusModel.isOnline = isOn
            model.changeDriverStatus(activity!!.baseContext, driverStatusModel)

            if (isOn) {
                if (lastLocation != null) {
                    val intent = Intent(activity, CustomLocationService::class.java)
//                    val intent = Intent(activity, CustomJobIntentService::class.java)
                    val b = Bundle()
                    b.putDouble(USER_CURRENT_LAT, lastLocation!!.latitude)
                    b.putDouble(USER_CURRENT_LONG, lastLocation!!.longitude)
                    intent.putExtras(b)
//                    CustomJobIntentService.enqueueWork(activity!!,intent)
                    ContextCompat.startForegroundService(activity!!.baseContext, intent)
                }
            } else {
                val intent = Intent(activity, CustomLocationService::class.java)
                activity!!.stopService(intent)
            }
        }


        btnAccept.setOnClickListener {
            val args = Bundle()
            if (name !=null) {
                val data: String = name!!
                args.putString(ORDER_DETAILS, data)
                Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment, args)
            }else{
                Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment)
            }
        }

        btnReject.setOnClickListener {
            if (activity !=null) {
                val intent = Intent(activity, MainActivity::class.java)
                activity!!.finish()
                activity!!.startActivity(intent)
            }
        }


        mReceiver = FetchAddressResultReceiver(Handler())
    }

    override fun onMarkerClick(p0: Marker?) = false


    @SuppressLint("MissingPermission")
    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap


        //enable zoom
        map?.setOnMarkerClickListener(this)


        setUpMap()
    }


    private fun setUpMap() {
        if (ActivityCompat.checkSelfPermission(activity!!,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity!!,
                    arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            return
        }

        map?.isMyLocationEnabled = false

        //Changing the Map Type
        map?.mapType = GoogleMap.MAP_TYPE_NORMAL



        detectLocation()
    }

    override fun onPause() {
        super.onPause()
        fusedLocationClient.removeLocationUpdates(locationCallback)
        mReceiver!!.setReceiver(null)
    }

    override fun onResume() {
        super.onResume()
        if (!locationUpdateState) {
            startLocationUpdates()
        }

        mReceiver!!.setReceiver(this)

        name = arguments?.getString(NOTIFICATION_INTENT)
        if (name !=null){
            header.visibility = View.VISIBLE
            driver_new_order_footer.visibility = View.VISIBLE
            driverOnOrOffContainer.visibility = View.GONE
            btn_detect_location.visibility = View.GONE
            if (map != null) {
                drawPolyline()
            }else{
                isMapInitialized = false
            }
        }


    }


    override fun onReceiveResult(resultCode: Int, resultData: Bundle) {

        if (resultCode == RC_FETSH_ADDRESS_RECEIVER) {
            mReceiver = FetchAddressResultReceiver(Handler())
            mReceiver!!.setReceiver(this)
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

                val place = PlacePicker.getPlace(data, activity)
                placeMarkerOnMap(place.latLng, 0)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(place.latLng, 15f))
            }
            progress_bar_pickup_location.visibility = View.INVISIBLE

        }
    }

    private fun placeMarkerOnMap(location: LatLng, type: Int) {
        map?.clear()
        val markerOptions = MarkerOptions().position(location)

        val titleStr = getAddress(location)  // add these two lines
        markerOptions.title(titleStr)
        if (type == 1) { //user current location
            markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_map_pin));
        }

        map?.addMarker(markerOptions)
    }

    private fun createLocationRequest() {
        locationRequest = LocationRequest()
        locationRequest.interval = 10000
        locationRequest.fastestInterval = 5000
        locationRequest.priority = LocationRequest.PRIORITY_HIGH_ACCURACY

        val builder = LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(activity!!)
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
                    e.startResolutionForResult(activity,
                            REQUEST_CHECK_SETTINGS)
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                }
            }
        }
    }


    private fun loadPlacePicker() {
        val builder = PlacePicker.IntentBuilder()

        try {

            val bundle: Bundle = ActivityOptionsCompat.makeCustomAnimation(activity!!.baseContext, R.anim.slide_up_info, R.anim.slide_down_info).toBundle()!!;
            val intent: Intent = builder.build(activity)
            startActivityForResult(intent, PLACE_PICKER_REQUEST, bundle)

        } catch (e: GooglePlayServicesRepairableException) {
            e.printStackTrace()
        } catch (e: GooglePlayServicesNotAvailableException) {
            e.printStackTrace()
        }
    }


    private fun startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(activity!!,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity!!,
                    arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
                    LOCATION_PERMISSION_REQUEST_CODE)
            return
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null /* Looper */)
    }


    @SuppressLint("MissingPermission")
    private fun detectLocation() {
        fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
            // Got last known location. In some rare situations this can be null.
            if (location != null) {
                lastLocation = location
                val currentLatLng = LatLng(location.latitude, location.longitude)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                placeMarkerOnMap(currentLatLng, 1)

                if (map != null && name !=null){
                    isMapInitialized = true
                    drawPolyline()
                }
            }
        }
    }


    private fun getAddress(latLng: LatLng): String {
        val geocoder = Geocoder(activity)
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


    private fun drawPolyline() {
        var x = LatLng(29.9614502, 31.2620954)
        var y = LatLng(29.958813, 31.254295)
        var z = LatLng(29.963545, 31.251656)
        var n = LatLng(29.963313, 31.248105)
        map?.addPolyline(PolylineOptions()
                .add(x)
                .add(y)
                .add(z)
                .add(n)
                .width(9f)
                .color(Color.RED)
        )
    }

}
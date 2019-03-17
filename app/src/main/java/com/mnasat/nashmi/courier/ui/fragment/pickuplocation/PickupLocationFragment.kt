package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.annotation.SuppressLint
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.Context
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
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.receive_user.Body
import com.mnasat.nashmi.courier.model.recieve_order.DropOffLocation
import com.mnasat.nashmi.courier.model.recieve_order.PickupLocation
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.*
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.pickuplocation.PickUpLocationActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import org.json.JSONObject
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
    private var notificationData: Body? = null
    private var isMapInitialized: Boolean = false
    private var pickupLat: Double = 0.0
    private var pickupLong: Double = 0.0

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
            driverStatusModel.latitude = lastLocation!!.latitude
            driverStatusModel.longitude = lastLocation!!.longitude
            model.changeDriverStatus(activity!!.baseContext, driverStatusModel)

            if (isOn) {
//                startSocketService()
                if (lastLocation != null) {
                    MainActivity.isUpdateLocationOn = true
                    val intent = Intent(activity, CustomLocationTestService::class.java)
//                    val intent = Intent(activity, CustomLocationService::class.java)
//                    val intent = Intent(activity, CustomJobIntentService::class.java)
                    val b = Bundle()
                    b.putDouble(USER_CURRENT_LAT, lastLocation!!.latitude)
                    b.putDouble(USER_CURRENT_LONG, lastLocation!!.longitude)
                    intent.putExtras(b)
//                    CustomJobIntentService.enqueueWork(activity!!,intent)
                    ContextCompat.startForegroundService(activity!!.baseContext, intent)
                }
            } else {
                MainActivity.isUpdateLocationOn = false
//                val intent = Intent(activity, CustomLocationService::class.java)
                val intent = Intent(activity, CustomLocationTestService::class.java)
                activity!!.stopService(intent)
            }
        }


        btnAccept.setOnClickListener {
            val args = Bundle()
            if (name != null) {
                val data: String = name!!
                args.putString(ORDER_DETAILS, data)
                Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment, args)
            } else {
                Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment)
            }
        }

        btnReject.setOnClickListener {
            if (activity != null) {
                val intent = Intent(activity, MainActivity::class.java)
                activity!!.finish()
                activity!!.startActivity(intent)
            }
        }


        mReceiver = FetchAddressResultReceiver(Handler())
    }

    override fun onMarkerClick(p0: Marker?) = false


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
        if (MainActivity.isUpdateLocationOn) {
            toggleSwitch.isOn = true
        }

        mReceiver!!.setReceiver(this)


        var jsonString = arguments?.getString(NOTIFICATION_DATA)
//        if (name !=null){
        if (jsonString != null) {
            header.visibility = View.VISIBLE
            driver_new_order_footer.visibility = View.VISIBLE
            driverOnOrOffContainer.visibility = View.GONE
            btn_detect_location.visibility = View.GONE



            val jsonObject: JSONObject? = JSONObject(jsonString)

            /* var parser = JsonParser()
             var mJson = parser.parse(jsonString)
             var gson = Gson()
             var `object` = gson.fromJson(mJson, MyDataObject::class.java)*/

            val pickupLocation : JSONObject  = jsonObject?.get("pickupLocation") as JSONObject
            val pickUpLong = pickupLocation.get("longitude")
            val pickUpLat = pickupLocation.get("latitude")

            val dropOffLocation : JSONObject  = jsonObject?.get("dropOffLocation") as JSONObject
            val dropOffLat = dropOffLocation.get("latitude")
            val dropOffLong = dropOffLocation.get("longitude")
           /* val dropOffLocation : DropOffLocation  = jsonObject?.get("dropOffLocation") as DropOffLocation
            val dropOffLat = dropOffLocation.latitude
            val dropOffLong = dropOffLocation.longitude*/

            /*tvClientName.text = notificationData?.orderRequest?.username
            tvRating.text = "" + notificationData?.orderRequest?.userRate
            tvTotalCost.text = "" + notificationData?.orderRequest?.cost
            tvPlaceDistance.text = "" + notificationData?.orderRequest?.distanceToPickup*/

//            tvTotalDistance.text = "" + notificationData?.orderRequest?.cost

            if (map != null) {
                drawPolyline(pickUpLat.toString().toDouble(), pickUpLong.toString().toDouble()
                        , dropOffLat.toString().toDouble(), dropOffLong.toString().toDouble())
            } else {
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

        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                if (map != null)
                    Handler().postDelayed({
                        detectLocation()
                    }, 2000)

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

                if (map != null && name != null) {
                    isMapInitialized = true
                    drawPolyline(location.latitude, location.longitude, pickupLat, pickupLong)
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


    private fun drawPolyline(pickupLat: Double, pickupLong: Double, dropOffLat: Double, dropOffLong: Double) {
        var x = LatLng(pickupLat, pickupLong)
        var y = LatLng(dropOffLat, dropOffLong)
        map?.addPolyline(PolylineOptions()
                .add(x)
                .add(y)
                .width(9f)
                .color(Color.RED)
        )
    }


    private fun startSocketService() {
        val socketServiceIntent = Intent(activity, SocketService::class.java)
        activity!!.startService(socketServiceIntent)
        activity!!.bindService(socketServiceIntent, NashmiApplication.mConnection, Context.BIND_AUTO_CREATE)
    }

}
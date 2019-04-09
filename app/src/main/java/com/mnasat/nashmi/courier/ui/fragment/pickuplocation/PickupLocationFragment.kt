package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.support.v4.app.ActivityCompat
import android.support.v4.app.ActivityOptionsCompat
import android.support.v4.app.Fragment
import android.support.v4.content.ContextCompat
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.Navigation
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.constant.AvoidType
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.appizona.yehiahd.fastsave.FastSave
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
import com.google.maps.DirectionsApiRequest
import com.google.maps.GeoApiContext
import com.google.maps.PendingResult
import com.google.maps.internal.PolylineEncoding
import com.google.maps.model.DirectionsResult
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.model.receive_user.Body
import com.mnasat.nashmi.courier.model.recieve_order.DropOffLocation
import com.mnasat.nashmi.courier.model.recieve_order.PickupLocation
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.*
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.pickuplocation.PickUpLocationActivity
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit


class PickupLocationFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener, FetchAddressResultReceiver.Receiver {


    private var mReceiver: FetchAddressResultReceiver? = null

    private var mGeoApiContext: GeoApiContext? = null

    private var map: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var lastLocation: Location? = null
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest
    private var locationUpdateState = false

    private var isMapInitialized: Boolean = false

    var toggleBtnStatus = false

    private var pickupItemLocation: LatLng? = null
    private var dropOffItemLocation: LatLng? = null

    lateinit var model: PickupLocationViewModel
    private lateinit var mainActivityViewModel: MainActivityViewModel


    var customServiceIntent: Intent? = null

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
    var jsonString: String? = null
    var orderId: String? = null
    var sendDriverLocationModel = SendDriverLocationModel()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        rootView = inflater.inflate(R.layout.activity_pick_up_location, container, false)

        val mapFragment = this.childFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)

        createLocationRequest()

        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)


        jsonString = arguments?.getString(NOTIFICATION_DATA)

        model = ViewModelProviders.of(this).get(PickupLocationViewModel::class.java)
        model.driverStatus.observe(this, Observer {
            if (it != null)
                Log.d("PickupLocationFragment", it)
        })

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!MainActivity.isFcmSent) {

            var updateFcmTokenModel = FcmModel()
            updateFcmTokenModel.fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
            model.updateFcmToken(updateFcmTokenModel)


            model.fcmTokenStatus.observe(this, Observer {
                Log.d("PickupLocationFragment", it)
            })
        }

//        toggleSwitch.isEnabled = false

        linear_layout_search_area.setOnClickListener {
            progress_bar_pickup_location.visibility = View.VISIBLE
            loadPlacePicker()
        }

        btn_detect_location.setOnClickListener {
            detectLocation()
        }


        /* model.isOnline.observe(this, Observer {
             if (it != null) {
                 if (it) toggleSwitch.isEnabled = true else toggleSwitch.isEnabled
             }
         })*/

        model.isDriverStatusChanged()
        model.mldIsDriverStatusChanged.observe(this, Observer {
            if (it != null) {
//                toggleSwitch.isEnabled = true
            }
        })




        toggleSwitch.setOnToggledListener { toggleableView, isOn ->
            val driverStatusModel = ChangeDriverStatusModel()
            driverStatusModel.isOnline = isOn
            driverStatusModel.latitude = lastLocation?.latitude
            driverStatusModel.longitude = lastLocation?.longitude
            model.changeDriverStatus(driverStatusModel)

            if (isOn) {
                enableToggleSwitch()

                if (lastLocation != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        customServiceIntent = Intent(activity, CustomLocationTestService::class.java)
                        val b = Bundle()
                        b.putDouble(USER_CURRENT_LAT, lastLocation!!.latitude)
                        b.putDouble(USER_CURRENT_LONG, lastLocation!!.longitude)
                        customServiceIntent!!.putExtras(b)
                        ContextCompat.startForegroundService(activity!!.baseContext, customServiceIntent!!)
                        activity?.bindService(customServiceIntent, CustomLocationTestService.mConnection, Context.BIND_AUTO_CREATE)

                        toggleBtnStatus = true
                    }else{
                        MainActivity.isUpdateLocationOn = false
//                        toggleSwitch.isOn = false
                        toggleBtnStatus = false
                        Toast.makeText(activity,getString(R.string.no_internet),Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                disableToggleSwitch()

                toggleBtnStatus = false
                MainActivity.isUpdateLocationOn = false
                if ((CustomLocationTestService.instance != null)/* && CustomLocationTestService?.instance?.connection!!.isConnected*/) {
                    CustomLocationTestService.instance?.connection?.disconnect()
                }
                val intent = Intent(activity, CustomLocationTestService::class.java)
                activity!!.stopService(intent)

            }
            Handler().postDelayed({
                if (toggleSwitch != null) {
                    toggleSwitch.isEnabled = true
                    toggleSwitch.isOn = toggleBtnStatus
                }
            }, 1000)
        }

        Handler().postDelayed({
            model.getDriverStatus()
        }, 500)


        model.driverMessage.observe(this, Observer {
            //            Toast.makeText(activity?.baseContext, it, Toast.LENGTH_SHORT).show()
        })


        btnAccept.setOnClickListener {
            CustomLocationTestService.instance?.setActivity(activity as MainActivity)
            sendDriverLocationModel.orderId = orderId
            CustomLocationTestService.instance?.sendMessage("AcceptOrder", sendDriverLocationModel)
            val args = Bundle()
            args.putString(LOCATION, jsonString)
            Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment, args)

        }

        btnReject.setOnClickListener {
            if (activity != null) {
                sendDriverLocationModel.orderId = orderId
                CustomLocationTestService.instance?.sendMessage("DeclineOrder", sendDriverLocationModel)

                val intent = Intent(activity, MainActivity::class.java)
                activity!!.finish()
                activity!!.startActivity(intent)
            }
        }

        mReceiver = FetchAddressResultReceiver(Handler())
    }

    fun enableToggleSwitch() {
        toggleSwitch.isEnabled = false
        toggleSwitch.colorDisabled = activity!!.resources.getColor(R.color.colorAccent)
    }

    fun disableToggleSwitch() {
        toggleSwitch.isEnabled = false
        toggleSwitch.colorDisabled = activity!!.resources.getColor(R.color.platinum)
        toggleSwitch.colorBorder = activity!!.resources.getColor(R.color.platinum)
    }

    /* fun launchBackgroundService() {
         MainActivity.isUpdateLocationOn = true

         if (lastLocation == null) {
             detectLocation()
             Handler().postDelayed({
                startService()
             },2000)
         }else{
            startService()
         }
     }*/

    /* fun startService(){
         customServiceIntent = Intent(activity, CustomLocationTestService::class.java)
         val b = Bundle()
         b.putDouble(USER_CURRENT_LAT, lastLocation!!.latitude)
         b.putDouble(USER_CURRENT_LONG, lastLocation!!.longitude)
         customServiceIntent!!.putExtras(b)
         ContextCompat.startForegroundService(activity!!.baseContext, customServiceIntent!!)
         activity?.bindService(customServiceIntent, CustomLocationTestService.mConnection, Context.BIND_AUTO_CREATE)
     }*/

    override fun onMarkerClick(p0: Marker?) = false


    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        //enable zoom
        map?.setOnMarkerClickListener(this)

        setUpMap()

        if (mGeoApiContext == null) {
            mGeoApiContext = GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()
        }


        if (jsonString != null) {
            header.visibility = View.VISIBLE
            driver_new_order_footer.visibility = View.VISIBLE
            driverOnOrOffContainer.visibility = View.GONE
            btn_detect_location.visibility = View.GONE


            val jsonObject: JSONObject? = JSONObject(jsonString)

            Log.d("PickupLocation Fragment", "" + jsonObject)

            val pickupLocation: JSONObject = jsonObject?.get("pickupLocation") as JSONObject
            val pickUpLong = pickupLocation.get("longitude")
            val pickUpLat = pickupLocation.get("latitude")

            val dropOffLocation: JSONObject = jsonObject.get("dropOffLocation") as JSONObject
            val dropOffLat = dropOffLocation.get("latitude")
            val dropOffLong = dropOffLocation.get("longitude")


            val buyerInfo: JSONObject = jsonObject.get("buyerInfo") as JSONObject

            tvClientName.text = buyerInfo.get("fullName").toString()
            tvRating.text = buyerInfo.get("rate").toString()
//            orderId = buyerInfo.get("id").toString()
            orderId = jsonObject.get("id").toString()

            val clientProfilePic = buyerInfo.get("profilePictureUrl").toString()
            if (clientProfilePic.isNotEmpty()) {
                Picasso
                        .with(activity)
                        .load(clientProfilePic)
                        .resize(100, 100)
                        .centerCrop()
                        .into(civClientImage)
            }

            val pickupGeoLocation = jsonObject.get("pickupGeoLocation")
            val dropOffGeoLocation = jsonObject.get("dropOffGeoLocation")

            tvPlaceName.text = pickupGeoLocation.toString()
            tvPlaceAddress.text = dropOffGeoLocation.toString()


            /* tvTotalCost.text = "" + notificationData?.orderRequest?.cost
             tvPlaceDistance.text = "" + notificationData?.orderRequest?.distanceToPickup
             tvTotalDistance.text = "" + notificationData?.orderRequest?.cost
             */

            pickupItemLocation = LatLng(pickUpLat.toString().toDouble(), pickUpLong.toString().toDouble())
            dropOffItemLocation = LatLng(dropOffLat.toString().toDouble(), dropOffLong.toString().toDouble())


            if (map != null) {
                Handler().postDelayed({
                    getDirections(pickupItemLocation!!, dropOffItemLocation!!)

                }, 3000)

            } else {
                isMapInitialized = false
            }


        }

    }


    private val gpsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "android.location.PROVIDERS_CHANGED") {
                val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {

                    if (map != null) {
                        tvEnableGps.visibility = View.GONE
                        Handler().postDelayed({

                            val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
                            map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                            placeMarkerOnMap(currentLatLng, 1)

                        }, 3000)

                    }

                } else {
                    tvEnableGps.visibility = View.VISIBLE
                }
            }

        }
    }

    override fun onDestroy() {
        super.onDestroy()
        /* if (isMyServiceRunning(CustomLocationTestService::class.java)) {
             val intent = Intent(activity, CustomLocationTestService::class.java)
             activity?.stopService(intent)
         }*/
       /* if (CustomLocationTestService.mConnection != null) {
            activity?.unbindService(CustomLocationTestService.mConnection)
        }*/
        fusedLocationClient.removeLocationUpdates(locationCallback)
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



        Handler().postDelayed({
            detectLocation()
        }, 3000)

    }

    override fun onPause() {
        super.onPause()

        if (gpsReceiver != null)
            activity!!.unregisterReceiver(gpsReceiver)
        fusedLocationClient.removeLocationUpdates(locationCallback)
        mReceiver!!.setReceiver(null)
    }

    override fun onStop() {
        super.onStop()
        fusedLocationClient.removeLocationUpdates(locationCallback)

    }


    override fun onResume() {
        super.onResume()
        (activity as MainActivity).enableActionBarBackButton()

        activity!!.registerReceiver(gpsReceiver, IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION))

        if (!locationUpdateState) {
            startLocationUpdates()
        }
        if (MainActivity.isUpdateLocationOn) {
            toggleSwitch.isOn = true
        }

        if ((lastLocation != null && (lastLocation!!.latitude == 0.0 || lastLocation!!.longitude == 0.0)) || lastLocation == null) {
            setUpMap()
        }

        mReceiver!!.setReceiver(this)
        model.listenToOrderDismiss()

        model.isOrderDismissed.observe(this, Observer {
            if (it != null && it == true) {
                val intent = Intent(activity, MainActivity::class.java)
                activity!!.finish()
                activity!!.startActivity(intent)
            }
        })


        if (FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) != null) {
            mainActivityViewModel.getDriverState()
            mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer {
                if (it != null) {
//                FastSave.getInstance().saveObject(DRIVER_STATE_OBEJCT,it)
                    val args = Bundle()
                    args.putSerializable(DRIVER_STATE_OBEJCT, it.response)
//                    navController!!.navigate(R.id.orderProcessFragment, args)
                    Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment, args)
                }
            })
        }


    }


    override fun onReceiveResult(resultCode: Int, resultData: Bundle) {

        if (resultCode == RC_FETSH_ADDRESS_RECEIVER) {
            mReceiver = FetchAddressResultReceiver(Handler())
            mReceiver!!.setReceiver(this)
        }

    }


    private fun isMyServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = activity?.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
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
                if (map != null) {
                    Handler().postDelayed({
                        detectLocation()
                    }, 2000)
                } else {
                    setUpMap()
                }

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
        if (activity != null && fusedLocationClient.lastLocation != null) {

            fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
                // Got last known location. In some rare situations this can be null.
                if (location != null) {
                    lastLocation = location
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    placeMarkerOnMap(currentLatLng, 1)
//                    toggleSwitch.isEnabled = true
                    /* if (map != null && name != null) {
                 isMapInitialized = true
                 drawPolyline(location.latitude, location.longitude, pickupLat, pickupLong)
             }*/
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


    private fun drawPolyline(pickupLat: Double, pickupLong: Double, dropOffLat: Double, dropOffLong: Double
                             , userCurrentLat: Double, userCurrentLong: Double) {


        var x = LatLng(pickupLat, pickupLong)
        var y = LatLng(dropOffLat, dropOffLong)
        var z = LatLng(userCurrentLat, userCurrentLong)
        if (userCurrentLat == 0.0 || userCurrentLong == 0.0) {
            map!!.addPolyline(PolylineOptions()
                    .add(x)
                    .add(y)
                    .width(9f)
                    .color(Color.YELLOW)
            )
        } else {
            map!!.addPolyline(PolylineOptions()
                    .add(x)
                    .add(y)
                    .add(z)
                    .width(9f)
                    .color(Color.YELLOW)

            )
        }


    }


    private fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng) {
        GoogleDirection.withServerKey(getString(R.string.google_maps_server_key_for_directions))
                .from(pickupLocation)
                .to(dropOffLocation)
                .avoid(AvoidType.FERRIES)
                .avoid(AvoidType.HIGHWAYS)
                .execute(object : DirectionCallback {

                    override fun onDirectionSuccess(direction: Direction, rawBody: String) {
                        if (direction.isOK) {
                            // Do something
                            Log.d("PickupLocation fragment", "Direction success")

                            var leg: Leg = direction.routeList[0].legList[0]
                            var directionPositionList: ArrayList<LatLng> = leg.directionPoint
                            var polylineOptions: PolylineOptions = DirectionConverter.createPolyline(activity, directionPositionList, 5, activity!!.resources.getColor(R.color.yellow_orange))
                            map!!.addPolyline(polylineOptions)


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

    private fun calculateDirections(pickupLocation: LatLng, dropOffLocation: LatLng) {
        Log.d("PickupLocation fragment", "calculateDirections: calculating directions.")

        val destination = com.google.maps.model.LatLng(
                dropOffLocation.latitude,
                dropOffLocation.longitude
        )
        val directions = DirectionsApiRequest(mGeoApiContext)

        directions.alternatives(false) //if true it will get all possible routes false gets the most efficient one
        directions.origin(

                com.google.maps.model.LatLng(
                        pickupLocation.latitude,
                        pickupLocation.longitude
                )
        )
        Log.d("PickupLocation fragment", "calculateDirections: destination: " + destination.toString())
        directions.destination(destination).setCallback(object : PendingResult.Callback<DirectionsResult> {
            override fun onResult(result: DirectionsResult) {
                addPolylinesToMap(result)
                Log.d("PickupLocation fragment", "calculateDirections: routes: " + result.routes[0].toString())
                Log.d("PickupLocation fragment", "calculateDirections: duration: " + result.routes[0].legs[0].duration)
                Log.d("PickupLocation fragment", "calculateDirections: distance: " + result.routes[0].legs[0].distance)
                Log.d("PickupLocation fragment", "calculateDirections: geocodedWayPoints: " + result.geocodedWaypoints[0].toString())
            }

            override fun onFailure(e: Throwable) {
                Log.e("PickupLocation fragment", "calculateDirections: Failed to get directions: " + e.message)

            }
        })
    }


    private fun addPolylinesToMap(result: DirectionsResult) {
        Handler(Looper.getMainLooper()).post {
            //because it gets different context
            Log.d("PickupLocation fragment", "run: result routes: " + result.routes.size)

            for (route in result.routes) {
                Log.d("PickupLocation fragment", "run: leg: " + route.legs[0].toString())
                val decodedPath = PolylineEncoding.decode(route.overviewPolyline.encodedPath)

                val newDecodedPath: ArrayList<LatLng> = ArrayList()

                // This loops through all the LatLng coordinates of ONE polyline.
                for (latLng in decodedPath) {

                    Log.d("PickupLocation fragment", "run: latlng: " + latLng.toString());

                    newDecodedPath.add(LatLng(
                            latLng.lat,
                            latLng.lng
                    ))
                }
                val polyline = map?.addPolyline(PolylineOptions().addAll(newDecodedPath))
                polyline?.color = ContextCompat.getColor(activity!!, R.color.yellow_orange)
//                polyline.isClickable = true
//                newDecodedPath.remove()

            }
        }
    }


    private fun startSocketService() {
        val socketServiceIntent = Intent(activity, SocketService::class.java)
        activity!!.startService(socketServiceIntent)
        activity!!.bindService(socketServiceIntent, NashmiApplication.mConnection, Context.BIND_AUTO_CREATE)
    }


}
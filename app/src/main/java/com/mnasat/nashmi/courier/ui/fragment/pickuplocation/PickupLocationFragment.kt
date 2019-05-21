package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

import android.annotation.SuppressLint
import android.app.Activity
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.*
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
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
import android.widget.FrameLayout
import android.widget.Toast
import androidx.navigation.Navigation
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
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
import com.google.maps.GeoApiContext
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.*
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import java.io.IOException


class PickupLocationFragment : Fragment(), OnMapReadyCallback, GoogleMap.OnMarkerClickListener, FetchAddressResultReceiver.Receiver {

    private val TAG = PickupLocationFragment::class.java.simpleName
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
    var lastKnownLatLng: LatLng? = null
    var customServiceIntent: Intent? = null
    private var response = Response()

    companion object {
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
        const val REQUEST_CHECK_SETTINGS = 2
        private const val PLACE_PICKER_REQUEST = 3
    }

    private var polylineArray: ArrayList<Polyline>? = null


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
    var isToggleOn = false
    var sendDriverLocationModel = SendDriverLocationModel()
    var acceptOrderModel = com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel()
    lateinit var ivMask: FrameLayout

    @SuppressLint("LogNotTimber")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.activity_pick_up_location, container, false)

        val mapFragment = this.childFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)
        ivMask = rootView.findViewById(R.id.ivMask)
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

    @SuppressLint("LogNotTimber")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isAdded)
            (activity as MainActivity).clearSelectedMenuItem()

        if (!MainActivity.isFcmSent) {
            var updateFcmTokenModel = FcmModel()
            updateFcmTokenModel.fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
            Log.d(TAG, "Firebase token: " + FastSave.getInstance().getString(FIREBASE_TOKEN, ""))
            model.updateFcmToken(updateFcmTokenModel)
            model.fcmTokenStatus.observe(this, Observer {
                Log.d("PickupLocationFragment", it)

            })
        }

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
            driverStatusModel.latitude = lastLocation?.latitude
            driverStatusModel.longitude = lastLocation?.longitude
            model.changeDriverStatus(driverStatusModel)

            if (isOn) {
                enableToggleSwitch()
                launchService()
            } else {
                disableToggleSwitch()
                stopService()
            }
            Handler().postDelayed({
                if (toggleSwitch != null) {
                    toggleSwitch.isEnabled = true
                    toggleSwitch.isOn = toggleBtnStatus
                }
            }, 2000)
        }

        model.driverStatusResponseLiveData.observe(this, Observer {
            val lat = it?.response?.latitude
            val lng = it?.response?.longitude
            if (lat != null && lng != null)
                lastKnownLatLng = LatLng(lat.toDouble(), lng.toDouble())
        })

        model.driverMessage.observe(this, Observer {
        })

        btnAccept.setOnClickListener {
            //  SocketService.instance?.setActivity(activity as MainActivity)
            acceptOrderModel.orderId = orderId
//            SocketService.instance?.connection?.connect()
            SocketService.instance?.sendMessage("AcceptOrder", acceptOrderModel)
            val args = Bundle()
            args.putString(LOCATION, jsonString)
            Navigation.findNavController(rootView).navigate(R.id.orderProcessFragment, args)

        }

        btnReject.setOnClickListener {
            if (activity != null) {
                acceptOrderModel.orderId = orderId
                SocketService.instance?.sendMessage("DeclineOrder", acceptOrderModel)
                activity?.recreate()
                /* Handler().postDelayed({
                     val intent = Intent(activity, MainActivity::class.java)
                     activity!!.finish()
                     activity!!.startActivity(intent)
                 }, 0)*/
            }
        }

        if (jsonString != null) {

            disableBackButton(rootView)
            header?.visibility = View.VISIBLE
            driver_new_order_footer?.visibility = View.VISIBLE
            driverOnOrOffContainer?.visibility = View.GONE
            btn_detect_location?.visibility = View.GONE
            (activity as MainActivity).enableOrDisableToolbarMenuButton(false)
            response = Parser.getClientDataFromJson(jsonString!!)
            setUIData()

            if (map != null) {
                Handler().postDelayed({
                    getDirections(pickupItemLocation!!, dropOffItemLocation!!)
//                    getGoogleDirections(pickupItemLocation!!, dropOffItemLocation!!)
                }, 3000)

            } else {
                isMapInitialized = false
            }
        } else {
            (activity as MainActivity).enableOrDisableToolbarMenuButton(true)
        }
        mReceiver = FetchAddressResultReceiver(Handler())
    }

    private fun launchService() {
        if (NetworkingUtils.isNetworkConnected) {
            customServiceIntent = Intent(activity, SocketService::class.java)
            val b = Bundle()
            if (lastLocation != null) {
                b.putDouble(USER_CURRENT_LAT, lastLocation!!.latitude)
                b.putDouble(USER_CURRENT_LONG, lastLocation!!.longitude)
            } else {
                b.putDouble(USER_CURRENT_LAT, lastKnownLatLng!!.latitude)
                b.putDouble(USER_CURRENT_LONG, lastKnownLatLng!!.longitude)
            }
            customServiceIntent!!.putExtras(b)
            ContextCompat.startForegroundService(activity!!.baseContext, customServiceIntent!!)
            //for taking an object from service
            activity?.bindService(customServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
            toggleBtnStatus = true

        } else {
            MainActivity.isUpdateLocationOn = false
            toggleBtnStatus = false
            Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
        }
    }


    private fun stopService() {
        toggleBtnStatus = false
        MainActivity.isUpdateLocationOn = false
        if ((SocketService.instance != null)/* && SocketService?.instance?.connection!!.isConnected*/) {
            SocketService.instance?.connection?.disconnect()
            SocketService.instance?.disConnectSocket()
        }
        if (SocketService.isSocketConnected) {
            try {
            val intent = Intent(activity, SocketService::class.java)
            activity!!.stopService(intent)
            activity!!.unbindService(SocketService.mConnection)
            } catch(e : RuntimeException) {
                e.printStackTrace()
            } catch (e : IllegalArgumentException){
                e.printStackTrace()
            } catch (e : NullPointerException){
                e.printStackTrace()
            }
        }
    }

    private fun enableToggleSwitch() {
        toggleSwitch.isEnabled = false
        toggleSwitch.colorDisabled = activity!!.resources.getColor(R.color.colorAccent)
    }

    private fun disableToggleSwitch() {
        toggleSwitch.isEnabled = false
        toggleSwitch.colorDisabled = activity!!.resources.getColor(R.color.platinum)
        toggleSwitch.colorBorder = activity!!.resources.getColor(R.color.platinum)
    }

    override fun onMarkerClick(p0: Marker?) = false

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map?.uiSettings?.isCompassEnabled = false
        map?.setOnMarkerClickListener(this)
        setMapStyle(map!!, activity!!, TAG)
        setUpMap()

        if (mGeoApiContext == null) {
            mGeoApiContext = GeoApiContext.Builder().apiKey(getString(R.string.google_maps_key)).build()
        }

        if (jsonString != null) {

            if (map != null) {
                Handler().postDelayed({
                    getDirections(pickupItemLocation!!, dropOffItemLocation!!)
//                    getGoogleDirections(pickupItemLocation!!, dropOffItemLocation!!)
                }, 3000)

            } else {
                isMapInitialized = false
            }
        } /*else {
            (activity as MainActivity).enableOrDisableToolbarMenuButton(true)
        }*/
    }

    private fun setUIData() {
        tvClientName.text = response.user.fullName
        tvRating.text = response.user.rate.toString()
        orderId = response.order.id
        val clientProfilePic = response.user.profilePictureUrl
        if (clientProfilePic.isNotEmpty()) {
            Picasso
                    .with(activity)
                    .load(clientProfilePic)
                    .resize(100, 100)
                    .centerCrop()
                    .into(civClientImage)
        }
        val pickupGeoLocation = response.order.pickupGeoLocation
        val dropOffGeoLocation = response.order.dropOffGeoLocation
        tvPlaceName.text = pickupGeoLocation.toString()
        tvPlaceAddress.text = dropOffGeoLocation.toString()
        /* tvTotalCost.text = "" + notificationData?.orderRequest?.cost
         tvPlaceDistance.text = "" + notificationData?.orderRequest?.distanceToPickup
         tvTotalDistance.text = "" + notificationData?.orderRequest?.cost
         */
        pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
        dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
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

    private val gpsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "android.location.PROVIDERS_CHANGED") {
                val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    if (map != null) {
                        tvEnableGps.visibility = View.GONE
                        Handler().postDelayed({
                            val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
                            map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f)
                            )
                            placeMarkerOnMap(currentLatLng, 1)
                        }, 3000)
                    }
                } else {
                    tvEnableGps.visibility = View.VISIBLE
                }
            }
        }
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

        Handler().postDelayed({ ivMask.visibility = View.GONE }, 1500)
        Handler().postDelayed({ detectLocation() }, 3000)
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

    override fun onDestroy() {
        super.onDestroy()
        stopService()
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showToolbarButtonsButton()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()

        model.isOnline.observe(this, Observer {
            if (it != null && it == true) {
                toggleSwitch.isOn = true
                launchService()
            }
        })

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

                }
            }
        }
    }

    @SuppressLint("LogNotTimber")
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

    @SuppressLint("LogNotTimber")
    private fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng) {
        if (activity != null)
            GoogleDirection.withServerKey(getString(R.string.google_maps_server_key_for_directions))
                    .from(pickupLocation)
                    .to(dropOffLocation)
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


}
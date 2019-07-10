package com.mnasat.nashmi.courier.ui.fragment

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.annotation.SuppressLint
import android.app.Activity
import android.arch.lifecycle.MutableLiveData
import android.arch.lifecycle.Observer
import android.arch.lifecycle.ViewModelProviders
import android.content.*
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.support.v4.app.ActivityCompat
import android.support.v4.app.ActivityOptionsCompat
import android.support.v4.app.Fragment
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
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.PolylineOptions
import com.google.maps.GeoApiContext

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.service.FetchAddressResultReceiver
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.ui.activity.LocationPermissionActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationFragment
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationViewModel
import com.mnasat.nashmi.courier.utilis.*
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.lang.ClassCastException
import java.math.BigDecimal
import java.util.ArrayList
import kotlin.coroutines.CoroutineContext

class AccOrRejOrderFragment : Fragment(), OnMapReadyCallback
        , GoogleMap.OnMarkerClickListener
        , FetchAddressResultReceiver.Receiver
        , CoroutineScope {


    override val coroutineContext: CoroutineContext
        get() = Dispatchers.IO + Job()


    private var listener: OnAccOrRejOrderFragmentListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        job = Job()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                lastLocation = p0.lastLocation
            }
        }
    }


    private val TAG = PickupLocationFragment::class.java.simpleName
    private var job: Job? = Job()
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
    private var observeOrderDetails = MutableLiveData<Response>()
    var counter = 0
    var rootView: View? = null
    var clientData: String? = null
    var orderId: String? = null
    var acceptOrderModel = com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel()
    lateinit var ivMask: FrameLayout
    private var mListener: OnAccOrRejOrderFragmentListener? = null


    companion object {
        private var instance: AccOrRejOrderFragment? = null;
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
        const val REQUEST_CHECK_SETTINGS = 2
        private const val PLACE_PICKER_REQUEST = 3


        @JvmStatic
        fun newInstance(): AccOrRejOrderFragment {
            if (instance == null) {
                instance = AccOrRejOrderFragment()
            }
            return instance!!
        }

    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {

        rootView = inflater.inflate(R.layout.activity_pick_up_location, container, false)

        val mapFragment = this.childFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync(this)
        ivMask = rootView!!.findViewById(R.id.ivMask)
        createLocationRequest()

        clientData = arguments?.getString(NOTIFICATION_DATA)

        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)

        model = ViewModelProviders.of(this).get(PickupLocationViewModel::class.java)

        model.subscribeSocketError()
        return rootView
    }


    @SuppressLint("LogNotTimber")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (isAdded)
            (activity as MainActivity).clearSelectedMenuItem()

        model.listenToDeclineOrder()

        acceptOrRejectUi(clientData!!)

        btnAccept.setOnClickListener {
            //            dismissView()
            btnAccept.isEnabled = false
            acceptOrderModel.orderId = orderId
            SocketService.instance?.sendMessage("AcceptOrder", acceptOrderModel)
            val args = Bundle()
            args.putSerializable(LOCATION, response)
            mListener?.onOrderAccepted(args)
            mListener?.onAccOrRejOrderFragmentInteraction()
            btnAccept.isEnabled = true
        }

        btnReject.setOnClickListener {
            if (activity != null) {
                acceptOrderModel.orderId = orderId
                SocketService.instance?.sendMessage("DeclineOrder", acceptOrderModel)
            }
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
       /* if (context is OnAccOrRejOrderFragmentListener) {
            listener = context
        } else {
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
        }*/
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }


    private fun calcDistanceBetweenTwoLocations(pickupLocationLat: Double?, pickupLocationLng: Double?,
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

    private fun animateAcceptAndRejectToGone() {
        slideDownAnimation(driver_new_order_footer)
        slideUpAnimation(header)
    }

    private fun slideDownAnimation(view: View) {
        view.animate()
                .translationY(view.height.toFloat())
                /*.alpha(0.0f)*/
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        super.onAnimationEnd(animation)
                        if (view != null)
                            view.visibility = View.GONE
                    }
                })
    }

    private fun slideUpAnimation(view: View) {
        view.animate()
                .translationY(0 - view.height.toFloat())
                /*.alpha(0.0f)*/
                .setListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        super.onAnimationEnd(animation)
                        if (view != null)
                            view.visibility = View.GONE
                    }
                })
    }

    private fun acceptOrRejectUi(orderDetails: String) {
        disableBackButton(rootView!!, true, activity!!)
        header?.visibility = View.VISIBLE
        driver_new_order_footer?.visibility = View.VISIBLE
        driverOnOrOffContainer?.visibility = View.GONE
        btn_detect_location?.visibility = View.GONE
        (activity as MainActivity).enableOrDisableToolbarMenuButton(false)

        try {
            job = launch(Dispatchers.IO) {
                response = Parser.getClientDataFromJson(orderDetails)
                observeOrderDetails.postValue(response)
            }

        } catch (e: ClassCastException) {
            e.printStackTrace()
        }

        observeOrderDetails.observe(this, Observer {
            if (it != null) {
                setUIData()
            }
        })

        if (map != null && pickupItemLocation != null && dropOffItemLocation != null && activity != null) {
            Handler().postDelayed({
                getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map!!)
            }, 200)

        } else {
            isMapInitialized = false
        }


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

        if (clientData != null) {
            if (map != null && pickupItemLocation != null && dropOffItemLocation != null && activity != null) {
                Handler().postDelayed({
                    getDirections(pickupItemLocation!!, dropOffItemLocation!!, activity!!, map!!)
                }, 0)

            } else {
                isMapInitialized = false
            }
        }

    }

    private fun setUIData() {
        tvClientName.text = response?.user?.fullName
        tvRating.text = response?.user?.rate?.toString()
        tvTotalCost.text = "" + response?.price
        val calculatedPlaceDistance = round(response?.distance.toFloat(), 1)
        tvTotalDistance.text = "" + calculatedPlaceDistance + getString(R.string.km)
        orderId = response?.order?.id
        FastSave.getInstance().saveString(ORDER_ID, orderId)
        val clientProfilePic = response?.user?.profilePictureUrl
        if (clientProfilePic != null && clientProfilePic.isNotEmpty()) {
            Picasso
                    .with(activity)
                    .load(clientProfilePic)
                    .resize(100, 100)
                    .centerCrop()
                    .into(civClientImage)
        }
        val pickupGeoLocation = response?.order?.pickupGeoLocation
        val dropOffGeoLocation = response?.order?.dropOffGeoLocation
        tvPlaceName?.text = pickupGeoLocation.toString()
        tvPlaceAddress?.text = dropOffGeoLocation.toString()


        Handler().postDelayed({
            var calculatedDistance: BigDecimal? = null
            var calculatedAddressDistance: BigDecimal? = null

//            launch {
            calculatedDistance = round(calcDistanceBetweenTwoLocations(
                    lastLocation?.latitude,
                    lastLocation?.longitude,
                    response.order?.pickupLocation?.latitude,
                    response.order?.pickupLocation?.longitude
            ), 1)

            calculatedAddressDistance = round(calcDistanceBetweenTwoLocations(
                    response.order?.pickupLocation?.latitude,
                    response.order?.pickupLocation?.longitude,
                    response.order?.dropOffLocation?.latitude,
                    response.order?.dropOffLocation?.longitude)
                    , 1)
//            }

            tvPlaceDistance?.text = "" + calculatedDistance + "Km"
            tvAddressDistance?.text = "" + calculatedAddressDistance + "Km"

        }, 1000)

        if (response.order != null) {
            pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
            dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
        }
    }


    private val gpsReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "android.location.PROVIDERS_CHANGED") {
                val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    if (map != null) {
                        tvEnableGps.visibility = View.GONE
                        val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
                        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f)
                        )
                        placeMarkerOnMap(currentLatLng, 1, map!!, activity!!)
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
            counter++
            if (counter < 2)
                ActivityCompat.requestPermissions(activity!!,
                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), PickupLocationFragment.LOCATION_PERMISSION_REQUEST_CODE)
            else {
                ivMask.visibility = View.GONE
                //  User has denied permission once but he didn't clicked on "Never Show again" check box
                if (ActivityCompat.shouldShowRequestPermissionRationale(activity!!,
                                android.Manifest.permission.ACCESS_FINE_LOCATION)) {
                    //Prompt the user once explanation has been shown
                    showErrorToast(activity!!, getString(R.string.permission_denied))
                    startActivity(Intent(activity, LocationPermissionActivity::class.java))
                }
            }
            return
        }
        map?.isMyLocationEnabled = false
        //Changing the Map Type
        map?.mapType = GoogleMap.MAP_TYPE_NORMAL
        ivMask.visibility = View.GONE
        detectLocation(true)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            PickupLocationFragment.LOCATION_PERMISSION_REQUEST_CODE ->
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    onMapReady(map!!)
                }
        }
    }

    override fun onPause() {
        super.onPause()
        activity!!.unregisterReceiver(gpsReceiver)
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onStop() {
        super.onStop()
        fusedLocationClient.removeLocationUpdates(locationCallback)

    }

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbarButtonsButton(true)
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
        (activity as MainActivity).showOrHideNotificationButton(true)
        if (isAdded) {
            model.declineOrderResponse.observe(this, Observer {
                if (it != null) {
                    progressBar.visibility = View.GONE
                    mListener?.onAccOrRejOrderFragmentInteraction()
                }
            })

            model.socketErrorType.observe(this, Observer {
                if (it != null && it == DISALLOWED_OPERATION) {
                    activity?.runOnUiThread(kotlinx.coroutines.Runnable {
                        //                        dismissView()
                        mListener?.onAccOrRejOrderFragmentInteraction()

                    })
                }
            })
        }

        activity!!.registerReceiver(gpsReceiver, IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION))

        if (!locationUpdateState) {
            startLocationUpdates(activity!!, locationCallback, locationRequest, fusedLocationClient)
        }
        if (MainActivity.isUpdateLocationOn) {
            toggleSwitch.isOn = true
        }

        if ((lastLocation != null && (lastLocation!!.latitude == 0.0 || lastLocation!!.longitude == 0.0)) || lastLocation == null) {
            setUpMap()
        }

        model.listenToOrderDismiss()

        model.isOrderDismissed.observe(this, Observer {
            if (it != null) {
                mListener?.onAccOrRejOrderFragmentInteraction()
            }
        })

        if (FastSave.getInstance().getObject(REQUESTED_ORDER_DETAILS, GetDriverOrderStatesResponse::class.java) != null) {
            mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer {
                if (it != null) {
                    val args = Bundle()
                    args.putSerializable(DRIVER_STATE_OBEJCT, it.response)
                    Navigation.findNavController(rootView!!).navigate(R.id.orderProcessFragment, args)
                }
            })
        }
    }

    override fun onReceiveResult(resultCode: Int, resultData: Bundle) {
        if (resultCode == RC_FETSH_ADDRESS_RECEIVER) {
            mReceiver!!.setReceiver(this)
        }
    }

    private fun dismissView() {
        driverOnOrOffContainer.visibility = View.VISIBLE
        btn_detect_location.visibility = View.VISIBLE
        map?.clear()
        detectLocation(false)
        animateAcceptAndRejectToGone()
        Handler().postDelayed({
            (activity as MainActivity).enableOrDisableToolbarMenuButton(true)
            disableBackButton(rootView!!, false, activity!!)
        }, 1000)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == Activity.RESULT_OK) {
                locationUpdateState = true
                startLocationUpdates(activity!!, locationCallback, locationRequest, fusedLocationClient)
            }
        }
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (resultCode == Activity.RESULT_OK) {
                if (map != null) {
                    detectLocation(true)
                }
            }
        }
        if (requestCode == PLACE_PICKER_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                val place = PlacePicker.getPlace(data, activity)
                placeMarkerOnMap(place.latLng, 0, map!!, activity!!)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(place.latLng, 15f))
            }
            progress_bar_pickup_location.visibility = View.INVISIBLE
        }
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
            try {
                startLocationUpdates(activity!!, locationCallback, locationRequest, fusedLocationClient)

            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        }
        task.addOnFailureListener { e ->
            if (e is ResolvableApiException) {
                try {

                    e.startResolutionForResult(activity,
                            PickupLocationFragment.REQUEST_CHECK_SETTINGS)
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                }
            }
        }
    }


    @SuppressLint("MissingPermission")
    private fun detectLocation(animateCamera: Boolean) {
        if (activity != null && fusedLocationClient.lastLocation != null) {
            fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
                // Got last known location. In some rare situations this can be null.
                if (location != null) {
                    lastLocation = location
                    val currentLatLng = LatLng(location.latitude, location.longitude)
                    if (animateCamera)
                        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    else
                        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    placeMarkerOnMap(currentLatLng, 1, map!!, activity!!)
                }
            }
        }
    }


    @SuppressLint("LogNotTimber")
    fun getDirections(pickupLocation: LatLng, dropOffLocation: LatLng, activity: Activity, map: GoogleMap) {
        GoogleDirection.withServerKey(activity.getString(R.string.google_maps_server_key_for_directions))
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
                            map.addPolyline(polylineOptions)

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

    interface OnAccOrRejOrderFragmentListener {
        fun onAccOrRejOrderFragmentInteraction()
        fun onOrderAccepted(orderDetails: Bundle)
    }

}

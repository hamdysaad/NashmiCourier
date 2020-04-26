package com.mnasat.nashmi.courier.ui.fragment.pickuplocation

//import com.logicbeanzs.carrouteanimation.CarMoveAnim
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.graphics.Color
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.*
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import com.akexorcist.googledirection.DirectionCallback
import com.akexorcist.googledirection.GoogleDirection
import com.akexorcist.googledirection.model.Direction
import com.akexorcist.googledirection.model.Leg
import com.akexorcist.googledirection.util.DirectionConverter
import com.appizona.yehiahd.fastsave.FastSave
import com.github.angads25.toggle.interfaces.OnToggledListener
import com.github.angads25.toggle.model.ToggleableView
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.location.places.ui.PlacePicker
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.recievers.BatteryReceiver
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.service.SignalRService
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.DECLINE_ORDER
import com.mnasat.nashmi.courier.ui.activity.LocationPermissionActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityListener
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.fragment.nearby_orders.NearbyOrdersViewModel
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PolygonUtils.areas
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_pick_up_location.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.*
import kotlin.coroutines.CoroutineContext


const val CURRENT_LOCATION_MARKER = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val DIMMED_MARKER_TAG = 4
const val EXTRA_FEES = "3"
const val ORDER_PACKAGE = "2"
const val SPECIAL_SERVICE = "4"
const val IS_EXTRA = "0.0"
const val FIVE_SECONDS = 5000L


open class PickupLocationFragment : androidx.fragment.app.Fragment()
        , OnMapReadyCallback
        , GoogleMap.OnMarkerClickListener
        , CoroutineScope, MainActivityListener
        , View.OnClickListener, OnToggledListener
        , OrderDetailsAdapter.OnItemClickListener
        , View.OnTouchListener
        , GestureDetector.OnDoubleTapListener, GoogleMap.OnInfoWindowClickListener {


    override fun onOrderDetailsItemClick(pos: Int) {

    }

    interface OnPickupLocationFragmentInteract {
        fun onPickupLocationFragmentInteract(isOnline: Boolean, lastLocation: Location?)
        fun onPickupLocationFragmentInteract(orderDetails: Response/*, lastLocation: Location*/)
        fun onOrderAccepted(orderDetails: Response)
        fun onOrderPanelInterAction()
    }


    override fun onMainActivityInteract(orderDetails: String) {
        try {
            orderReceivedCounter++

            if (orderReceivedCounter == 1) {
                if (NetworkingUtils.isNetworkConnected) {
                    isOrderFromSocket = true
                    isOrderAccepted = false
                    clientData = orderDetails
                    acceptOrRejectUi()
                    model.listenToDeclineOrder()
                    model.listenOnQueue()
                    model.listenToOrderDismiss()
                } else
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()

            }
        } catch (e: Exception) {

        }


    }

    private lateinit var batteryReceiver: BatteryReceiver
    private var isFromListQueue = false
    private var orderReceivedCounter: Int = 0
    private var isInBolygon: Boolean? = null
    private var isInBolygonLiveData = MutableLiveData<Boolean>()
    private var isOrderAccepted = false
    private var listQueueOrderDetails: Response? = null
    override val coroutineContext: CoroutineContext
        get() = Dispatchers.Main + job!!


    private val TAG = PickupLocationFragment::class.java.simpleName
    private var job: Job? = null
    var map: GoogleMap? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    var lastLocation: Location? = null
    var lastLocationLiveData = MutableLiveData<Location>()
    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRequest: LocationRequest
    private var locationUpdateState = false
    var isMapInitialized: Boolean = false
    var toggleBtnStatus = false
    var pickupItemLocation: LatLng? = null
    var dropOffItemLocation: LatLng? = null
    lateinit var model: PickupLocationViewModel
    lateinit var mainActivityViewModel: MainActivityViewModel
    var lastKnownLatLng: LatLng? = null
    var response = Response()
    var observeOrderDetails = MutableLiveData<Response>()

    var counter = 0
    lateinit var rootView: View
    var clientData: String? = null
    var orderId: String? = null
    var acceptOrderModel = com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel()
    private var mListener: OnPickupLocationFragmentInteract? = null
    var isOrderFromSocket = false
    var isOnline = false
    val imageBaseUrl = ApiUrls.BASE_URL + "identity/"
    var currentLatLng: LatLng? = null
    private var isFirstLaunch = false
    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
    private var orderItems: ArrayList<Item> = ArrayList()
    private var extraStoresItems: ArrayList<Item> = ArrayList()
    private var isOrderDetailsExpanded = false
    private var gestureDetector: GestureDetector? = null
    private var mapMarker: Marker? = null
    private lateinit var sharedViewModel: SharedViewModel
    private var currentLocationMarker: Marker? = null
    private var pickupLocationMarker: Marker? = null
    private var dropOffLocationMarker: Marker? = null
    private var isAccpetOrder = false
    private lateinit var listQueueViewModel: NearbyOrdersViewModel
    private lateinit var mProvider: HeatmapTileProvider
    private lateinit var mOverlay: TileOverlay
    private var ordersPoints = mutableMapOf<String, LatLng>()


    companion object {
        const val LOCATION_PERMISSION_REQUEST_CODE = 1
        const val REQUEST_CHECK_SETTINGS = 2
        private const val PLACE_PICKER_REQUEST = 3
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        batteryReceiver = BatteryReceiver()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(p0: LocationResult) {
                super.onLocationResult(p0)
                lastLocation = p0.lastLocation
            }
        }

        activity?.runOnUiThread {
            createLocationRequest()
        }

        if (locationRequest != null) {
            observeLocationRequestPriority()
        }

    }


    var mapFragment: SupportMapFragment? = null
    @SuppressLint("LogNotTimber")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.activity_pick_up_location, container, false)

        mapFragment = this.childFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment!!.getMapAsync(this)
        job = Job()

        return rootView
    }

    @SuppressLint("LogNotTimber")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        model = ViewModelProviders.of(this).get(PickupLocationViewModel::class.java)

        if (isAdded) (activity as MainActivity).clearSelectedMenuItem()


        detectGestureSwipe()
        initOrderDetailsList()
        initExtraStoreOrderDetailsList()

        checkListQueueOrder()

        btn_detect_location.setOnClickListener(this)
        btnAccept.setOnClickListener(this)
        btnReject.setOnClickListener(this)
        toggleSwitch.setOnToggledListener(this)
        orderPanelContainer.setOnClickListener(this)
        /* ivHome.setOnClickListener(this)
         ivStore.setOnClickListener(this)*/

        observeQueue()
        listenToManualAssign()



        model.ordersHitMapAPIResponse.observe(this, Observer { nearstHeatPoints ->
            ordersPoints = nearstHeatPoints
            drawHeatMap()
        })




        if (SocketService.isSocketConnected) {
//            ServiceUtils.setStopService(true, context!!)
//            MainActivity.instance?.stopService()
            toggleSwitch.isOn = true

        } else {
    //        MainActivity.instance?.launchServiceThroughBroadcast()
            toggleSwitch.isOn = false

        }

    }

    private fun listenToManualAssign() {
        model.manualAssignLiveData.observe(this, Observer { it ->
            acceptOrder()
        })
    }

    private fun observeQueue() {
        model.addedToQueueLiveData.observe(this, Observer { newHeatPoint ->
            ordersPoints.putAll(newHeatPoint)
            updateHeatMap()
        })

        model.removedFromQueueLiveData.observe(this, Observer { removedOrderId ->
            ordersPoints.remove(removedOrderId)
            updateHeatMap()
        })
    }

    private fun updateHeatMap() {
        if (!::mProvider.isInitialized)
            return

        map!!.clear()

        drawHeatMap()
    }


    private fun drawHeatMap() {
        if (ordersPoints.isEmpty())
            return

        val redHeat: IntArray = intArrayOf(Color.rgb(255, 0, 0))
        val startPoints: FloatArray = floatArrayOf(1f)
        val gradientGreen = Gradient(redHeat, startPoints)


        mProvider = HeatmapTileProvider.Builder()
                .data(ordersPoints.values)
                .radius(50)
                .gradient(gradientGreen)
                .build()

        try {
            mOverlay = map!!.addTileOverlay(TileOverlayOptions().tileProvider(mProvider))
        } catch (e: Exception) {
        }

    }


    private fun checkListQueueOrder() {
        if (arguments?.getBoolean(ORDER_FROM_LIST_QUEUE) != null)
            isFromListQueue = arguments?.getBoolean(ORDER_FROM_LIST_QUEUE)!!
        if (arguments?.getSerializable(LIST_QUEUE_ORDER_DETAILS) != null) {
            listQueueOrderDetails = arguments?.getSerializable(LIST_QUEUE_ORDER_DETAILS) as Response
            clientData = listQueueOrderDetails.toString()
            response = listQueueOrderDetails!!
            acceptOrRejectUi()
            Log.d(TAG, "Order from list queue: " + response.toString())
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(v: View?, event: MotionEvent?): Boolean {
        Log.d(TAG, "onTouch: ");
        gestureDetector!!.onTouchEvent(event)
        return true
    }


    override fun onDoubleTap(event: MotionEvent?): Boolean {
        Log.d(TAG, "onDoubleTap: $event")
        return true
    }

    override fun onDoubleTapEvent(event: MotionEvent?): Boolean {
        Log.d(TAG, "onDoubleTapEvent: $event")
        return true
    }

    override fun onSingleTapConfirmed(event: MotionEvent?): Boolean {
        Log.d(TAG, "onSingleTapConfirmed: $event")
        try {
            isOrderDetailsExpanded =
                    if (!isOrderDetailsExpanded) {
                        moveViewUpVertically(orderItemsContainer)
                        tvProductsDummy?.visibility = View.VISIBLE

                        extraStoreVisibility()
                        true
                    } else {
                        moveViewDownVertically(orderItemsContainer)
                        tvProductsDummy.visibility = View.GONE
                        hideExtraStore()

                        false
                    }
        } catch (e: IllegalStateException) {

        }

        return true
    }


    private fun detectGestureSwipe() {
        gestureDetector = GestureDetector(activity, object : OnSwipeListener() {
            override fun onSwipe(direction: Direction): Boolean {
                if (direction === Direction.up) {
                    //do your stuff
                    Log.d(TAG, "onSwipe: up")
                    moveViewUpVertically(orderItemsContainer)
                    tvProductsDummy.visibility = View.VISIBLE
                    extraStoreVisibility()
                    isOrderDetailsExpanded = true
                    orderItemsContainer.performClick()
                }

                if (direction === Direction.down) {

                    Log.d(TAG, "onSwipe: down")
                    moveViewDownVertically(orderItemsContainer)
                    tvProductsDummy.visibility = View.GONE
                    hideExtraStore()
                    isOrderDetailsExpanded = false

                    orderItemsContainer.performClick()

                }
                return true
            }
        })
        orderItemsContainer.setOnTouchListener(this)
        gestureDetector!!.setOnDoubleTapListener(this)
    }


    private fun extraStoreVisibility() {
        if (response?.order != null) {
            when {
                response.order.extraStoreFee.toString() != IS_EXTRA -> {
                    extraStoreContainer.visibility = View.VISIBLE
                    rvExtraStoreItems.visibility = View.VISIBLE

                }
                else -> {
                    extraStoreContainer.visibility = View.GONE
                    rvExtraStoreItems.visibility = View.GONE
                }
            }
        }
    }

    private fun hideExtraStore() {
        extraStoreContainer.visibility = View.GONE
        rvExtraStoreItems.visibility = View.GONE
    }

    private fun initOrderDetailsList() {
        rvOrderItems?.layoutManager = LinearLayoutManager(context)
        orderDetailsAdapter = OrderDetailsAdapter(orderItems, context!!, this)
        rvOrderItems?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList() {
        rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
        extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraStoresItems, context!!, this)
        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)
        sharedViewModel = ViewModelProviders.of(activity!!).get(SharedViewModel::class.java)
        listQueueViewModel = ViewModelProviders.of(this).get(NearbyOrdersViewModel::class.java)


        //wait until socket is connected
        Handler().postDelayed({
            orderPanelContainer?.visibility = View.VISIBLE
        }, 2000)

        if (NetworkingUtils.isNetworkConnected) {
            model.listenToDeclineOrder()

            Handler().postDelayed({
                model.listenToOrderDismiss()
                model.listenOnQueue()
            }, 3000)
            model.listenToOrderAssigned()
            model.subscribeSocketError()
        } else
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()



        model.driverStatus.observe(this, Observer {
            if (it != null)
                Log.d("PickupLocationFragment", it)
        })


        model.isOnline.observe(viewLifecycleOwner, Observer {
            if (it != null && it == true) {
                toggleSwitch.isOn = true
                isOnline = true
                if (NetworkingUtils.isNetworkConnected) {
                    mainActivityViewModel.mLDDriverStateResponse.postValue(null)
                    mainActivityViewModel.getDriverStates()
                    lastLocationLiveData.observe(viewLifecycleOwner, Observer { location ->
                        if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
                            mListener?.onPickupLocationFragmentInteract(it, lastLocation!!)
                        }
                    })

                    toggleBtnStatus = true
                } else {
                    toggleBtnStatus = false
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            } else if (it != null && !it) {
                MainActivity.isOrderFinished = true
            }
        })


        isInBolygonLiveData.observe(this, Observer {
            if (it != null && it == false) {
                val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                if (map != null && activity != null) {
//                    placeMarkerVectorOnMap(currentLatLng, 1, map!!, activity!!, R.drawable.ic_dis_location)
                    try {
//                        inactiveMarkerId = placeMarkerVectorOnMap(currentLatLng, 1, map!!, activity!!, R.drawable.ic_dis_location, INACTIVE_MARKER_ID).tag as Int
                        mapMarker = placeCustomMarkerOnMap(currentLatLng, 1, map!!, activity!!, R.drawable.ic_dis_location, DIMMED_MARKER_TAG)
                        currentLocationMarker = mapMarker
                    } catch (e: Exception) {

                    }

                }
            }
        })

        mainActivityViewModel.mLDDriverStateResponse.observe(this, Observer { orderStateResponse ->

            if (orderStateResponse != null && orderStateResponse.response != null) {

                //should be centralized in MainActivity
                isOrderFromSocket = false
                response = orderStateResponse.response
                clientData = response.toString()

                if (response.order != null) {
                    if (response.order.id != null) {
                        orderId = response.order?.id
                    }
                }

                if (isAdded && isAccpetOrder) {
                    Handler().postDelayed({
                        acceptOrder()
                    }, 2000)
                    return@Observer
                }



                if (!isAccpetOrder) {

                    if (orderStateResponse.response.order.items != null) {
                        orderItems.clear()
                        for (i in 0 until orderStateResponse.response.order.items.size) {
                            if (!response.order.items[i].extra) {
                                orderItems.add(response.order.items[i])
                            }
                        }
                        orderDetailsAdapter!!.notifyDataSetChanged()
                    }

                    if (orderStateResponse.response.order.extraStoreItems != null) {
                        extraStoresItems.clear()
                        extraStoresItems.addAll(orderStateResponse.response.order.extraStoreItems)
                        extraStoreOrderDetailsAdapter?.notifyDataSetChanged()
                    }

                    when {
                        orderStateResponse.response.order.orderStatus == 2 -> {
                            Handler().postDelayed({
                                if (driver_new_order_footer?.visibility == View.GONE)
                                    acceptOrRejectUi()
                            }, 2000)
                        }
                        orderStateResponse.response.order.orderStatus in 3..5 -> {

                            if (lastLocation != null) {
                                mListener?.onPickupLocationFragmentInteract(orderStateResponse.response/*, lastLocation!!*/)

                            } else {
                                mListener?.onPickupLocationFragmentInteract(orderStateResponse.response/*, lastKnownLocation*/)
                            }
                        }

                    }
                }


            } else {
                clientData = null
                detectLocation(false, true)
                MainActivity.isOrderFinished = true
                (activity as MainActivity).setFloatingButtonVisibility(false)
            }
        })


        model.driverStatusResponseLiveData.observe(viewLifecycleOwner, Observer {
            val lat = it?.response?.latitude
            val lng = it?.response?.longitude
            if (lat != null && lng != null)
                lastKnownLatLng = LatLng(lat.toDouble(), lng.toDouble())
        })



        if (isAdded) {
            model.declineOrderResponse.observe(viewLifecycleOwner, Observer {
                if (it != null) {
                    observeOrderDetails.removeObservers(viewLifecycleOwner)
                    dismissView()
                }
            })

            model.socketErrorType.observe(viewLifecycleOwner, Observer {
                if (it != null && it == DISALLOWED_OPERATION) {
                    dismissView()
                }
            })
        }

        model.isOrderDismissed.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                dismissView()
            }
        })

        observeOrderDetails.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                setUIData()
                if (map != null && pickupItemLocation != null && dropOffItemLocation != null && currentLatLng != null && activity != null) {


                    mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 2, map!!, activity!!, R.drawable.ic_store, PICKUP_LOCATION_MARKER)
                    pickupLocationMarker = mapMarker
                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 2, map!!, activity!!, R.drawable.ic_client, DROP_OFF_LOCATION_MARKER)
                    dropOffLocationMarker = mapMarker

                    /* if (currentLocationMarker != null && pickupLocationMarker != null && dropOffLocationMarker != null)
                         zoomMapOnAllMarkers(map!!,currentLocationMarker!!,pickupLocationMarker!!,dropOffLocationMarker!!)*/
                } else {
                    isMapInitialized = false
                }
            }
        })


        if (activity != null) {
            try {
                sharedViewModel.updatedLocationLiveData.observe(activity!!, Observer {
                    if (isAdded && !isRemoving && it != null) {
                        try {
                            if (mapMarker!!.tag == CURRENT_LOCATION_MARKER) {
                                Log.d(TAG, "Current location is updated Lat: " + it.latitude + " Lng: " + it.longitude)
                                mapMarker?.remove()
//                                CarMoveAnim.startcarAnimation(mapMarker,map, currentLatLng,LatLng(29.966684, 31.271079),3000,null)
                                currentLatLng = LatLng(it.latitude, it.longitude)
                                mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, activity!!, R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                                currentLocationMarker = mapMarker
                            }
                        } catch (e: KotlinNullPointerException) {

                        }
                    }
                })
            } catch (e: KotlinNullPointerException) {

            }

            sharedViewModel.acceptOrderAutomaticallyLiveData.observe(activity!!, Observer {
                if (it != null && it) {
                    isAccpetOrder = true
                }
            })

        }

        observeOnOrderRemoved()
    }


    override fun onResume() {
        super.onResume()

        if (NetworkingUtils.isNetworkConnected) {
            mainActivityViewModel.mLDDriverStateResponse.postValue(null)
            mainActivityViewModel.getDriverStates()
        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }

        Handler().postDelayed({
            detectLocation(false, true)
//            activity!!.registerReceiver(gpsReceiver, IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION))
        }, 100)
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideToolbarButtonsButton(true)

        try {
            (activity as MainActivity).passOrderDetails(this)
        } catch (e: IllegalArgumentException) {

        }



        Handler().postDelayed({
            try {
                if (!locationUpdateState) {
                    startLocationUpdates(activity!!, locationCallback, locationRequest, fusedLocationClient)
                }
            } catch (e: KotlinNullPointerException) {
                e.printStackTrace()
            }
        }, 500)


        if (MainActivity.isUpdateLocationOn) {
            toggleSwitch.isOn = true
        }

        if ((lastLocation != null && (lastLocation!!.latitude == 0.0 || lastLocation!!.longitude == 0.0)) || lastLocation == null) {
            setUpMap(false)
        }

        if (SocketService.isSocketConnected) {
//            ServiceUtils.setStopService(true, context!!)
//            MainActivity.instance?.stopService()
            toggleSwitch.isOn = true

        } else {
//            MainActivity.instance?.launchServiceThroughBroadcast()
            toggleSwitch.isOn = false

        }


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
        if (android.os.Build.VERSION.SDK_INT > android.os.Build.VERSION_CODES.LOLLIPOP) {
            header.slideUp()
            hideViewWithSlideDown(driver_new_order_footer)
            hideViewWithSlideDown(orderItemsContainer)
            orderPanelContainer?.visibility = View.VISIBLE
        } else {
            header.visibility = View.GONE
            driver_new_order_footer.visibility = View.GONE
            orderItemsContainer.visibility = View.GONE
            orderPanelContainer?.visibility = View.VISIBLE
        }
        btnReject.isEnabled = true
        isFromListQueue = false
    }


    private fun acceptOrRejectUi() {
        if (clientData != null) {

            try {
                orderPanelContainer?.visibility = View.GONE
                disableBackButton(rootView, true, activity!!)
                header?.slideDown()
                showViewWithSlideUp(driver_new_order_footer)
                if (orderItemsContainer != null)
                    showViewWithSlideUp(orderItemsContainer)
                driverOnOrOffContainer?.visibility = View.GONE
                btn_detect_location?.visibility = View.GONE
                when {
                    isOrderFromSocket ->
                        try {
                            launch(Dispatchers.IO) {
                                response = Parser.getClientDataFromJson(clientData!!)
                                observeOrderDetails.postValue(response)
                            }
                        } catch (e: ClassCastException) {
                            e.printStackTrace()
                        } catch (e: OutOfMemoryError) {

                        }
                    else -> observeOrderDetails.postValue(response)
                }
            } catch (e: KotlinNullPointerException) {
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


    override fun onMapReady(googleMap: GoogleMap) {
        clearMapMarkers()
        map = googleMap
        map?.uiSettings?.isCompassEnabled = false

        map?.setTrafficEnabled(false);
        map?.setIndoorEnabled(false);
        map?.setBuildingsEnabled(false);


        map?.setOnMarkerClickListener(this)

        setMapStyle(map!!, activity!!, TAG)
        setUpMap(isFirstLaunch)
        map!!.setInfoWindowAdapter(MapCustomInfoWindowAdapter(activity))

        map!!.setOnInfoWindowClickListener(this)

    }

    override fun onSwitched(toggleableView: ToggleableView?, isOn: Boolean) {
        try {
            progress_bar_pickup_location.visibility = View.VISIBLE
        } catch (e: java.lang.Exception) {
        }
//        MainActivity.instance?.window?.setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
//                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        doToast(context!!, "Please wait...")
        val driverStatusModel = ChangeDriverStatusModel()
        driverStatusModel.let {
            it.isOnline = isOn
            it.latitude = lastLocation?.latitude
            it.longitude = lastLocation?.longitude
        }.apply {
            if (NetworkingUtils.isNetworkConnected)
                model.changeDriverStatus(driverStatusModel)
            else
                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }


//        if(SocketService.isSocketConnected){
////            ServiceUtils.setStopService(true, context!!)
////            MainActivity.instance?.stopService()
//            toggleSwitch.isOn = false
//
//        }else{
////            MainActivity.instance?.launchServiceThroughBroadcast()
//            toggleSwitch.isOn = true
//
//        }


        if (isOn) {
            VibrationUtils.playVibrationTick(context!!, 75)
            enableToggleSwitch()
            ServiceUtils.setStopService(false, context!!)
//            MainActivity.instance?.launchServiceThroughBroadcast()

        } else {


            VibrationUtils.playVibrationTick(context!!, 75)
            disableToggleSwitch()
            ServiceUtils.setStopService(true, context!!)
     //       MainActivity.instance?.stopService()
            //for opening sservice
            if (lastLocation != null)
                mListener?.onPickupLocationFragmentInteract(false, lastLocation!!)
            else {
//                detectLocation(false)
                Handler().postDelayed({
                    mListener?.onPickupLocationFragmentInteract(false, null)
                }, 300)
            }
            toggleBtnStatus = false
        }
        Handler().postDelayed({
            try {
                progress_bar_pickup_location.visibility = View.GONE
                MainActivity.instance?.window?.clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE)
            } catch (e: Exception) {
            }
            if (toggleSwitch != null) {
                toggleSwitch.isEnabled = true
               toggleSwitch.isOn = toggleBtnStatus
                if (isOn) {
                    doToast(context!!, "Connected Successfully")

                } else {
                    doToast(context!!, "Disconnected")

                }
            }
        }, 5000)
    }


    override fun onMarkerClick(marker: Marker?): Boolean {
        if (marker != null) {
            try {
                marker.showInfoWindow()
            } catch (e: NullPointerException) {

            }
        }
        return false
    }


    override fun onInfoWindowClick(marker: Marker?) {
        when (marker?.tag) {
            PICKUP_LOCATION_MARKER -> {

                loadNavigationView(
                        "" + currentLatLng?.latitude,
                        "" + currentLatLng?.longitude,
                        "" + pickupItemLocation?.latitude,
                        "" + pickupItemLocation?.longitude
                        , activity!!)
            }

            DROP_OFF_LOCATION_MARKER -> {

                loadNavigationView(
                        "" + currentLatLng?.latitude,
                        "" + currentLatLng?.longitude,
                        "" + dropOffItemLocation?.latitude,
                        "" + dropOffItemLocation?.longitude
                        , activity!!)
            }
        }
    }

    override fun onClick(v: View?) {
        when (v) {
            btn_detect_location -> {
                if (NetworkingUtils.isNetworkConnected)
                    detectLocation(true, true)
                else
                    Toast.makeText(activity, activity!!.getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            }
            btnAccept -> {
                acceptOrder()
            }
            btnReject -> {
                if (activity != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        btnReject.isEnabled = false
                        FastSave.getInstance().deleteValue(ORDER_ID)
                        MainActivity.isOrderFinished = true
                        pickupItemLocation = null
                        isOrderFromSocket = false
                        isOrderAccepted = false
                        clientData = null
                        response = Response()
                        model.subscribeSocketError()
                        observeOrderDetails.postValue(null)
                        acceptOrderModel.orderId = orderId
                        SignalRService.instance?.sendMessage(DECLINE_ORDER, acceptOrderModel)
                        dismissView()
                        model.getOrdersHitMap(lastLocation!!.latitude, lastLocation!!.longitude)
                    } else
                        Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }

            ivHome -> {
                tvGeoLocation?.text = response?.order?.dropOffGeoLocation
                Handler().postDelayed({
                    tvGeoLocation?.visibility = View.GONE
                }, FIVE_SECONDS)
            }

            ivStore -> {
                tvGeoLocation?.text = response.order?.pickupLocationDetails
                Handler().postDelayed({
                    tvGeoLocation?.visibility = View.GONE
                }, FIVE_SECONDS)
            }

            orderPanelContainer -> {
                mListener?.onOrderPanelInterAction()
            }
        }
    }

    private fun acceptOrder() {
        MainActivity.isOrderFinished = false

        if (NetworkingUtils.isNetworkConnected) {
            acceptOrderModel.orderId = orderId
            if (isFromListQueue) {
                SignalRService.instance?.sendMessage(ACCEPT_ORDER_FROM_LIST_QUEUE, acceptOrderModel)
            } else {
                SignalRService.instance?.sendMessage(ACCEPT_ORDER, acceptOrderModel)
            }

            isOrderAccepted = true
            isOrderFromSocket = false
            isAccpetOrder = false
            isFromListQueue = false
            sharedViewModel.acceptOrderAutomatically(false)
            orderReceivedCounter = 0
            mListener?.onOrderAccepted(response)
            resetMapData()


        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeOnOrderRemoved() {
        listQueueViewModel.listenToOrderRemovedFromQueue()
        listQueueViewModel.itemRemovedLiveData.observe(viewLifecycleOwner, Observer { isRemoved ->
            if (isRemoved == null) {
                return@Observer
            }

            if (!isRemoved)
                return@Observer

            try {
                if (response.order.id == FastSave.getInstance().getString(REMOVED_ORDER_ID_FROM_LIST_QUEUE, "")) {
                    Log.d(TAG, "Order removed")
                    dismissView()
                    FastSave.getInstance().deleteValue(REMOVED_ORDER_ID_FROM_LIST_QUEUE)
                }

            } catch (e: Exception) {
            }

        })
    }

    private fun resetMapData() {
        clearMapMarkers()
        clientData = null
        pickupItemLocation = null
        dropOffItemLocation = null
        response = Response()
    }

    private fun setUIData() {

        when {
            response.order.extraFee.toString() != IS_EXTRA -> {
                extraFeesContainer.visibility = View.VISIBLE
                tvExtraFees.text = response.order.extraFee
            }
            else -> extraFeesContainer.visibility = View.GONE
        }


        when {
            response.order.orderType == EXTRA_FEES -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_dark_pink_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_dark_pink_view)
                resetReceivedOrderViews()
            }
            response.order.orderType == ORDER_PACKAGE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_international_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_orange_view)
                resetReceivedOrderViews()
            }
            response.order.orderType == SPECIAL_SERVICE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_selective_yellow_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_selective_yellow_view)
                setSpecialOrderViews()
            }
            else -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_yellow_view)
                resetReceivedOrderViews()
            }
        }

        orderItems.clear()
        extraStoresItems.clear()

        if (response.items == null) {
            for (i in 0 until response.order.items.size) {
                if (!response.order.items[i].extra) {
                    orderItems.add(response.order.items[i])
                } else {
                    extraStoresItems.add(response.order.items[i])
                }
            }
        } else {
            orderItems.addAll(response.items)
        }

        if (response.order.extraStoreItems != null) {
            extraStoresItems.clear()
            extraStoresItems.addAll(response.order.extraStoreItems)
        }
        orderDetailsAdapter!!.notifyDataSetChanged()
        extraStoreOrderDetailsAdapter!!.notifyDataSetChanged()

        tvClientName.text = response?.user?.fullName
      //  tvRating.text = response?.user?.rate?.toString()



        try {
            when {
                isOrderFromSocket -> {
                    tvTotalCost.text = "" + (response?.price + response.order.extraStoreFee)
                    if (response?.distance != null) {
                        val calculatedPlaceDistance = round(response?.distance.toFloat(), 1)
                        tvTotalDistance.text = "" + calculatedPlaceDistance + getString(R.string.km)
                        tvAddressDistance?.text = "" + calculatedPlaceDistance + "Km"
                    }

                }
                else -> {
                    tvTotalCost.text = "" + (response?.order.deliveryFee + response.order.extraStoreFee)
                    if (response?.order?.distance != null) {
                        val calculatedPlaceDistance = round(response?.order.distance.toFloat(), 1)
                        tvTotalDistance.text = "" + calculatedPlaceDistance + getString(R.string.km)
                        tvAddressDistance?.text = "" + calculatedPlaceDistance + "Km"

                    }

                }
            }
        } catch (e: KotlinNullPointerException) {

        }

        orderId = response?.order?.id


        FastSave.getInstance().saveString(ORDER_ID, orderId)
        val clientProfilePic = response?.user?.profilePictureUrl
        if (clientProfilePic != null && clientProfilePic.isNotEmpty()) {
            Picasso
                    .get()
                    .load(imageBaseUrl + clientProfilePic)
                    .resize(100, 100)
                    .centerCrop()
                    .placeholder(R.drawable.ic_logo)
                    .into(civClientImage)
        }
        val pickupGeoLocation = response?.order?.pickupLocationDetails
        val dropOffGeoLocation = response?.order?.dropOffGeoLocation
        /*tvPlaceName?.text = response?.order.pickupGeoLocation.toString()
        tvPlaceAddress?.text = dropOffGeoLocation.toString()*/
        tvLocationName.text = pickupGeoLocation

        Handler().postDelayed({

            if (response.order != null) {
                val calculatedPlaceDistance = round(calcDistanceBetweenTwoLocations(
                        lastLocation?.latitude,
                        lastLocation?.longitude,
                        response.order?.pickupLocation?.latitude,
                        response.order?.pickupLocation?.longitude
                ), 1)


                tvPlaceDistance?.text = "" + calculatedPlaceDistance + "Km"

                val calculatedAddressDistance = round(calcDistanceBetweenTwoLocations(
                        response.order?.pickupLocation?.latitude,
                        response.order?.pickupLocation?.longitude,
                        response.order?.dropOffLocation?.latitude,
                        response.order?.dropOffLocation?.longitude)
                        , 1)

                //    tvAddressDistance?.text = "" + calculatedAddressDistance + "Km"
            }


        }, 1000)

        if (response.order != null) {
            pickupItemLocation = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)
            dropOffItemLocation = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)
        }
    }


    private fun setSpecialOrderViews() {
        ivLocation.visibility = View.GONE
        tvTotalDistance.visibility = View.GONE
        tvDistanceDummy.visibility = View.GONE
        extraFeesContainer.visibility = View.GONE

        val params = guideline.layoutParams as ConstraintLayout.LayoutParams
        params.guidePercent = 1.0f // 100% // range: 0 <-> 1
        guideline.layoutParams = params
    }


    private fun resetReceivedOrderViews() {
        ivLocation.visibility = View.VISIBLE
        tvTotalDistance.visibility = View.VISIBLE
        tvDistanceDummy.visibility = View.VISIBLE

        val params = guideline.layoutParams as ConstraintLayout.LayoutParams
        params.guidePercent = 0.5f // 100% // range: 0 <-> 1
        guideline.layoutParams = params
    }

    private fun setUpMap(isFirstLaunch: Boolean) {
        if (ActivityCompat.checkSelfPermission(activity!!,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            counter++
            if (counter < 2)
                ActivityCompat.requestPermissions(activity!!,
                        arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_PERMISSION_REQUEST_CODE)
            else {
//                ivMask.visibility = View.GONE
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
        map?.mapType = GoogleMap.MAP_TYPE_NORMAL
//        ivMask.visibility = View.GONE
        if (isFirstLaunch)
            detectLocation(true, true)
        else
            detectLocation(true, false)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            LOCATION_PERMISSION_REQUEST_CODE ->
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    onMapReady(map!!)
                    isFirstLaunch = true
                }
        }
    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnPickupLocationFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity!!.toString() + " must implement OnHeadlineSelectedListener")
        }
    }

    override fun onPause() {
        super.onPause()
        try {

            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

    }

    override fun onStop() {
        super.onStop()
        if (isOrderAccepted)
            dismissView()
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }

    override fun onDestroy() {
        super.onDestroy()
        job?.cancel()
    }


    private fun dismissView() {
        Handler().postDelayed({
            try {
                orderReceivedCounter = 0
                disableBackButton(rootView, false, activity!!)
                observeOrderDetails.postValue(null)
                clearMapMarkers()
                detectLocation(true, true)

            } catch (e: NullPointerException) {
                e.printStackTrace()
            }
        }, 500)


        pickupItemLocation = null
        dropOffItemLocation = null
        try {
            /*  map!!.clear()
              detectLocation(true)*/
            driverOnOrOffContainer.visibility = View.VISIBLE
            btn_detect_location.visibility = View.VISIBLE
            animateAcceptAndRejectToGone()
        } catch (e: NullPointerException) {
            e.printStackTrace()
        }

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
                    detectLocation(true, true)
                }
            }
        }
        if (requestCode == PLACE_PICKER_REQUEST) {
            if (resultCode == Activity.RESULT_OK) {
                val place = PlacePicker.getPlace(data, activity)
//                activeMarkerId = placeMarkerVectorOnMap(place.latLng, 0, map!!, activity!!, R.drawable.ic_my_location, ACTIVE_MARKER_ID).tag as Int
                mapMarker = placeCustomMarkerOnMap(place.latLng, 0, map!!, activity!!, R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                currentLocationMarker = mapMarker
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(place.latLng, 15f))
            }
        }
    }


    @SuppressLint("LongLogTag")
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
                            REQUEST_CHECK_SETTINGS)
                } catch (sendEx: IntentSender.SendIntentException) {
                    // Ignore the error.
                } catch (e: NullPointerException) {

                }
            }
        }
    }

    @SuppressLint("LongLogTag")
    fun observeLocationRequestPriority() {
        BatteryReceiver.percentage.observe(this, Observer {
            when (it) {
                in 90..100 -> {
                    locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                }
                in 70..89 -> {
                    locationRequest.setPriority(LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY)
                }
                else -> {
                    locationRequest.setPriority(LocationRequest.PRIORITY_LOW_POWER)
                }
            }
        })
    }


    @SuppressLint("MissingPermission")
    private fun detectLocation(animateCamera: Boolean, isDrawPolygon: Boolean) {
        if (activity != null && fusedLocationClient.lastLocation != null) {
            fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
                // Got last known location. In some rare situations this can be null.
                if (location != null) {
                    clearMapMarkers()
                    lastLocation = location
                    model.getOrdersHitMap(lastLocation!!.latitude, lastLocation!!.longitude)

                    lastLocationLiveData.postValue(location)
                    currentLatLng = LatLng(location.latitude, location.longitude)
                    if (animateCamera)
                        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    else
                        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                    if (map != null && activity != null) {
//                        activeMarkerId = placeMarkerVectorOnMap(currentLatLng!!, 1, map!!, activity!!, R.drawable.ic_my_location, ACTIVE_MARKER_ID).tag as Int
                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, activity!!, R.drawable.ic_my_location, CURRENT_LOCATION_MARKER)
                        currentLocationMarker = mapMarker
                    }
                    if (isDrawPolygon) {
                        Handler().postDelayed({
                            launch(Dispatchers.Main) {
                                if (!isInternetConnected(context!!))
                                    return@launch


                                model.getAllPolygonsGeometry().observe(this@PickupLocationFragment, Observer {
                                    areas = PolygonUtils.drawPolygonsGeometryMap(map!!, it.response?.geometries!!)
                                    isInBolygon = PolygonUtils.inPolygonAreas(lastLocation!!.latitude, lastLocation!!.longitude)
                                    isInBolygonLiveData.postValue(isInBolygon)

                                    isFirstLaunch = false
                                })

                            }
                        }, 100)

                    }
                }
            }
        }
    }

    private fun clearMapMarkers() {
        if (mapMarker != null) mapMarker!!.remove()
        if (currentLocationMarker != null) currentLocationMarker!!.remove()
        if (pickupLocationMarker != null) pickupLocationMarker!!.remove()
        if (dropOffLocationMarker != null) dropOffLocationMarker!!.remove()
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

//                            addIconToMap(dropOffLocation, R.drawable.ic_home_pin)
                            Log.d("PickupLocation fragment", "Direction success")
                            val leg: Leg = direction.routeList[0].legList[0]
                            val directionPositionList: ArrayList<LatLng> = leg.directionPoint
                            val polylineOptions: PolylineOptions = DirectionConverter.createPolyline(activity, directionPositionList, 5, activity!!.resources.getColor(R.color.yellow_orange))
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


}
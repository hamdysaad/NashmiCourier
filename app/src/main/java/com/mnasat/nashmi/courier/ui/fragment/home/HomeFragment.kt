package com.mnasat.nashmi.courier.ui.fragment.home

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.addCallback
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.maps.android.heatmaps.Gradient
import com.google.maps.android.heatmaps.HeatmapTileProvider
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.data.OrderStatus.ASSIGNING_DRIVER
import com.mnasat.nashmi.courier.data.OrderStatus.DELIVERED
import com.mnasat.nashmi.courier.data.OrderStatus.DRIVER_ASSIGNED
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.service.SocketService
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.DECLINE_ORDER
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.fragment.BaseFragment
import com.mnasat.nashmi.courier.ui.multiple.main.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.btn_detect_location
import kotlinx.android.synthetic.main.fragment_home.driverOnOrOffContainer
import kotlinx.android.synthetic.main.fragment_home.driver_new_order_footer
import kotlinx.android.synthetic.main.fragment_home.header
import kotlinx.android.synthetic.main.fragment_home.orderItemsContainer
import kotlinx.android.synthetic.main.fragment_home.orderPanelContainer
import kotlinx.android.synthetic.main.fragment_home.rvExtraStoreItems
import kotlinx.android.synthetic.main.fragment_home.rvOrderItems
import kotlinx.android.synthetic.main.fragment_home.toggleSwitch
import kotlinx.android.synthetic.main.fragment_home.tvAddressDistance
import kotlinx.android.synthetic.main.fragment_home.tvLocationName
import kotlinx.android.synthetic.main.fragment_home.tvPlaceDistance
import kotlinx.android.synthetic.main.fragment_home.tvProductsDummy
import java.util.ArrayList


class HomeFragment : BaseFragment(), OnMapReadyCallback , FragmentLifecycle {


    private lateinit var rootView: View
    private var ordersPoints = mutableMapOf<String, LatLng>()
    private lateinit var mProvider: HeatmapTileProvider
    private lateinit var mOverlay: TileOverlay
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var currentLocationMarker: Marker
    private lateinit var map: GoogleMap
    private lateinit var currentLatLng: LatLng
    private lateinit var orderState: Response
    private val model by viewModels<HomeViewModel>()


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_home, container, false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI()

        getDriverState()

        getGeneralConfig()

        checkOrderFromQueue()

        initMap()

        addListeners()

        addObservers()

        listenSocketMethods()

    }

    private fun getGeneralConfig() {
        model.getGeneralConfiguration()
        model.getGeneralConfigLiveData.observe(this, Observer {
            GeneralConfig.instance = it.response!!

        })
    }

    private fun checkOrderFromQueue() {
        if (arguments?.getSerializable(LIST_QUEUE_ORDER_DETAILS) == null) {
            return
        }

        orderState = arguments?.getSerializable(LIST_QUEUE_ORDER_DETAILS) as Response
        orderState.order.isFromQueue = true
        displayReceivedOrder()

    }

    private fun listenSocketMethods() {
        Handler().postDelayed({
            model.listenSocketMethods()
        }, 1000)
    }

    private fun getDriverState() {
        val model = MainActivityViewModel()
        model.getDriverStates()
        model.mLDDriverStateResponse.observe(this, Observer {
            if (it.response == null) return@Observer
            orderState = it.response

            if (orderState.order.orderStatus == ASSIGNING_DRIVER) {
                displayReceivedOrder()
                return@Observer
            }

//            if (orderState.order.orderStatus in DRIVER_ASSIGNED..DELIVERED) {
//                (activity as MainActivity).navController!!.navigate(R.id.orderProcessFragment)
//                return@Observer
//            }
        })
    }

    private fun displayReceivedOrder() {
        orderPanelContainer?.visibility = View.GONE
        disableBackButton(rootView, true, activity!!)
        header?.slideDown()
        showViewWithSlideUp(driver_new_order_footer)
        orderItemsContainer.visibility = View.VISIBLE
        showViewWithSlideUp(orderItemsContainer)
        driverOnOrOffContainer?.visibility = View.GONE
        btn_detect_location?.visibility = View.GONE

        setUIData()
    }

    private fun inAcceptDistance(): Boolean {
        if (!::currentLatLng.isInitialized)
            return false

        if (!::orderState.isInitialized)
            return false

        if (GeneralConfig.instance.maxAcceptDistance == 0)
            return false


        val distanceToPickup = calcDistanceBetweenTwoLocations(
                currentLatLng.latitude,
                currentLatLng.longitude,
                orderState.order?.pickupLocation?.latitude,
                orderState.order?.pickupLocation?.longitude
        )

        Log.v("acceptDistance", distanceToPickup.toString())

        return distanceToPickup <= GeneralConfig.instance.maxAcceptDistance.toFloat()

    }

    private fun setUIData() {

        setOrderItemsAdapters()

        setOrderInfo()

        updateDistances()

        customizeColors()

    }

    @SuppressLint("SetTextI18n")
    private fun setOrderInfo() {
        if (orderState.order.extraFee != "0.0") {
            extraFeesContainer.visibility = View.VISIBLE
            tvExtraFees.text = orderState.order.extraFee
        }

        val params = guideline.layoutParams as ConstraintLayout.LayoutParams
        params.guidePercent = 0.5f
        guideline.layoutParams = params

        tvClientName.text = orderState.user?.fullName
        tvTotalCost.text = (orderState.order.deliveryFee + orderState.order.extraStoreFee).toString()

        if (orderState.order?.distance != null) {
            val calculatedPlaceDistance = round(orderState.order.distance.toFloat(), 1)
            tvTotalDistance.text = calculatedPlaceDistance.toString() + getString(R.string.km)
            tvAddressDistance?.text = calculatedPlaceDistance.toString() + getString(R.string.km)
        }

        //user info
        val clientProfilePic = identityURL + orderState.user?.profilePictureUrl
        Glide.with(this).load(clientProfilePic).into(civClientImage)
        val pickupGeoLocation = orderState.order?.pickupLocationDetails
        tvLocationName.text = pickupGeoLocation

    }

    @SuppressLint("SetTextI18n")
    private fun updateDistances() {
        if (!::currentLatLng.isInitialized)
            return

        if (!::orderState.isInitialized)
            return

        val calculatedPlaceDistance = round(calcDistanceBetweenTwoLocations(
                currentLatLng.latitude,
                currentLatLng.longitude,
                orderState.order?.pickupLocation?.latitude,
                orderState.order?.pickupLocation?.longitude
        ), 1)


        tvPlaceDistance?.text = calculatedPlaceDistance.toString() + getString(R.string.km)
    }

    private fun setOrderItemsAdapters() {
        if (orderState.order.items == null)
            return

        val orderItems = orderState.order.items.filterNot { it.extra } as? ArrayList
        val extraOrderItems = orderState.order.items.filter { it.extra } as? ArrayList

        if (!orderItems.isNullOrEmpty()) {
            rvOrderItems?.layoutManager = LinearLayoutManager(context)
            val orderDetailsAdapter = OrderDetailsAdapter(orderItems, context!!,
                    orderType = orderState.order.orderType.toInt())
            rvOrderItems?.adapter = orderDetailsAdapter
        }

        if (!extraOrderItems.isNullOrEmpty()) {
            rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraOrderItems, context!!,
                    orderType = orderState.order.orderType.toInt())
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
        }

    }

    private fun customizeColors() {
        when (orderState.order.orderType.toInt()) {
            OrderType.NORMAL -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_yellow_view)
            }

            OrderType.PACKAGE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_international_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_orange_view)
            }

            OrderType.SERVE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_dark_pink_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_dark_pink_view)
            }

            OrderType.SEARCH -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_yellow_view)
                ivLocation.visibility = View.GONE
                tvTotalDistance.visibility = View.GONE
                tvDistanceDummy.visibility = View.GONE
                extraFeesContainer.visibility = View.GONE

                val params = guideline.layoutParams as ConstraintLayout.LayoutParams
                params.guidePercent = 1.0f // 100% // range: 0 <-> 1
                guideline.layoutParams = params
            }

            OrderType.MERCHANT -> {
                orderItemsContainer.background = ContextCompat.getDrawable(activity!!, R.drawable.order_process_merchant_header)
                tvLocationName.background = ContextCompat.getDrawable(activity!!, R.drawable.top_cornered_merchant_view)
                btnAccept.background = ContextCompat.getDrawable(activity!!, R.drawable.accept_button_merchangt_bg)
                StoreInfo.visibility = View.VISIBLE

                val storeProfilePic = identityURL + orderState.store?.profilePictureUrl
                Glide.with(this).load(storeProfilePic).into(civStoreImage)
                tvStoreName.text = orderState.store?.fullName
                storeRatingBar.rating = orderState.store?.rate?.toFloat() ?: 0f
                tvLocationName.text = orderState.store?.fullName

            }
        }

    }

    private fun initMap() {
        val mapFragment = childFragmentManager
                .findFragmentById(R.id.fragmentMapHomeFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(activity!!)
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
            mOverlay = map.addTileOverlay(TileOverlayOptions().tileProvider(mProvider))
        } catch (e: Exception) {
        }

    }

    private fun updateHeatMap() {
        if (!::mProvider.isInitialized)
            return

        if (!::map.isInitialized)
            return

        map.clear()
        addMarkers()
        drawHeatMap()
    }

    private fun initUI() {
//       (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
//        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
//        (activity as MainActivity).setFloatingButtonVisibility(false)
//        (activity as MainActivity).showOrHideToolbarButtonsButton(true)

        model.getDriverStatus()

    }

    private fun addListeners() {

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController!!.popBackStack()
            (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
        })

        btn_detect_location.setOnClickListener {
            if (!::currentLatLng.isInitialized) {
                detectCurrentLocation()
                return@setOnClickListener
            }

            map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
        }

        btnAccept.setOnClickListener {
            acceptOrder()
        }

        btnReject.setOnClickListener {
            rejectOrder()
        }

        orderItemsContainer.setOnTouchListener { v, event ->
            toggleItemsSlider()
            return@setOnTouchListener false
        }

        toggleSwitch.setOnToggledListener { _, isOn ->
            if (!checkInternet(context!!)) {
                return@setOnToggledListener
            }

            if (!::currentLatLng.isInitialized) {
                doToast(context!!, getString(R.string.open_gps))
                return@setOnToggledListener
            }

            model.changeDriverStatus(ChangeDriverStatusModel().apply {
                isOnline = isOn
                latitude = currentLatLng.latitude
                longitude = currentLatLng.longitude
            })

        }

        orderPanelContainer.setOnClickListener {
            (activity as MainActivity).navController!!.navigate(R.id.nearbyOrdersFragment)

        }
    }


    private fun toggleItemsSlider() {
        if (tvProductsDummy.visibility == View.VISIBLE) {
            moveViewDownVertically(orderItemsContainer)
            tvProductsDummy.visibility = View.GONE
            extraStoreContainerHome.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
        } else {
            moveViewUpVertically(orderItemsContainer)
            tvProductsDummy?.visibility = View.VISIBLE

            if (orderState.order.extraStoreFee.toString() != "0.0") {
                extraStoreContainerHome.visibility = View.VISIBLE
                rvExtraStoreItems.visibility = View.VISIBLE
            }
        }


    }


    private fun rejectOrder() {
        if (!checkInternet(context!!)) {
            return
        }

        SocketService.instance?.sendMessage(DECLINE_ORDER, AcceptOrderModel().apply {
            orderId = orderState.order.id
        })

        dismissOrderView()


    }

    private fun dismissOrderView() {
        driverOnOrOffContainer.visibility = View.VISIBLE
        btn_detect_location.visibility = View.VISIBLE
        header.slideUp()
        hideViewWithSlideDown(driver_new_order_footer)
        hideViewWithSlideDown(orderItemsContainer)
        orderPanelContainer?.visibility = View.VISIBLE
    }

    private fun acceptOrder() {
        if (!checkInternet(context!!))
            return

        if (!::orderState.isInitialized)
            return

        if (!inAcceptDistance()) {
            doToast(context!!, getString(R.string.this_order_farther_than) +
                    "${GeneralConfig.instance.maxAcceptDistance}".plus(" ").plus(getString(R.string.km)))
            return
        }

        val acceptModel = AcceptOrderModel().apply {
            orderId = orderState.order.id
        }


        if (orderState.order.isFromQueue)
            SocketService.instance?.sendMessage(ACCEPT_ORDER_FROM_LIST_QUEUE, acceptModel)
        else
            SocketService.instance?.sendMessage(ACCEPT_ORDER, acceptModel)

        FastSave.getInstance().saveString(ORDER_ID, orderState.order.id)

        (activity as MainActivity).navController!!.navigate(R.id.orderProcessFragment)

    }

    private fun addObservers() {
        model.getDriverStatusLiveData.observe(this, Observer {
            if (it.response == null)
                return@Observer

            toggleSwitch.isOn = it.response.isOnline
            MainActivity.instance!!.isConnected = it.response.isOnline
            SocketService.instance!!.updateForegroundService(it.response.isOnline)
        })

        model.changeDriverStatusLiveData.observe(this, Observer {
            if (it.response == null)
                return@Observer

            SocketService.instance!!.updateForegroundService(it.response.isOnline)
            MainActivity.instance!!.isConnected = it.response.isOnline
            VibrationUtils.playVibrationTick(context!!, 75)
        })

        model.getDirectionLiveData.observe(this, Observer {

        })

        model.orderReceivedLiveData.observe(this, Observer {
            orderState = it
            displayReceivedOrder()
        })

        model.getHeatMapLiveData.observe(this, Observer { nearstHeatPoints ->
            ordersPoints = nearstHeatPoints
            drawHeatMap()
        })

        model.getPolygonsLiveData.observe(this, Observer { it ->
            if (!::map.isInitialized)
                return@Observer

            PolygonUtils.drawPolygonsGeometryMap(map, it.response?.geometries!!)
        })

        model.addedToQueueLiveData.observe(this, Observer { newHeatPoint ->
            ordersPoints.putAll(newHeatPoint)
            updateHeatMap()
        })

        model.removedFromQueueLiveData.observe(this, Observer { removedOrderId ->
            ordersPoints.remove(removedOrderId)
            updateHeatMap()
        })

        model.manualAssignLiveData.observe(this, Observer {
            acceptOrder()
        })

        model.orderDeclinedLiveData.observe(this, Observer {
        })

        model.orderDismissLiveData.observe(this, Observer {
            dismissOrderView()
        })

        model.errorMessage.observe(this, Observer {
            doToast(context!!, it)
        })
    }


    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map, activity!!)
        model.getPolygonsGeometry()
        detectCurrentLocation()
    }

    private fun addMarkers() {
        val markerOptions = MarkerOptions().position(currentLatLng)
        markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))
        currentLocationMarker = map.addMarker(markerOptions)
    }

    private fun detectCurrentLocation() {
        checkLocationPermissions(activity = activity!!)
        fusedLocationClient.lastLocation.addOnSuccessListener(activity!!) { location ->
            if (location == null) {
                doToast(context!!, getString(R.string.open_gps))
                return@addOnSuccessListener
            }

            currentLatLng = LatLng(location.latitude, location.longitude)
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            model.getHeatPoint(currentLatLng.latitude, currentLatLng.longitude)
            addMarkers()
            updateDistances()
            updateDriverLocation()
        }
    }

    private fun updateDriverLocation() {
        try {
            SocketService.instance?.updateDriverLocation(currentLatLng.latitude, currentLatLng.longitude)
        } catch (e: Exception) {
        }
    }


    override fun onPauseFragment() {

    }

    override fun onResumeFragment() {
    }
}

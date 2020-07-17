package com.mnasat.nashmi.courier.revamp.home.map

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PorterDuff
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.base.FusedLocation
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
import com.mnasat.nashmi.courier.data.GeneralConfig
import com.mnasat.nashmi.courier.databinding.FragmentHomeBinding
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsAdapter
import com.mnasat.nashmi.courier.revamp.order.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.DECLINE_ORDER
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.revamp.home.main.MainFragment
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_close_order.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.rvExtraStoreItems
import kotlinx.android.synthetic.main.fragment_home.tvProductsDummy
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*


class MapOrderDetailsFragment : CourierAppBaseAFragment<FragmentHomeBinding>(), OnMapReadyCallback, FragmentLifecycle {


    private var isFromQueue = true
    private var fusedLocation: FusedLocation? = null

    private var ordersPoints = mutableMapOf<String, LatLng>()
    private lateinit var mProvider: HeatmapTileProvider
    private lateinit var mOverlay: TileOverlay
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var map: GoogleMap
    private lateinit var currentLatLng: LatLng


    private val model by viewModel<MapOrderDetailsViewModel>()
    private val orderDetailsViewModel: OrderDetailsViewModel by viewModel()


    private val mainModel by viewModel<MainFragmentViewModel>()
    private val mainActivityModel by viewModel<MainActivityViewModel>()


    override val layoutRes: Int
        get() = R.layout.fragment_home

    override fun initUI(savedInstanceState: Bundle?) {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        checkOrderFromQueue()

        initMap()

        addListeners()

        moveViewDownVertically(orderItemsContainer, resources.displayMetrics.density)

        addObservers()

        listenSocketMethods()

    }


    private fun checkOrderFromQueue() {

        val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)
        isFromQueue = arguments?.getBoolean(ORDER_IS_FROM_QUEUE) ?: false

        if (!isFromQueue) return

        if (orderId == null) {
            showOrderNotFoundError()
            return
        }

        orderDetailsViewModel.fetchOrder(orderId)

    }

    private fun addOrderDetailsPandelView(it: OrderModel?) {
        if (it == null) {
            showOrderNotFoundError()
            return
        }

        displayReceivedOrder(it)
        addMarkers(it)
    }

    private fun listenSocketMethods() {
        mainModel.listenSocketMethods()
    }

    private fun displayReceivedOrder(orderModel: OrderModel?) {

        showViewWithSlideUp(driver_new_order_footer)
        orderItemsContainer.visibility = View.VISIBLE
        showViewWithSlideUp(orderItemsContainer)
        btn_detect_location?.visibility = View.GONE

        setUIData(orderModel)
    }


    private fun setUIData(orderModel: OrderModel?) {

        setOrderItemsAdapters(orderModel)

        setOrderInfo(orderModel)

        updateDistances(orderModel)

        customizeColors(orderModel)

    }

    @SuppressLint("SetTextI18n")
    private fun setOrderInfo(orderModel: OrderModel?) {


        orderModel ?: return


        var clientProfilePic: String = ""
        if (orderModel.buyerInfo != null) {
            tvUserName.text = orderModel.buyerInfo?.fullName
            clientProfilePic = identityURL + orderModel.buyerInfo?.profilePictureUrl
        }


        orderModel.buyerInfo?.let { user ->
            tvUserName.text = user.fullName
            clientProfilePic = identityURL + user.profilePictureUrl
        }

        tvTotalCost.text = (orderModel.deliveryFee ?: 0.0 + (orderModel.extraStoreFee
                ?: 0.0) + orderModel.extraFee.toInt()).toString()

        if (orderModel.distance != null) {
            val calculatedPlaceDistance = round(orderModel.distance.toFloat(), 1)
            tvAddressDistance?.text = calculatedPlaceDistance.toString()
        }

        //user info
        setImage(clientProfilePic, iv_user as ImageView, requireContext())
        val pickupGeoLocation = orderModel.pickupLocationDetails
        tvLocationName.text = pickupGeoLocation

    }

    @SuppressLint("SetTextI18n")
    private fun updateDistances(orderModel: OrderModel?) {
        if (!::currentLatLng.isInitialized)
            return


        val distanceToPickup = calcDistanceBetweenTwoLocations(
                currentLatLng?.latitude,
                currentLatLng?.longitude,
                orderModel?.pickupLocation?.latitude,
                orderModel?.pickupLocation?.longitude
        )
        try {
            tvPlaceDistance.text = round(distanceToPickup, 1).toString()
            tvDistanceFromCourierToClient.text = round(distanceToPickup, 1).toString()
        } catch (e: Exception) {

        }


    }

    private fun setOrderItemsAdapters(orderModel: OrderModel?) {

        orderModel ?: return


        orderModel.items ?: return

        val orderItems = orderModel.items.filterNot { it.isExtra ?: false } as? ArrayList
        val extraOrderItems = orderModel.items.filter { it.isExtra ?: false } as? ArrayList

        if (!orderItems.isNullOrEmpty()) {
            rvOrderItems?.layoutManager = LinearLayoutManager(context)

            val orderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext(), orderType = orderModel.orderType?.toInt()
                    ?: OrderType.NORMAL)

            rvOrderItems?.adapter = orderDetailsAdapter
        }

        if (!extraOrderItems.isNullOrEmpty()) {
            rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraOrderItems, requireContext(),
                    orderType = orderModel.orderType?.toInt() ?: OrderType.NORMAL)
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
        }


    }

    private fun customizeColors(orderModel: OrderModel?) {
        when (orderModel?.orderType?.toInt()) {
            OrderType.NORMAL -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_yellow_view)


                customizeStuffColors(R.color.yellow_orange)

            }

            OrderType.PACKAGE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_international_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_orange_view)


                customizeStuffColors(R.color.international_orange)


            }

            OrderType.SERVE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_dark_pink_view)


                customizeStuffColors(R.color.dark_pink)

            }

            OrderType.SEARCH -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_orange_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_yellow_view)
//                ivLocation.visibility = View.GONE
//                tvTotalDistance.visibility = View.GONE
//                tvDistanceDummy.visibility = View.GONE
                if (extraFeesContainer != null) {
                    extraFeesContainer.visibility = View.GONE
                }

//                val params = guideline.layoutParams as ConstraintLayout.LayoutParams
//                params.guidePercent = 1.0f // 100% // range: 0 <-> 1
//                guideline.layoutParams = params


                customizeStuffColors(R.color.yellow_orange)

            }

            OrderType.MERCHANT -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_merchant_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_merchant_view)
                btnAccept.background = ContextCompat.getDrawable(requireActivity(), R.drawable.accept_button_merchangt_bg)
//                StoreInfo.visibility = View.VISIBLE

                val storeProfilePic = identityURL + orderModel.store?.profilePictureUrl
                setImage(storeProfilePic, civStoreImage as ImageView, requireContext())
                tvStoreName.text = orderModel.store?.fullName
                tvLocationName.text = orderModel.store?.fullName

                customizeStuffColors(R.color.merchantColor)


            }

            OrderType.GROCERY -> {

                Log.e("GROCERY", " GROCERY GROCERYGROCERY")
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_grocery_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_grocery_view)
                //here will hiding


                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE


                customizeStuffColors(R.color.dark_slate_blue)


            }


            OrderType.PHARMACY -> {
                orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_pharmacy_header)
                tvLocationName.background = ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_pharmacy_view)
                //here will hiding

                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE



                customizeStuffColors(R.color.mountain_meadow)

            }
        }

    }

    private fun customizeStuffColors(color: Int) {
//        setVectorColor(activity!!, ivOrderSeparator,
//                color)
        tvOrderNearest.setTextColor(ContextCompat.getColor(requireActivity(),
                color))

        ivOrderSeparator.setColorFilter(ContextCompat.getColor(requireActivity(),
                color), PorterDuff.Mode.SRC_IN)
    }

    private fun initMap() {
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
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
            if (this::map.isInitialized) {
                mOverlay = map.addTileOverlay(TileOverlayOptions()
                        .tileProvider(mProvider))
            }
        } catch (e: Exception) {

        }

    }

    private fun updateHeatMap() {
        if (!::mProvider.isInitialized)
            return

        if (!::map.isInitialized)
            return

        map.clear()
        addMarkers(orderDetailsViewModel.getOrderModel())
        drawHeatMap()
    }


    @SuppressLint("ClickableViewAccessibility")
    private fun addListeners() {

//        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
//            navigateToOrderPanel()
//        })

        btn_detect_location.setOnClickListener {
            if (!::currentLatLng.isInitialized) {
                detectCurrentLocation()
                return@setOnClickListener
            }

            if (!::map.isInitialized) {
                return@setOnClickListener
            }

            map.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 13f))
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


    }

    private fun toggleItemsSlider() {

        val orderModel = orderDetailsViewModel.getOrderModel()

        orderModel ?: return

        if (tvProductsDummy.visibility == View.VISIBLE) {

            moveViewDownVertically(orderItemsContainer, resources.displayMetrics.density)
            tvProductsDummy.visibility = View.GONE
            extraStoreContainerHome.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
        } else {
            moveViewUpVertically(orderItemsContainer)
            tvProductsDummy?.visibility = View.VISIBLE

            if ((orderModel.extraStoreFee?.compareTo(0.0) ?: 0) > 0) {
                extraStoreContainerHome.visibility = View.VISIBLE
                rvExtraStoreItems.visibility = View.VISIBLE
            }
        }


    }

    private fun rejectOrder() {

        val orderModel = orderDetailsViewModel.getOrderModel()


        if (orderModel == null) {
            showErrorToast(requireActivity(), "order not found")
            return
        }

        if (!checkInternet(requireContext())) {
            showErrorToast(requireActivity(), getString(R.string.no_internet_connection))
            return
        }

        SignalRService.getInstance()?.sendMessage(DECLINE_ORDER, AcceptOrderModel().apply {
            orderId = orderModel.id
        })

        dismissOrderView()

        navigateToOrderPanel()
    }

    private fun navigateToOrderPanel() {

        val activity = activity

        if (activity is MainActivity) {
            activity.mainFragmentModel.refresh()
            activity.onBackPressed()
        }


//        (activity as MainActivity).navController!!.popBackStack()
//        (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
    }

    private fun dismissOrderView() {
        btn_detect_location.visibility = View.VISIBLE
//        header_order_cell.slideUp()
        hideViewWithSlideDown(driver_new_order_footer)
        hideViewWithSlideDown(orderItemsContainer)
    }

    private fun acceptOrder() {


        val orderModel = orderDetailsViewModel.getOrderModel()


        if (orderModel == null) {
            showErrorToast(requireActivity(), getString(R.string.orderNotFound))
            return
        }

        if (!inAcceptDistance()) {
            doToast(requireContext(), getString(R.string.this_order_farther_than) +
                    "${GeneralConfig.instance.maxAcceptDistance}".plus(" ").plus(getString(R.string.km)))
            return
        }



        checkInternetConnection {
            model.onAcceptOrder(orderModel, isFromQueue)
            progressBarHome?.visibility = View.VISIBLE
        }

    }


    private fun inAcceptDistance(): Boolean {


        val orderModel = orderDetailsViewModel.getOrderModel()

        orderModel ?: return false


        if (!::currentLatLng.isInitialized)
            return false

        if (GeneralConfig.instance.maxAcceptDistance == 0)
            return false


        val distanceToPickup = calcDistanceBetweenTwoLocations(
                currentLatLng.latitude,
                currentLatLng.longitude,
                orderModel.pickupLocation?.latitude,
                orderModel.pickupLocation?.longitude
        )

        Timber.e(distanceToPickup.toString())

        return distanceToPickup <= GeneralConfig.instance.maxAcceptDistance.toFloat()

    }

    private fun addObservers() {

        mainActivityModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {
//            if (it.response == null) return@Observer
//            orderState = it.response
//
//            if (orderState.order.orderStatus == ASSIGNING_DRIVER) {
//                displayReceivedOrder()
//                return@Observer
//            }

//            if (orderState.order.orderStatus in DRIVER_ASSIGNED..DELIVERED) {
//                (activity as MainActivity).navController!!.navigate(R.id.orderProcessFragment)
//                return@Observer
//            }
        })


        MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
            checkOnlineStatus(isOnline)
        })


        mainModel.orderReceivedLiveData.observe(viewLifecycleOwner, Observer {
//            orderState = it
//            displayReceivedOrder()
        })

        mainModel.getHeatMapLiveData.observe(viewLifecycleOwner, Observer { nearstHeatPoints ->
//            ordersPoints = nearstHeatPoints
//            drawHeatMap()
        })



        mainModel.addedToHeatMapLiveData.observe(viewLifecycleOwner, Observer { newHeatPoint ->
//            ordersPoints.putAll(newHeatPoint)
//            updateHeatMap()
        })

        mainModel.removedFromQueueLiveData.observe(viewLifecycleOwner, Observer { removedOrderId ->
//            ordersPoints.remove(removedOrderId)
//            updateHeatMap()
        })

        model.driverAcceptedOrderLiveData?.observe(viewLifecycleOwner, Observer {

//            model.onAcceptedOrder()


//            MainFragment.instance?.hasOrder = true
//            (activity as MainActivity).navController!!.popBackStack()
//
//            //Navigate to OrderProcess Fragment
//            if (activity is MainActivity) {
//                (activity as MainActivity).navigateToOrderProcessFragment(it)
//            }
//
//
//            progressBarHome?.visibility = View.GONE
        })

        mainModel.orderDeclinedLiveData.observe(viewLifecycleOwner, Observer {
//            navigateToOrderPanel()
        })



        mainModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
//            navigateToOrderPanel()
        })

        mainModel.orderDismissLiveData.observe(viewLifecycleOwner, Observer {
//            dismissOrderView()
//            navigateToOrderPanel()
        })

        mainModel.socketErrorLiveData.observe(viewLifecycleOwner, Observer { socketErrorMessage ->
//            doToast(requireContext(), socketErrorMessage)
//            progressBarHome?.visibility = View.GONE
        })


        orderDetailsViewModel.orderDetailsRes.observe(viewLifecycleOwner, Observer {
            addOrderDetailsPandelView(it.data)
        })

        model.receivedOrderSocket.observe(viewLifecycleOwner, Observer {
            addOrderDetailsPandelView(it)
        })

        model.orderDismissedSocket.observe(viewLifecycleOwner, Observer {
            onOrderCanceled(it)

        })
    }

    private fun onOrderCanceled(it: String?) {
        dismissOrderView()
        map.clear()
        getCurrentLocation {
            it?.let { it1 -> addCurrenLocationMarker(it1) }
        }
        if (isFromQueue)
            activity?.onBackPressed()
    }

    private fun checkOnlineStatus(isOnline: Boolean? = MainActivity.instance?.isConnected) {

        if (!isOnline!!)
            dismissOrderView()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map, requireActivity())
        detectCurrentLocation()
        PolygonUtils.drawPolygonsGeometryMap(map, PolygonUtils.geometries)
    }

    private fun addMarkers(orderModel: OrderModel?) {

        orderModel ?: return


        if (!::map.isInitialized) {
            return
        }
        //store marker
        map.addMarker(MarkerOptions().apply {
            position(LatLng(orderModel?.pickupLocation?.latitude
                    ?: 0.0, orderModel?.pickupLocation?.longitude ?: 0.0))
            icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_store_new))
        })


        //client marker
        map.addMarker(MarkerOptions().apply {
            position(LatLng(orderModel.dropOffLocation?.latitude
                    ?: 0.0, orderModel.dropOffLocation?.longitude ?: 0.0))
            icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))
        })
    }

    private fun detectCurrentLocation() {

        getCurrentLocation { location ->

            location?.let {
                currentLatLng = LatLng(it.latitude, it.longitude)
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 13f))
                addCurrenLocationMarker(location)
                addMarkers(orderDetailsViewModel.getOrderModel())
                updateDistances(orderDetailsViewModel.getOrderModel())
            }
        }
    }

    private fun addCurrenLocationMarker(location: Location) {
        map.addMarker(MarkerOptions().apply {
            position(LatLng(location.latitude , location.longitude))
            icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))
        })

    }

    private fun getHeatMapAPI() {
        if (!isAdded)
            return

        if (MainFragment.instance?.currentLatLng == null) {
            return
        }

        currentLatLng = MainFragment.instance?.currentLatLng!!
        mainModel.getHeatPoint(currentLatLng.latitude, currentLatLng.longitude)
    }

    override fun onPauseFragment() {

    }

    override fun onResumeFragment() {
        if (!isAdded)
            return

        checkOnlineStatus()
        getHeatMapAPI()
    }

}

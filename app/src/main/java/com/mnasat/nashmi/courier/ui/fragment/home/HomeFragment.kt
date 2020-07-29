package com.mnasat.nashmi.courier.ui.fragment.home

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.PorterDuff
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.activity.addCallback
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.appizona.yehiahd.fastsave.FastSave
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
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER
import com.mnasat.nashmi.courier.socket.ACCEPT_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.socket.DECLINE_ORDER
import com.mnasat.nashmi.courier.ui.SocketViewModel
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsViewModel
import com.mnasat.nashmi.courier.ui.multiple.main.MainFragmentViewModel
import com.mnasat.nashmi.courier.ui.multiple.other.FragmentLifecycle
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkLocationPermissions
//import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.activity_close_order.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.rvExtraStoreItems
import kotlinx.android.synthetic.main.fragment_home.tvProductsDummy
import kotlinx.coroutines.*
import java.util.*


class HomeFragment : BaseFragment(), OnMapReadyCallback, FragmentLifecycle {


    private var rootView: View? = null
    private var ordersPoints = mutableMapOf<String, LatLng>()
    private lateinit var mProvider: HeatmapTileProvider
    private lateinit var mOverlay: TileOverlay
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var map: GoogleMap
    private lateinit var currentLatLng: LatLng
    private lateinit var orderState: Response
    private var isFromQueue: Boolean = false
    private val model by viewModels<HomeViewModel>()
    private val mainModel by viewModels<MainFragmentViewModel>()
    private val socketViewModel by viewModels<SocketViewModel>()


    private val mainActivityModel by viewModels<MainActivityViewModel>()
    val viewModel = OrderDetailsViewModel()

    companion object {
        var mJob: Job? = null
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        Log.e(TAG, "DDDDD OOooo")
        rootView = inflater.inflate(R.layout.fragment_home, container, false)
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mJob = CoroutineScope(Dispatchers.Main).launch {

            checkOrderFromQueue()
            initMap()

            addListeners()

            withContext(Dispatchers.Main) { moveViewDownVertically(orderItemsContainer, resources.displayMetrics.density) }

            addObservers()

            listenSocketMethods()
        }

    }

    private suspend fun checkOrderFromQueue() {
        withContext(Dispatchers.Main) {
            if (arguments?.getSerializable(ORDER_ID_LIST_QUEUE) == null) {
                return@withContext
            }
            val orderId = arguments?.getString(ORDER_ID_LIST_QUEUE)!!
            viewModel.getOrdersDetails(orderId)
            viewModel.observedOrderDetailsResponse.observe(viewLifecycleOwner, Observer {
                orderState = it.response
                isFromQueue = true

                if (it?.response?.order != null)
                    displayReceivedOrder()
                else {
                    //show message error
                    activity?.let { it1 -> showErrorToast(it1, getString(R.string.orderNotFound)) }
                }

                addMarkers()
            })

        }
    }

    private suspend fun listenSocketMethods() {
        withContext(Dispatchers.IO) {
            socketViewModel.listenSocketMethods()
        }
    }

    private fun displayReceivedOrder() {
<<<<<<< HEAD


=======
>>>>>>> c0604467832f10421ae3a88d34c30a3898a0422e
//        header_order_cell?.slideDown()
        showViewWithSlideUp(driver_new_order_footer)
        orderItemsContainer.visibility = View.VISIBLE
        showViewWithSlideUp(orderItemsContainer)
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
        if (!this::orderState.isInitialized) {
            return
        }

        if (orderState?.order?.extraFee != 0.0) {
//            extraStoreContainerHome.visibility = View.VISIBLE
//            tvExtraFees.text = orderState.order.extraFee
        }

//        val params = guideline.layoutParams as ConstraintLayout.LayoutParams
//        params.guidePercent = 0.5f
//        guideline.layoutParams = params
        var clientProfilePic: String = ""
        if (orderState?.order?.buyerInfo != null) {
            tvUserName.text = orderState?.order?.buyerInfo?.fullName
            clientProfilePic = identityURL + orderState?.order?.buyerInfo?.profilePictureUrl
        } else if (orderState?.user != null) {
            tvUserName.text = orderState?.user?.fullName
            clientProfilePic = identityURL + orderState?.user?.profilePictureUrl
        }

        tvTotalCost.text = (orderState?.order?.deliveryFee ?: "" +
        orderState?.order?.extraStoreFee ?: "" +
        orderState?.order?.extraFee?.toInt()).toString()

        if (orderState.order?.distance != null) {

            val calculatedPlaceDistance = orderState.order?.distance?.toFloat()?.let { round(it, 1) }
//            tvTotalDistance.text = calculatedPlaceDistance.toString() + getString(R.string.km)
//            tvAddressDistance?.text = calculatedPlaceDistance.toString() + getString(R.string.km)
            tvAddressDistance?.text = calculatedPlaceDistance.toString()
        }

        //user info
        setImage(clientProfilePic, iv_user as ImageView, requireContext())
//            Glide.with(this).load(clientProfilePic).into(iv_user as ImageView)
        val pickupGeoLocation = orderState?.order?.pickupLocationDetails
        tvLocationName.text = pickupGeoLocation


    }

    @SuppressLint("SetTextI18n")
    private fun updateDistances() {
        if (!::currentLatLng.isInitialized)
            return

        if (!::orderState.isInitialized)
            return

        val distanceToPickup = calcDistanceBetweenTwoLocations(
                currentLatLng?.latitude,
                currentLatLng?.longitude,
                orderState.order?.pickupLocation?.latitude,
                orderState.order?.pickupLocation?.longitude
        )
        try {
            tvPlaceDistance.text = round(distanceToPickup, 1).toString()
            tvDistanceFromCourierToClient.text = round(distanceToPickup, 1).toString()
        } catch (ex: Exception) {
//            Sentry.captureException(ex)
        }


    }

    private fun setOrderItemsAdapters() {

        rvExtraStoreItems.visibility = View.VISIBLE

        if (this::orderState.isInitialized) {

            if (orderState?.order == null) return
            if (orderState?.order?.items == null)
                return

            val orderItems = orderState?.order?.items?.filterNot { it.extra } as? ArrayList
            val extraOrderItems = orderState?.order?.items?.filter { it.extra } as? ArrayList

            if (!orderItems.isNullOrEmpty()) {
                rvOrderItems?.layoutManager = LinearLayoutManager(context)
                val orderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext(),
                        orderType = orderState?.order?.orderType!!.toInt())
                rvOrderItems?.adapter = orderDetailsAdapter
            }

            if (!extraOrderItems.isNullOrEmpty()) {
                rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
                val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraOrderItems, requireContext(),
                        orderType = orderState?.order?.orderType!!.toInt())
                rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
            }
        }


    }

    private fun customizeColors() {
        when (orderState?.order?.orderType?.toInt()) {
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

                val storeProfilePic = identityURL + orderState?.order.store?.profilePictureUrl
                setImage(storeProfilePic, civStoreImage as ImageView, requireContext())
//                Glide.with(this).load(storeProfilePic).into(civStoreImage as ImageView)
                tvStoreName.text = orderState?.order?.store?.fullName
                tvLocationName.text = orderState?.order?.store?.fullName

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

    private suspend fun initMap() {
        withContext(Dispatchers.Main) {
            val mapFragment = childFragmentManager
                    .findFragmentById(R.id.fragmentMapHomeFragment) as? SupportMapFragment
            mapFragment?.getMapAsync(this@HomeFragment)
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        }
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
        } catch (ex: Exception) {
//            Sentry.captureException(ex)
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


    private suspend fun addListeners() {

        withContext(Dispatchers.Main) {
            requireActivity().onBackPressedDispatcher.addCallback(this@HomeFragment, onBackPressed = {
                navigateToOrderPanel()
            })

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

    }

    private fun toggleItemsSlider() {
        if (tvProductsDummy.visibility == View.VISIBLE) {

            moveViewDownVertically(orderItemsContainer, resources.displayMetrics.density)
            tvProductsDummy.visibility = View.GONE
            extraStoreContainerHome.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE

            btn_detect_location?.visibility = View.VISIBLE


        } else {

            btn_detect_location?.visibility = View.GONE

            moveViewUpVertically(orderItemsContainer)
            tvProductsDummy?.visibility = View.VISIBLE

            if (orderState.order?.extraStoreFee?.toString() != "0.0") {
                extraStoreContainerHome.visibility = View.VISIBLE
                rvExtraStoreItems.visibility = View.VISIBLE
            }

        }


    }

    private fun rejectOrder() {
        if (!checkInternet(requireContext())) {
            return
        }


        SignalRService.instance?.sendMessage(DECLINE_ORDER, AcceptOrderModel().apply {
            orderId = orderState.order?.id
        })

        dismissOrderView()

        navigateToOrderPanel()
    }

    private fun navigateToOrderPanel() {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.mainFragment)
    }

    private fun dismissOrderView() {
//        btn_detect_location.visibility = View.VISIBLE
//        header_order_cell.slideUp()
        hideViewWithSlideDown(driver_new_order_footer)
        hideViewWithSlideDown(orderItemsContainer)
    }

    private fun acceptOrder() {
        if (!checkInternet(requireContext()))
            return

        if (!::orderState.isInitialized)
            return

        if (!inAcceptDistance()) {
            doToast(requireContext(), getString(R.string.this_order_farther_than) +
                    "${GeneralConfig.instance.maxAcceptDistance}".plus(" ").plus(getString(R.string.km)))
            return
        }

        val acceptModel = AcceptOrderModel().apply {
            orderId = orderState.order?.id
        }


        if (isFromQueue)
            SignalRService.instance?.sendMessage(ACCEPT_ORDER_FROM_LIST_QUEUE, acceptModel)
        else
            SignalRService.instance?.sendMessage(ACCEPT_ORDER, acceptModel)

        // save open selected order after accepted
        //todo navigate with orderId in bundle

        FastSave.getInstance().saveString(ORDER_ID, acceptModel.orderId)

        progressBarHome?.visibility = View.VISIBLE

    }

    private suspend fun addObservers() {

        withContext(Dispatchers.Main) {

            mainActivityModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {
                if (it?.response == null) return@Observer
                orderState = it?.response!!


                if (orderState?.order?.orderStatus == ASSIGNING_DRIVER) {
                    displayReceivedOrder()
                    return@Observer
                }

//            if (orderState.order.orderStatus in DRIVER_ASSIGNED..DELIVERED) {
//                (activity as MainActivity).navController!!.navigate(R.id.orderProcessFragment)
//                return@Observer
//            }
            })


            MainActivity.instance?.statusLiveDate?.observe(viewLifecycleOwner, Observer { isOnline ->
                checkOnlineStatus(isOnline)
            })




            socketViewModel.orderReceivedLiveData.observe(viewLifecycleOwner, Observer {
                orderState = it
                displayReceivedOrder()
            })



            mainModel.getHeatMapLiveData.observe(viewLifecycleOwner, Observer { nearstHeatPoints ->
                ordersPoints = nearstHeatPoints
                drawHeatMap()
            })



            socketViewModel.addedToHeatMapLiveData.observe(viewLifecycleOwner, Observer { newHeatPoint ->
                ordersPoints.putAll(newHeatPoint)
                updateHeatMap()
            })



            socketViewModel.removedFromQueueLiveData.observe(viewLifecycleOwner, Observer { removedOrderId ->
                ordersPoints.remove(removedOrderId)
                updateHeatMap()
            })


            socketViewModel.driverAcceptedOrderLiveData.observe(viewLifecycleOwner, Observer {
                MainActivity.instance?.hasOrder = true

                if(orderState?.order?.id == null)
                    return@Observer
                (activity as MainActivity).navController!!.popBackStack()
                val bundle = Bundle()
                bundle.putString(ORDER_ID, orderState.order?.id)
                (activity as MainActivity).navController!!.navigate(R.id.orderDetails, bundle)
                progressBarHome?.visibility = View.GONE
            })


            socketViewModel.orderDeclinedLiveData.observe(viewLifecycleOwner, Observer {
                navigateToOrderPanel()
            })



            socketViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
                navigateToOrderPanel()
            })



            socketViewModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
                navigateToOrderPanel()
            })


            socketViewModel.orderDismissLiveData.observe(viewLifecycleOwner, Observer {
                dismissOrderView()
                navigateToOrderPanel()
            })


            mainModel.errorMessage.observe(viewLifecycleOwner, Observer {
                // doToast(context!!, it)
            })


            socketViewModel.socketErrorLiveData.observe(viewLifecycleOwner, Observer { socketErrorMessage ->
                doToast(requireContext(), "Socket Error")
                progressBarHome?.visibility = View.GONE
            })
        }
    }

    private fun checkOnlineStatus(isOnline: Boolean? = MainActivity.instance?.isConnected) {
        if (!::orderState.isInitialized)
            return
        if (!isOnline!!)
            dismissOrderView()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        setMapStyle(map, requireActivity())
        detectCurrentLocation()
        PolygonUtils.drawPolygonsGeometryMap(map, PolygonUtils.geometries)
    }

    private fun addMarkers() {

        if (!::map.isInitialized) {
            return
        }

        if (!this::currentLatLng.isInitialized)
            return

        if (currentLatLng.latitude == 0.0 || currentLatLng.longitude == 0.0)
            return

        map.addMarker(MarkerOptions().apply {
            position(currentLatLng)
            icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))
        })

        if (!::orderState.isInitialized)
            return

        //store marker
        map.addMarker(MarkerOptions().apply {
            position(LatLng(orderState.order?.pickupLocation?.latitude
                    ?: 0.0, orderState.order?.pickupLocation?.longitude ?: 0.0))
            icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_store_new))
        })


        //client marker
        map.addMarker(MarkerOptions().apply {
            position(LatLng(orderState.order?.dropOffLocation?.latitude
                    ?: 0.0, orderState.order?.dropOffLocation?.longitude ?: 0.0))
            icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))
        })
    }

    private fun detectCurrentLocation() {
        if (checkLocationPermissions(activity = requireActivity())) {
            fusedLocationClient.lastLocation.addOnSuccessListener(requireActivity()) { location ->
                if (location == null) return@addOnSuccessListener
                if (location.latitude == 0.0 || location.longitude == 0.0)
                    return@addOnSuccessListener

                location?.let {
                    currentLatLng = LatLng(it.latitude, it.longitude)
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 13f))
                    addMarkers()
                    updateDistances()
                }
            }
        }

    }

    private fun getHeatMapAPI() {
        if (!isAdded)
            return

        if (MainActivity.instance?.currentLatLng == null) {
            return
        }

        currentLatLng = MainActivity.instance?.currentLatLng!!
        mainModel.getHeatPoint(currentLatLng.latitude, currentLatLng.longitude)
    }

    override fun onPauseFragment() {
        removeObservers()


    }

    override fun onStop() {
        super.onStop()
        mJob?.cancel()
    }


    override fun onResumeFragment() {
        if (!isAdded)
            return

        checkOnlineStatus()
        getHeatMapAPI()

    }


    private fun removeObservers() {
        socketViewModel.socketErrorLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.driverAcceptedOrderLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.removedFromQueueLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.addedToHeatMapLiveData.removeObservers(viewLifecycleOwner)
        mainModel.getHeatMapLiveData.removeObservers(viewLifecycleOwner)
        mainActivityModel.mLDDriverStateResponse.removeObservers(viewLifecycleOwner)
        viewModel.observedOrderDetailsResponse.removeObservers(viewLifecycleOwner)
        MainActivity.instance?.statusLiveDate?.removeObservers(viewLifecycleOwner)
        socketViewModel.orderReceivedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDeclinedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.isOrderCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.isStoreCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDismissLiveData.removeObservers(viewLifecycleOwner)
        model.errorMessage.removeObservers(viewLifecycleOwner)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        try {
            removeObservers()
        }catch (e:Exception){

        }
        rootView = null
    }
}

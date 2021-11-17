package com.mnasat.nashmi.courier.presentation.home.map

import android.annotation.SuppressLint
import android.graphics.PorterDuff
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.lifecycle.*
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.*
import base.shgardi.basestructure.image_url.imageIdentityURL
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentHomeBinding
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.disableacceptorder.DisallowedToAcceptOrderDialog
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.wallet.chargewallet.CourierChargeWalletActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.driver_new_order_cell.*
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.layout_order_price_range.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import timber.log.Timber
import java.util.*


open class MapHomeFragment : CourierAppBaseAFragment<FragmentHomeBinding>() {

    val updateDriverLocationSingle by inject<UpdateDriverLocationSingle>()

    protected var isFromQueue = true

    private var ordersPoints = mutableMapOf<String, ShgardiLatLng>()
    private var map: IShgardiMap? = null
    private var currentLatLng: ShgardiLatLng? = null

    val model by sharedViewModel<MapOrderDetailsViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_home

    override fun initUI(savedInstanceState: Bundle?) {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initMap()

        addListeners()

        addObservers()
    }


    protected fun addOrderDetailsPandelView(it: OrderModel?) {
        if (it == null) {
            showOrderNotFoundError()
            return
        }
        displayReceivedOrder(it)
        addMarkers(it)
    }

    private fun displayReceivedOrder(orderModel: OrderModel?) {
        nested_scroll_view.visibility = View.VISIBLE
        tvProductsDummy.visibility = View.VISIBLE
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

        //if (orderModel?.orderType in listOf(OrderType.SYSTEM_INTEGRATION_CASH_SILENT, OrderType.SYSTEM_INTEGRATION_SILENT))
        // nested_scroll_view.visibility = View.GONE

    }

    @SuppressLint("SetTextI18n")
    private fun setOrderInfo(orderModel: OrderModel?) {


        orderModel ?: return


        var clientProfilePic = ""
        if (orderModel.buyerInfo != null) {
            if (orderModel.orderType !in listOf(
                    OrderType.SYSTEM_INTEGRATION,
                    OrderType.SYSTEM_INTEGRATION_CASH,
                    OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                    OrderType.SYSTEM_INTEGRATION_SILENT
                )
            ) {
                tvUserName.text = orderModel.buyerInfo?.fullName
                clientProfilePic = imageIdentityURL + orderModel.buyerInfo?.profilePictureUrl
            }
        }

        if (GeneralConfig.instance?.showPaymentType == true) {
           // tvPaymentType.text = getPaymentTypeText(orderModel.paymentType)
//            ivPaymentMethod.setImageDrawable(setPaymentImage(orderModel?.paymentType
//                    ?: PaymentType.Cash))
        }
//        cl_payment.visibility =
//            if (GeneralConfig.instance?.showPaymentType == true) View.VISIBLE else View.GONE

        // todo handle for order merchant
        if (orderModel.orderType == OrderType.MERCHANT) {
            if (orderModel.deliveryFeeR == 0.0 && orderModel.distanceTimesR == 0.0) {
                ll_pickup_distance.visibility = View.GONE
                ll_integration_determined_later.visibility = View.VISIBLE
            }
        }

        if (orderModel.orderType == OrderType.INTEGRATION) {
            ll_pickup_distance.visibility = View.GONE
            ll_integration_determined_later.visibility = View.VISIBLE
        }


        orderModel.setupDeliveryFee(context, tvTotalCost, tvSarMapHome)


        tvAddressDistance?.text = orderModel.getFromCourierToStoreDistanceFormat(currentLatLng)

        //user info
        if (clientProfilePic.isNotEmpty()) setImage(
            clientProfilePic,
            iv_user as ImageView,
            requireContext()
        )
        val pickupGeoLocation = orderModel.pickupLocationDetails
        tvLocationName.text = pickupGeoLocation

        if (orderModel.needEstimatePrice() == true) {
            include_layout_order_range.visibility = View.VISIBLE
            view112.visibility = View.VISIBLE
            tv_order_price_range.text = orderModel.extractOrderPriceRange(requireContext())
            cl_order_price.visibility = View.GONE
            view11.visibility = View.GONE
        } else {
            include_layout_order_range.visibility = View.GONE
            view112.visibility = View.GONE
            cl_order_price.visibility = View.VISIBLE
            view11.visibility = View.VISIBLE
        }

    }

    /* private fun OrderModel.checkDeliveryFee(): String? {
         return if (deliveryFeeAfterDiscount != deliveryFee)
             deliveryFeeAfterDiscount?.toString()
         else
             deliveryFee.toString()
     }*/

    @SuppressLint("SetTextI18n")
    private fun updateDistances(orderModel: OrderModel?) {

        currentLatLng ?: return

        try {
            tvPlaceDistance.text =
                orderModel?.getFromStoreToClientDistanceFormat()//round(distanceToPickup, 1).toString()
            tvDistanceFromCourierToClient.text =
                orderModel?.getFromCourierToClientDistanceFormat(currentLatLng)//round(distanceToPickup, 1).toString()
        } catch (e: Exception) {

        }


    }

    private fun setOrderItemsAdapters(orderModel: OrderModel?) {
        if (!isAdded || isDetached) return

        orderModel ?: return


        orderModel.items ?: return

        val orderItems = orderModel.items?.filterNot { it.isExtra ?: false } as? ArrayList
        val extraOrderItems = orderModel.items?.filter { it.isExtra ?: false } as? ArrayList

        if (!orderItems.isNullOrEmpty()) {

            if (orderModel.isOrderFood()) {
                rvOrderItems?.layoutManager = LinearLayoutManager(context)

                CoroutineScope(Dispatchers.IO).launch {
                    val finalList = withContext(Dispatchers.IO) {
                        val mainList = mutableListOf<CustomItemHandler>()
                        orderItems.forEach { item ->
                            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
                            val additions = mutableListOf<ItemModel>()
                            additions.addAll(itemsModel?.additions ?: return@forEach)
                            additions.addAll(itemsModel.options ?: return@forEach)

                            mainList.add(
                                CustomItemHandler(
                                    additions = additions,
                                    removals = itemsModel.removes,
                                    note = item.note,
                                    itemName = itemsModel.info?.getName(),
                                    quantity = item.quantity,
                                    sandwichPrice = itemsModel.skus?.get(0)?.price,
                                    totalPrice = itemsModel.price,
                                    image = handleImageUrl(item.imageUrl),
                                    sandSize = itemsModel.skus?.get(0)?.localizedName?.getName()
                                )
                            )
                        }
                        mainList
                    }

                    withContext(Dispatchers.Main) {
                        val orderDetailsAdapter =
                            FinalOrderDetailsAdapter(finalList, requireContext(), false)

                        rvOrderItems?.adapter = orderDetailsAdapter
                        rvOrderItems?.visibility = View.VISIBLE
                        nested_scroll_view.visibility = View.VISIBLE
                        tvProductsDummy?.visibility = View.VISIBLE
                    }
                }
            } else {
                rvOrderItems?.layoutManager = LinearLayoutManager(context)

                val orderDetailsAdapter = OrderDetailsAdapter(
                    orderItems, requireContext(), orderType = orderModel.orderType?.toInt()
                        ?: OrderType.NORMAL
                )

                rvOrderItems?.adapter = orderDetailsAdapter
                rvOrderItems?.visibility = View.VISIBLE
                nested_scroll_view.visibility = View.VISIBLE
                tvProductsDummy?.visibility = View.VISIBLE

            }
        }

        if (!extraOrderItems.isNullOrEmpty()) {
            rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
            val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(
                extraOrderItems, requireContext(),
                orderType = orderModel.orderType ?: OrderType.NORMAL
            )
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
            rvExtraStoreItems?.visibility = View.VISIBLE
            extraStoreContainerHome.visibility = View.VISIBLE
            nested_scroll_view.visibility = View.VISIBLE
            tvProductsDummy?.visibility = View.VISIBLE
        }

    }

    private fun customizeColors(orderModel: OrderModel?) {
        when (orderModel?.orderType) {
            OrderType.NORMAL -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_orange_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_yellow_view
                )


                customizeStuffColors(R.color.yellow_orange)

            }

            OrderType.FOOD -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_jasper_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_jasper_view
                )


                customizeStuffColors(R.color.jasper_2)

            }

            OrderType.INTEGRATION,
            OrderType.SYSTEM_INTEGRATION,
            OrderType.SYSTEM_INTEGRATION_CASH,
            OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
            OrderType.SYSTEM_INTEGRATION_SILENT -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_blue_header
                )
                tvLocationName.background =
                    ContextCompat.getDrawable(requireActivity(), R.drawable.top_cornered_blue_view)


                customizeStuffColors(R.color.medium_persian_blue)

            }

            OrderType.PACKAGE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_international_orange_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_orange_view
                )


                customizeStuffColors(R.color.international_orange)


            }

            OrderType.SERVE -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_dark_pink_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_dark_pink_view
                )


                customizeStuffColors(R.color.dark_pink)

            }

            OrderType.INTEGRATION -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_orange_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_yellow_view
                )


                customizeStuffColors(R.color.yellow_orange)

                civStoreImage.setImageResource(R.drawable.bask)


            }


            OrderType.SEARCH -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_orange_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_yellow_view
                )
//                if (extraFeesContainer != null) {
//                    extraFeesContainer.visibility = View.GONE
//                }

                customizeStuffColors(R.color.yellow_orange)

            }

            OrderType.MERCHANT -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_merchant_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_merchant_view
                )
                btnAccept.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.accept_button_merchangt_bg
                )
//                StoreInfo.visibility = View.VISIBLE

//                val storeProfilePic = identityURL + orderModel.store?.profilePictureUrl
//                setImage(storeProfilePic, civStoreImage as ImageView, requireContext())
//                tvStoreName.text = orderModel.store?.fullName
//                tvLocationName.text = orderModel.store?.fullName

                customizeStuffColors(R.color.merchantColor)


            }

            OrderType.GROCERY -> {

                Timber.e(" GROCERY GROCERYGROCERY")
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_grocery_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_grocery_view
                )
                //here will hiding


                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE


                customizeStuffColors(R.color.dark_slate_blue)


            }


            OrderType.PHARMACY -> {
                orderItemsContainer.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.order_process_pharmacy_header
                )
                tvLocationName.background = ContextCompat.getDrawable(
                    requireActivity(),
                    R.drawable.top_cornered_pharmacy_view
                )
                //here will hiding

                llDistanceFromTo.visibility = View.GONE
                llDistanceTo.visibility = View.VISIBLE



                customizeStuffColors(R.color.mountain_meadow)

            }
        }

    }

    private fun customizeStuffColors(color: Int) {

        tvOrderNearest.setTextColor(
            ContextCompat.getColor(
                requireActivity(),
                color
            )
        )

        ivOrderSeparator.setColorFilter(
            ContextCompat.getColor(
                requireActivity(),
                color
            ), PorterDuff.Mode.SRC_IN
        )
    }

    private fun initMap() {
        val mapFragment =
            childFragmentManager.findFragmentById(R.id.fragmentMapHomeFragment) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {
                if (!isAdded || isDetached) return
                map = iMyMap
                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)
                //setMapStyle(map, requireActivity())


                try{
                    viewLifecycleOwner.let {
                    it.lifecycleScope.launchWhenStarted {

                        model.currentLocation.asFlow().collectLatest { location ->
                            try {
                                Timber.e("CollectingLocation ${location.toString()}")
                                if (!isAdded || isDetached) return@collectLatest
                                location?.let {
                                    currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                                    updateMap()
                                    getHeatMapAPI(location)
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }


                    }
                }

                model.currentLocation.observe(viewLifecycleOwner) { location ->
                    try {
                        if (!isAdded || isDetached) return@observe
                        location?.let {
                            currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                            updateMap()
                            getHeatMapAPI(location)
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                base.shgardi.basestructure.utils.PolygonUtils.drawPolygonsGeometryMap(
                    requireContext(),
                    map ?: return,
                    base.shgardi.basestructure.utils.PolygonUtils.geometries
                )
                }catch(e: Exception){}

            }

        })
    }

    private fun drawHeatMap() {
        if (ordersPoints.isEmpty())
            return

        try {

            map?.drawHitmap((ordersPoints.values as? ArrayList<ShgardiLatLng>) ?: return)

        } catch (e: Exception) {

        }

    }


    @SuppressLint("ClickableViewAccessibility")
    private fun addListeners() {

        ll_integration_determined_later.setOnClickListener {
            LocationDeterminedLaterDialog(requireContext()).showDialog(getString(R.string.location_determined_later_merchant))
        }
        btn_detect_location.setOnClickListener { detectCurrentLocation() }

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

        val orderModel = model.orderModel

        orderModel ?: return

        if (nested_scroll_view.visibility == View.VISIBLE) {

//            moveViewDownVertically(orderItemsContainer, resources.displayMetrics.density)
            nested_scroll_view.visibility = View.GONE
            rvOrderItems.visibility = View.GONE
            tvProductsDummy.visibility = View.GONE
            extraStoreContainerHome.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
        } else {
//            moveViewUpVertically(orderItemsContainer)
            nested_scroll_view.visibility = View.VISIBLE
            rvOrderItems.visibility = View.VISIBLE

            tvProductsDummy?.visibility = View.VISIBLE

            if ((orderModel.extraStoreFee?.compareTo(0.0) ?: 0) > 0) {
                extraStoreContainerHome.visibility = View.VISIBLE
                rvExtraStoreItems.visibility = View.VISIBLE
            }
        }


    }

    private fun rejectOrder() {
        dismissOrderView()
        findNavController().popBackStack()
    }

    open fun navigateToOrderPanel() {

        val activity = activity

        if (activity is MainActivity) {
            activity.mainFragmentModel.refresh()
            activity.mainFragmentModel.setSelectedTab(0)
        }
    }

    fun dismissWithoutNavigation() {
        model.orderModel ?: return
        model.onDismissOrder()
        btn_detect_location?.visibility = View.VISIBLE
        hideViewWithSlideDown(driver_new_order_footer)
        hideViewWithSlideDown(orderItemsContainer)
        detectCurrentLocation()
    }

    fun dismissOrderView() {
        try {
            dismissWithoutNavigation()
//            navigateToOrderPanel()
        } catch (ex: Exception) {
            ex.printStackTrace()
            navigateToOrderPanel()
        }
    }

    private fun acceptOrder() {

        val orderModel = model.orderModel


        if (orderModel == null) {
            showOrderNotFoundError()
            return
        }

        if (orderModel.id == null) {
            showOrderNotFoundError()
            return
        }

        model.callGetWallet().observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    val walletValue = it.data?.response?.balance?.toDouble() ?: 0.0

                    if (walletValue <= -100.0) {
                        DisallowedToAcceptOrderDialog().showDialog(requireActivity()) {
                            CourierChargeWalletActivity.startChargeWallet(context)
                        }
                        return@Observer
                    }
                    model.onAcceptOrder(orderModel, isFromQueue)
                        .observe(viewLifecycleOwner, Observer {
                            //Observe accept order socket
                            onOrderAccepted(it)

                        })
                }

                else -> activity?.let { it1 ->
                    showErrorToast(
                        it1,
                        getString(R.string.anErrorOccured)
                    )
                }
            }
        })


    }


    private fun inAcceptDistance(): Boolean {

        val orderModel = model.orderModel

        orderModel ?: return false

        currentLatLng ?: return false

        if (GeneralConfig.instance?.maxAcceptDistance == 0)
            return false

        val distanceToPickup = calcDistanceBetweenTwoLocations(
            currentLatLng?.latitude,
            currentLatLng?.longitude,
            orderModel.pickupLocation?.latitude,
            orderModel.pickupLocation?.longitude
        )

        Timber.e(distanceToPickup.toString())

        return distanceToPickup <= (GeneralConfig.instance?.maxAcceptDistance?.toFloat() ?: 0f)
    }

    private fun addObservers() {


        getDriverStatusLiveData()?.observe(viewLifecycleOwner, Observer {
            it ?: return@Observer
            checkOnlineStatus(it.data ?: false)
        })


        model.getHeatMapLiveData.observe(viewLifecycleOwner, Observer { nearstHeatPoints ->

            ordersPoints = nearstHeatPoints

//            drawHeatMap()
//            updateHeatMap()

            updateMap()
        })

        model.addedToHeatMapLiveData.observe(viewLifecycleOwner, Observer { newHeatPoint ->

//            newHeatPoint ?: return@Observer
//
//            ordersPoints.putAll(newHeatPoint)
            detectCurrentLocation()

        })


        model.removedFromQueueLiveData.observe(viewLifecycleOwner, Observer { removedOrderId ->
            removedOrderId ?: return@Observer
            detectCurrentLocation()

//            ordersPoints.remove(removedOrderId)
//            updateHeatMap()
        })

        /* model.orderDeclinedLiveData.observe(viewLifecycleOwner, Observer {
             it ?: return@Observer
             dismissOrderView()
         })*/


        model.isStoreCanceled.observe(viewLifecycleOwner, Observer {
            if (it?.equals(model.orderModel?.id) == true)
                dismissOrderView()
        })


        observeOrderReceive()

        model.orderDismissedSocket.observe(viewLifecycleOwner, Observer {

            it ?: return@Observer
            dismissOrderView()
        })


        //Order details
        model.orderDetailsRes.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()


            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {

                    if (it.data?.orderStatus ?: OrderStateEnum.ASSIGNING_DRIVER.status > OrderStateEnum.ASSIGNING_DRIVER.status) {
                        doToast(
                            requireContext(),
                            getString(R.string.order_assigned_to_another_driver)
                        )
                        dismissOrderView()
                        return@Observer
                    }

                    if (it.data == null) {
                        showOrderNotFoundError()
                        dismissOrderView()
                        return@Observer
                    }
                }

                else -> {
                    dismissOrderView()
                }
            }
        })


    }

    private fun onOrderAccepted(it: Resource<String?>) {
        hideDialogLoading()
        it ?: return
        when (it.status) {

            Status.LOADING -> showDialogLoading()

            Status.SUCCESS -> {
               try{
                   updateDriverLocationSingle.setOrderId(it.data)
                   navigateToOrderProcess(it.data)
                   MainActivity.sendRefreshOrderPanelBoradCast(context)
               }catch (ex: Exception){
                   ex.printStackTrace()
               }
            }

            else -> {

                if (!checkInternet(requireContext())) {
                    showConfirmMessagDialog(getString(R.string.poorConnectionPleaseTryAgain)) {
                        acceptOrder()
                    }
                    return
                }

                if (model.orderModel?.id.isNullOrEmpty()) {
                    showOrderNotFoundError()
                    dismissOrderView()
                    return
                }

                it.message?.let {
                    activity?.let { it1 -> doToast(it1, it, Toast.LENGTH_LONG) }
                    dismissOrderView()
                    // findNavController().popBackStack()
                    return
                }

                model.getOrderDetails(model.orderModel?.id.orEmpty())
            }
        }
    }

    private fun getDriverStatusLiveData(): LiveData<Resource<Boolean?>>? {

        val activity = activity

        if (activity is MainActivity)
            return activity.orderPanelFragment?.getDriverState()

        return null


    }

    private fun updateMap() {


        try {

            currentLatLng?.let { currentLatLng ->

                map?.clear()
                base.shgardi.basestructure.utils.PolygonUtils.drawPolygonsGeometryMap(
                    requireContext(),
                    map ?: return,
                    base.shgardi.basestructure.utils.PolygonUtils.geometries
                )

                addCurrenLocationMarker(Location("").apply {
                    latitude = currentLatLng.latitude
                    longitude = currentLatLng.longitude
                })

                addMarkers(model.orderModel)
                updateDistances(model.orderModel)
                drawHeatMap()
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }


    open fun observeOrderReceive() {
        model.receivedOrderLiveData.observe(viewLifecycleOwner, Observer {
            it ?: return@Observer
            addOrderDetailsPandelView(it)
        })
    }

    open fun navigateToOrderProcess(orderId: String?) {


        val activity = activity
        if (activity is MainActivity) {
            activity.navigateToOrderProcessFragment(orderId)
        }

        navigateToRunningOrder()
        dismissOrderView()
    }

    private fun navigateToRunningOrder() {
        val activity = activity

        if (activity is MainActivity) {
            activity.mainFragmentModel.refresh()
            activity.mainFragmentModel.setSelectedTab(1)
        }
    }


    protected fun checkOnlineStatus(isOnline: Boolean?) {

        Timber.e("checkOnlineStatus $isOnline")

        if (isOnline == false)
            dismissOrderView()
    }


    private fun addMarkers(orderModel: OrderModel?) {

        orderModel ?: return

        //store marker
        val storeMarker = ShgardiMarketOption().position(
            ShgardiLatLng(
                orderModel.pickupLocation?.latitude
                    ?: 0.0, orderModel.pickupLocation?.longitude ?: 0.0
            )
        )
        storeMarker.title(getString(R.string.store))
        storeMarker.icon(R.drawable.bitmap_store_new, requireActivity())

        try {
            map?.addMarker(storeMarker)

        } catch (e: Exception) {

        }


        //client marker
        val clientMarker = ShgardiMarketOption().position(
            ShgardiLatLng(
                orderModel.dropOffLocation?.latitude
                    ?: 0.0, orderModel.dropOffLocation?.longitude ?: 0.0
            )
        )
        clientMarker.title(getString(R.string.client))
        clientMarker.icon(R.drawable.bitmap_user, requireActivity())

        try {
            map?.addMarker(clientMarker)

        } catch (e: Exception) {

        }


    }

    private fun detectCurrentLocation() {
        getCurrentLocation { location ->
            location?.let {
                currentLatLng = ShgardiLatLng(it.latitude, it.longitude)
                updateMap()
                getHeatMapAPI(location)
            }
        }
    }

    private fun addCurrenLocationMarker(location: Location) {


        try {
            map ?: return

            map?.addMarker(ShgardiMarketOption().apply {
                position(ShgardiLatLng(location.latitude, location.longitude))
                icon(
                    R.drawable.ic_shgardi_current_location, requireActivity()
                )
            })

            map?.animateCamera(ShgardiLatLng(location.latitude, location.longitude), 13f)

        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }

    private fun getHeatMapAPI(location: Location) {
        if (!isAdded)
            return
        model.getHeatPoint(location.latitude, location.longitude)
    }


    private fun getPaymentTypeText(paymentType: Int): CharSequence? {
        return when (paymentType) {
            PaymentType.Cash -> context?.getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> context?.getString(R.string.paid_with_wallet2)
            PaymentType.Online -> context?.getString(R.string.paid_with_bank2)
            else -> context?.getString(R.string.paid_with_cash2)
        }
    }

}

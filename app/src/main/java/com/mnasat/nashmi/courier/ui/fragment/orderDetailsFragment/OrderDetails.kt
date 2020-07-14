package com.mnasat.nashmi.courier.ui.fragment.orderDetailsFragment

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.annotation.ColorRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.appizona.yehiahd.fastsave.FastSave
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.Listener
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.data.multipleInvoices
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
import com.mnasat.nashmi.courier.ui.activity.order_details.DROP_OFF_LOCATION_MARKER
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.activity.order_details.PICKUP_LOCATION_MARKER
import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.ClientWalletInfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.InfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.ui.fragment.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
import com.mnasat.nashmi.courier.utilis.*
import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.fragment_order_details.*
import kotlinx.android.synthetic.main.layout_order_is_ready.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*

const val CURRENT_LOCATION_MARKER = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3

class OrderDetails : BaseFragment(), OnMapReadyCallback, View.OnClickListener, GoogleMap.OnInfoWindowClickListener {

    //views
    lateinit var rootView: View
    private lateinit var mMap: GoogleMap

    private var response = Response()

    private var orderStatus = 0

    private var isExpanded: Boolean = false

    //payment vars
    var isDeliveredToCustomer = false
    var orderPaymentType = -1
    var isCash = true
    var isPaid = false

    // order items vars
    var orderItems: ArrayList<Item> = ArrayList()
    var extraStoresItems: ArrayList<Item> = ArrayList()

    private var mListener: OnOrderDetailsFragmentInteract? = null


    //location vars
    lateinit var easyWayLocation: EasyWayLocation
    var oldLocationLat: Double? = null
    var oldLocationLong: Double? = null
    private var currentLatLng: LatLng? = null


    //viewModels
    val model by viewModels<OrderProcessViewModel>()
    val mainActivityViewModel by viewModels<MainActivityViewModel>()
    val sharedViewModel by viewModels<SharedViewModel>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        model.listenSocketMethods()
        // todo subscribe socket error
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_order_details, null)
        getPassedArgs()
        initEasyWay()
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        return rootView
    }

    private fun initEasyWay() {
        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(object : Listener {
            override fun locationCancelled() {
            }

            override fun locationOn() {
                if (isAdded) {
                    if (PermissionsUtils.hasLocationPermissions(requireActivity())) {
                        ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_CODE_LOCATION_PERMISSON)
                    } else {
                        try {
                            easyWayLocation.beginUpdates()
                            oldLocationLat = easyWayLocation.latitude
                            oldLocationLong = easyWayLocation.longitude
                        } catch (ex: SecurityException) {
                            Sentry.captureException(ex)
                        }
                    }
                }
            }

            override fun onPositionChanged() {
                oldLocationLat = easyWayLocation.latitude
                oldLocationLong = easyWayLocation.longitude
            }

        })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            goBack()
        })
        getOrderDetails()
        observeOrderDetails()
        observeSocketResponses()
        observeFCMOrderCancelledBySystem()
        observeIssueInvoiceUpdate()
        observeLocationUpdates()
        assignOnClicks()
    }

    private fun getOrderDetails() {
        mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
    }


    private fun observeLocationUpdates() {
        sharedViewModel.updatedLocationLiveData.observe(requireActivity(), Observer {
            Log.d("TEstingUpdateLocation ", "triggered")

            if (isAdded && it != null) {
                Log.d("TEstingUpdateLocation ", "lat "+it.latitude + " lng "+it.longitude)
                currentLatLng = LatLng(it.latitude, it.longitude)
                addMarkersOnMapAndAnimate()
            }
        })

    }

    private fun observeIssueInvoiceUpdate() {
        sharedViewModel.issueInvoicePriceLiveData.observe(requireActivity(), Observer {
            if (isAdded && it != null) {
                try {
                    tv_order_cost_driver_process_final!!.text = (it.toDouble() + response.order.finalTotal - response.order.deliveryFeeAfterDiscount).toString().plus(" ").plus(getString(R.string.sar))
                } catch (ex: Exception) {
                    Sentry.captureException(ex)
                }
            }
        })
    }

    private fun assignOnClicks() {
        ib_call_driver_order_process_final.setOnClickListener(this)
        btnOrderDetails_final.setOnClickListener(this)
        ibIssueInvoice_final.setOnClickListener(this)
        ib_chat_driver_order_process_final.setOnClickListener(this)
        cancelOrderContainer_final.setOnClickListener(this)
        tvGoogleMap_final.setOnClickListener(this)
        btnChangeStatus_final.setOnClickListener(this)
        iv_search_driver_loading_final.setOnClickListener(this)
        btn_detect_location_final.setOnClickListener(this)
        tvLocationName_final.setOnClickListener(this)
        ivFloatingButton_final.setOnClickListener(this)
        btn_cancel_order_order_process_final.setOnClickListener(this)
        linearStoreGoogleMap_final.setOnClickListener(this)
        linearClientGoogleMap_final.setOnClickListener(this)
        tvCancelOrder_final.setOnClickListener(this)
        ivIssueInvoice_final.setOnClickListener(this)
        tvComplain_final.setOnClickListener(this)
        btn_complain_final.setOnClickListener(this)
        ivInfo.setOnClickListener(this)

    }


    override fun onMapReady(map: GoogleMap?) {
        mMap = map!!
        mMap.uiSettings?.isCompassEnabled = false
        mMap.uiSettings?.isRotateGesturesEnabled = false
        setMapStyle(map, requireActivity(), TAG)

        updateDriverLocation()
        if (response.order != null)
            addMarkersOnMapAndAnimate()
    }

    private fun observeOrderDetails() {
        mainActivityViewModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {
            if (it == null || it.response == null) {
                orderReassignedToAnotherDriver()
                return@Observer
            }

            if (!it.response.items.isNullOrEmpty())
                initOrderItems(it)

            FastSave.getInstance().saveString(ORDER_ID, response.order?.id)
            FastSave.getInstance().saveObject(CLIENT_DATA, response)
            orderStatus = it.response.order.orderStatus
            response = it.response
            isPaid = it.response.order.isPaid
            isDeliveredToCustomer = it.response?.order!!.isDelivered
            orderPaymentType = it.response.order.paymentType
            isCash = when (orderPaymentType) {
                PaymentType.Cash -> true
                else -> false
            }

            initUiBasedOnOrderType()

            setUi()

            addMarkersOnMapAndAnimate()


        })

    }

    private fun initOrderItems(it: GetDriverOrderStatesResponse) {
        orderItems.clear()
        extraStoresItems.clear()
        for (i in 0 until it.response.order.items.size) {
            if (it.response.order.items[i].extra)
                extraStoresItems.add(it.response.order.items[i])
            else
                orderItems.add(it.response.order.items[i])
        }
        initOrderDetailsList()
        initExtraStoreOrderDetailsList()

    }

    private fun initOrderDetailsList() {
        rvDetails_final?.layoutManager = LinearLayoutManager(context)
        val orderDetailsAdapter: OrderDetailsAdapter? = OrderDetailsAdapter(orderItems, requireActivity(), object : OrderDetailsAdapter.OnItemClickListener {
            override fun onOrderDetailsItemClick(pos: Int) {
            }
        },
                orderType = response.order?.orderType!!.toInt())
        rvDetails_final?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList() {
        rvExtraStoreItems_final?.layoutManager = LinearLayoutManager(context)
        rvExtraStoreItems_final?.setHasFixedSize(false)

        val extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = OrderDetailsAdapter(extraStoresItems, requireContext(), object : OrderDetailsAdapter.OnItemClickListener {
            override fun onOrderDetailsItemClick(pos: Int) {
            }
        })
        rvExtraStoreItems_final?.adapter = extraStoreOrderDetailsAdapter
    }

    private fun orderReassignedToAnotherDriver() {
        doToast(requireActivity(), getString(R.string.order_assigned_to_another_driver))
        FastSave.getInstance().deleteValue(ORDER_ID)
        mListener?.onOrderDetailsFragmentInteract()
    }

    private fun observeSocketResponses() {
        model.socketErrorType.observe(viewLifecycleOwner, Observer {
            if (it != null && it == DISALLOWED_OPERATION) {
                doToast(requireActivity(), getString(R.string.operation_not_allowed))
                finishOrder()
                mListener?.onOrderDetailsFragmentInteract()
                goBack()
            }
        })
        model.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }
        })
        model.isStoreCanceled.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }
        })
        model.orderStatusResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            try {
                if (Parser.getOrderId(it) == FastSave.getInstance().getString(ORDER_ID, "")) {
                    orderStatus = Parser.getOrderStatusFromJson(it)
                }
            } catch (ex: Exception) {
                Sentry.captureException(ex)
            }
        })
        model.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
            if (response.order.id.isNullOrEmpty() || it.isNullOrEmpty()) return@Observer
            if (response.order.id!! == it) {
                incrementChatBadge()
            }

        })
        model.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                mListener?.onOrderDetailsFragmentInteract()
                goBack()

            }

        })
        model.userOrderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
            if (it) {
                isDeliveredToCustomer = true
                mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
            }

        })
        model.userOrderPaymentTypeUpdated.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            try {
                if (Parser.getOrderId(it) == FastSave.getInstance().getString(ORDER_ID, "")) {
                    orderPaymentType = Parser.getPaymentType(it)
                    isCash = when (orderPaymentType) {
                        PaymentType.Cash -> true
                        else -> false
                    }
                }
            } catch (ex: Exception) {
                Sentry.captureException(ex)
            }

        })
        model.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            if (it) {
                isPaid = true
                ClientWalletInfoDialog(requireContext()).showDialog()
            }

        })
    }

    private fun incrementChatBadge() {
        tv_number_of_messages_chat_order_process_final.visibility = View.VISIBLE
        val numberOfMessages = tv_number_of_messages_chat_order_process_final.text.toString().toInt() + 1
        tv_number_of_messages_chat_order_process_final.text = numberOfMessages.toString()
    }

    fun resetChatBadgeMessages() {
        tv_number_of_messages_chat_order_process_final.visibility = View.GONE
        tv_number_of_messages_chat_order_process_final.text = "0"
    }

    private fun setUi(Status: Int = orderStatus) {
        when (Status) {
            1 -> {

            }
            2 -> {
                showIssueInvoiceBtn()
            }
            3 -> {

            }
            4 -> {
                showIssueInvoiceBtn()
                if (isDeliveredToCustomer) {
                    includeOrderPayWalletStatus_final.visibility = View.GONE
                    tvClientConfirmOrder_final.visibility = View.VISIBLE
                    cv_info_process_order_final.visibility = View.GONE
                } else if (isPaid) {
                    when (orderPaymentType) {
                        PaymentType.NWallet -> includeOrderPayWalletStatus_final.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
                        else -> includeOrderPayWalletStatus_final.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
                    }

                    includeOrderPayWalletStatus_final.visibility = View.VISIBLE
                    cv_info_process_order_final.visibility = View.GONE
                }



            }

            5,6 -> {
                finishOrder()
                mListener?.onOrderDetailsFragmentInteractRate(response.order.id, response.order.buyerInfo.id, response.order.buyerInfo.fullName, response.order.buyerInfo.profilePictureUrl)
                mListener?.onOrderDetailsFragmentInteract()


            }

        }
        if (response.order?.deliveryFeeAfterDiscount != response.order?.deliveryFee)
            tv_order_cost_driver_process_final.text = (response.order?.deliveryFee).toString().plus(" ").plus(getString(R.string.sar))
        else
            tv_order_cost_driver_process_final.text = response.order?.deliveryFeeAfterDiscount.toString().plus(" ").plus(getString(R.string.sar))

        (response.order.price.toDouble()
                ?: 0.0) + response.order.deliveryFee.toDouble() + response.order.extraFee + response.order.extraStoreFee

        tvLocationName_final.text = response.order.pickupLocationDetails
        tv_order_number_order_process_final.text = "${getString(R.string.order_number)} ${response.orderNumber}"
        tv_driver_name_process_order_final.text = response.order.buyerInfo.fullName

        moveToNextStep(Status)
    }

    private fun invokeSocket(Status: Int = orderStatus) {
        when (Status) {
            1 -> {
            }
            2 -> {

            }
            3 -> {
                if (needInvoice())
                    return
            }
            4 -> {
                if (!isDeliveredToCustomer) {
                    if (!isCash || isPaid) {
                        OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                        return
                    }
                }
                if (!isDriverInRange(currentLatLng!!.latitude,
                                currentLatLng!!.longitude, response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)) {
                    doToast(requireActivity(), getString(R.string.change_status_customer))
                    return
                }
            }
        }

        updateOrderStateSocket()

    }

    private fun initUiBasedOnOrderType() {
//        btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[0].toString()

        when (response.order.orderType) {
            OrderType.SERVE.toString() -> {
                setStepsColors(R.color.dark_pink)
                selectColorsBasedOnOrderType(R.drawable.order_process_dark_pink_header, R.drawable.cornered_darkpink)
            }
            OrderType.PACKAGE.toString() -> {
                selectColorsBasedOnOrderType(R.drawable.order_process_international_orange_header, R.drawable.cornered__international_yellow)
                setStepsColors(R.color.international_orange)
            }
            OrderType.SEARCH.toString() -> {
                selectColorsBasedOnOrderType(R.drawable.order_process_selective_yellow_header, R.drawable.cornered_selective_yellow)
                setSpecialOrderStepsColors(R.color.selective_yellow)
                setIssueInvoiceVisibility(OrderType.SEARCH.toString())
            }
            OrderType.GROCERY.toString() -> {
                setOrderReadyVisibility(OrderType.GROCERY.toString())
                selectColorsBasedOnOrderType(R.drawable.order_process_grocery_header, R.drawable.cornered_gorcery)
                setStepsColors(R.color.dark_slate_blue)
            }
            OrderType.PHARMACY.toString() -> {
                setOrderReadyVisibility(OrderType.GROCERY.toString())
                selectColorsBasedOnOrderType(R.drawable.order_process_pharmacy_header, R.drawable.cornered_pharmacy)
                setStepsColors(R.color.mountain_meadow)
            }
            OrderType.MERCHANT.toString() -> {
                setOrderReadyVisibility(OrderType.MERCHANT.toString())
                setStepsColors(R.color.brightMaroon)
                selectColorsBasedOnOrderType(R.drawable.order_process_merchant_header, R.drawable.cornered_merchant)
                tvStoreReceivableOrderReady.text = if (response.order.storeReceivables > 0) response.order.storeReceivables.toString() else "0"
                FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
            }
        }


    }

    private fun setOrderReadyVisibility(orderType: String) {
        when (orderType) {
            OrderType.GROCERY.toString() -> {
                cv_info_process_order_final.visibility = View.VISIBLE
                tv_info_process_order_final.text = getString(R.string.order_from_nearest_gorcery)
            }
            OrderType.PHARMACY.toString() -> {
                cv_info_process_order_final.visibility = View.VISIBLE
                tv_info_process_order_final.text = getString(R.string.order_from_nearest_pharmacy)
            }
            OrderType.MERCHANT.toString() -> includeOrderReady_final.visibility = View.VISIBLE

        }

    }

    fun setIssueInvoiceVisibility(orderType: String) {
        when (orderType) {
            OrderType.SEARCH.toString() -> ibIssueInvoice_final.visibility = View.INVISIBLE
        }
    }

    fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
        orderItemsContainer_final.background = ContextCompat.getDrawable(requireActivity(), containerBgColor)
        btnOrderDetails_final.background = ContextCompat.getDrawable(requireActivity(), btnBgColor)
    }

    private fun setStepsColors(@ColorRes colorId: Int) {
        step_view_order_process_final.state
                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .commit()
    }

    private fun setSpecialOrderStepsColors(@ColorRes colorId: Int) {
        step_view_order_process_final.state
                .stepsNumber(2)
                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
                .commit()
    }

    private fun moveToNextStep(status: Int) {
        if (status in 2..4)
            step_view_order_process_final.go(status - 2, true)
        if (status == 5) {
            step_view_order_process_final.go(4, true)
            step_view_order_process_final.done(true)

        }
        if (status == 5) return
        when (response.order.orderType) {
            OrderType.SERVE.toString() -> {
                tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[status].toString()
                btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[status].toString()

            }
            OrderType.SEARCH.toString() -> {
                tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[status - 2].toString()
                btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[status - 2].toString()

            }
            else -> {
                tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[status - 3].toString()
                btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[status - 3].toString()
            }
        }

    }


    private fun finishOrder() {
        try {
            if (activity != null)
                (activity as MainActivity).setFloatingButtonVisibility(false)
            MainActivity.isOrderFinished = true
            btnChangeStatus_final.isEnabled = false
            FastSave.getInstance().deleteValue(ORDER_ID)
            FastSave.getInstance().deleteValue(CLIENT_DATA)
            FastSave.getInstance().deleteValue(DELIVERY_FEE)
            FastSave.getInstance().deleteValue(IS_ISSUE_INVOICED)
            if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, "")))
                multipleInvoices.remove(FastSave.getInstance().getString(ORDER_ID, ""))
            FastSave.getInstance().deleteValue(ORDER_NUMBER)
        } catch (e: TypeCastException) {
            e.printStackTrace()
        }

    }

    fun addMarkersOnMapAndAnimate() {
        when (orderStatus) {
            1, 2 -> {
                addCourierMarker()
                addStoreMarker()
            }
            else -> {
                addCourierMarker()
                addUserMarker()
            }
        }

        animateToAvailableMarkers()
    }

    private fun animateToAvailableMarkers() {
        val builder = LatLngBounds.Builder()
        when (orderStatus) {
            1, 2 -> {
                if (!isLatLngEmptyOrNull(currentLatLng))
                    builder.include(currentLatLng)
                if (!isLatLngEmptyOrNull(LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)))
                    builder.include(LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude))
            }
            else -> {
                if (!isLatLngEmptyOrNull(currentLatLng))
                    builder.include(currentLatLng)
                if (!isLatLngEmptyOrNull(LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)))
                    builder.include(LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude))
            }
        }

        mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150))

    }

    private fun addCourierMarker() {
        if (!isLatLngEmptyOrNull(currentLatLng))
            mMap.addMarker(
                    MarkerOptions()
                            .position(currentLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))

            )
    }

    private fun addUserMarker(userLatLng: LatLng? = LatLng(response.order.dropOffLocation.latitude, response.order.dropOffLocation.longitude)) {
        if (!isLatLngEmptyOrNull(userLatLng))
            mMap.addMarker(
                    MarkerOptions()
                            .position(userLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))

            )
    }

    private fun addStoreMarker(storeLatLng: LatLng? = LatLng(response.order.pickupLocation.latitude, response.order.pickupLocation.longitude)) {
        if (!isLatLngEmptyOrNull(storeLatLng))
            mMap.addMarker(
                    MarkerOptions()
                            .position(storeLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_store_new))

            )
    }

    private fun goBack() {
        (activity as MainActivity).navController!!.popBackStack()
        (activity as MainActivity).navController!!.navigate(R.id.mainFragment, Bundle().apply {
            putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
        })
    }

    private fun getPassedArgs() {
        if (arguments?.getSerializable(LOCATION) != null) {
            response = arguments?.getSerializable(LOCATION) as Response
        }

    }

    private fun updateOrderStateSocket() {
        // todo listen to location updated in MainActivity


        val updateOrderStatusModel = UpdateOrderStatusModel()
        updateOrderStatusModel.orderId = response.order?.id
        updateOrderStatusModel.status = response.order.orderStatus +1
        Log.d("TestInvoke", "id " + response.order?.id + " status " + response.order.orderStatus)
        model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
    }

    private fun needInvoice(orderType: String = response.order.orderType): Boolean {
        if (orderStatus < 4) return false
        when (orderType) {
            OrderType.NORMAL.toString(), OrderType.GROCERY.toString(), OrderType.PHARMACY.toString(), OrderType.PACKAGE.toString() -> {
                // todo check if invoice is needed and already issued or not and do toast
                if (getInvoiceOfCurrentOrder())
                    return false

                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                return true
            }
            else -> return false
        }

    }


    private fun updateDriverLocation() {
        SignalRService.instance?.sendMessage(UPDATE_DRIVER_LOCATION,
                SendDriverLocationModel().apply {
                    location = Location().apply {
                        latitude = easyWayLocation.latitude
                        longitude = easyWayLocation.longitude
                    }
                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
                })
    }

    private fun cancelOrder() {
        CancelOrderDialog().showDialog(requireActivity(), object : CancelOrderDialog.ConfirmOrderCanclationListener {

            override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                if (isAdded) {
                    val cancelOrder = CancelOrderModel()
                    if (response.order.id != null)
                        cancelOrder.orderId = response.order.id
                    else
                        cancelOrder.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                    if (!extra.isNullOrEmpty()) {
                        cancelOrder.CancellationReasonDesc = extra
                    }
                    cancelOrder.cancellationReasonId = "" + reason.id

                    model.sendCancelReason(cancelOrder)
                    finishOrder()
                }
            }
        }, response.order.orderType.toInt(), response.order.orderStatus)

    }

    override fun onPause() {
        easyWayLocation.endUpdates()
        resetChatBadgeMessages()
        super.onPause()
    }

    override fun onClick(v: View?) {
        when (v) {
            ivInfo -> ClientWalletInfoDialog(requireContext()).showDialog()
            btnChangeStatus_final -> {
                val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
                changeDriverStatusCustomDialog.showDialog(requireActivity(), object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                    override fun changeStatus(id: Int) {
                        invokeSocket()

                    }

                    override fun onUpdateOrderCanceled() {
                    }

                })

            }
            tvLocationName_final, btnOrderDetails_final -> handleVisibilityRelatedToSlider()
            ivFloatingButton_final -> handleSlider()
            tvCancelOrder_final -> {
                if (ivIssueInvoice_final.visibility == View.GONE) {
                    cancelOrder()
                } else {
                    if (!needInvoice())
                        startActivity(Intent(activity, OrderDetailsActivity::class.java)
                                .putExtra(ORDER_ID, response.order.id))
                }
            }
            btn_cancel_order_order_process_final -> {
                if (ivIssueInvoice_final.visibility == View.GONE) {
                    cancelOrder()
                }
            }

            btn_detect_location_final -> detectLocation()
            tvComplain_final, btn_complain_final -> {
                try {
                    mListener?.onOrderDetailsFragmentInteract(response.order.orderNumber, response.order.id, response.order.orderType.toInt())
                } catch (ex: KotlinNullPointerException) {
                    Sentry.captureException(ex)
                }
            }
            ivIssueInvoice_final, ibIssueInvoice_final -> {
                if (!needInvoice())
                    startActivity(Intent(activity, OrderDetailsActivity::class.java)
                            .putExtra(ORDER_ID, response.order.id))
            }
            iv_search_driver_loading_final -> {
                if (response.order.buyerInfo != null && response.order != null)
                    showDialogCall(response.order.buyerInfo)

            }

            ib_chat_driver_order_process_final -> navigateToChat()
            ib_call_driver_order_process_final -> makeCall(this.requireActivity(), "" + response.order.buyerInfo.phoneNumber)
            linearClientGoogleMap_final -> loadNavigation(response?.order?.pickupLocation!!.latitude, response?.order?.pickupLocation!!.longitude
                    , response?.order?.dropOffLocation!!.latitude, response?.order.dropOffLocation.longitude)

            linearStoreGoogleMap_final ->
                loadNavigation(oldLocationLat, oldLocationLong, response?.order?.pickupLocation!!.latitude, response?.order.pickupLocation.longitude)
            tvGoogleMap_final -> {
                when (orderStatus) {
                    1 -> loadNavigation(oldLocationLat, oldLocationLong, response?.order?.pickupLocation!!.latitude, response?.order?.pickupLocation!!.longitude)
                    else -> loadNavigation(response?.order?.pickupLocation!!.latitude, response?.order?.pickupLocation!!.longitude
                            , response?.order?.dropOffLocation!!.latitude, response?.order.dropOffLocation.longitude)
                }
            }

        }
    }

    private fun handleSlider() {
        when (cancelOrderContainer_final.visibility) {
            View.GONE -> slideViewDownWithAlpha(cancelOrderContainer_final)
            else -> slideViewUpWithAlpha(cancelOrderContainer_final)
        }
    }

    private fun loadNavigation(pickupLat: Double?, pickupLong: Double?, dropOffLat: Double?, dropOffLng: Double?) {
        if (!NetworkingUtils.isNetworkConnected) {
            Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
            return
        }

        try {
            loadNavigationView("" + pickupLat,
                    "" + pickupLong,
                    "" + dropOffLat,
                    "" + dropOffLng
                    , requireActivity())
        } catch (e: Exception) {
            Sentry.captureException(e)
        }

    }

    private fun navigateToChat() {
        if (NetworkingUtils.isNetworkConnected) {
            val bundle: Bundle? = bundleOf(ARG_COURIER to response)
            Navigation.findNavController(rootView).navigate(R.id.chatFragment, bundle, NavOptions.Builder().build())
        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        try {
            mListener = activity as OnOrderDetailsFragmentInteract
        } catch (ex: java.lang.Exception) {
            Sentry.captureException(ex)
        }
    }

    private fun observeFCMOrderCancelledBySystem() {
        sharedViewModel.orderCancelledBySystemLiveData.value = false
        sharedViewModel.orderCancelledBySystemLiveData.observe(requireActivity(), Observer {
            if (isAdded && !isRemoving && it != null && it) {
                Log.d(TAG, "FCM order cancelled by system")
                doToast(requireContext(), getString(R.string.order_canceled_by_support))
                sharedViewModel.orderCancelledBySystemLiveData.removeObservers(requireActivity())
                finishOrder()
                mListener?.onOrderDetailsFragmentInteract()
            }
        })
    }

    private fun detectLocation() {
        // TODO implement detect location from merchant and add markers if not added -> test
    }

    private fun showDialogCall(user: User) {
        val callDialog = InfoDialog(this)
        callDialog.user = user
        callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
            override fun onDialogDismissed() {
            }

            override fun onDialogConfirmed(phoneNumber: String) {
                makeCall(requireActivity(), phoneNumber)
            }
        })
    }

    private fun getInvoiceOfCurrentOrder(): Boolean {
        if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, ""))) {
            return multipleInvoices.getValue(FastSave.getInstance().getString(ORDER_ID, ""))
        }
        return false
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response?.order?.orderNumber)
        getOrderDetails()
        checkLocationAndBeginUpdates()

    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CODE_LOCATION_PERMISSON ->
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)
                    easyWayLocation.beginUpdates()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            EasyWayLocation.LOCATION_SETTING_REQUEST_CODE ->
                easyWayLocation.onActivityResult(resultCode);
        }
    }

    private fun checkLocationAndBeginUpdates() {
        if (!PermissionsUtils.hasLocationPermissions(requireActivity())) {
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_CODE_LOCATION_PERMISSON)
        } else
            easyWayLocation.beginUpdates()
    }

    private fun showIssueInvoiceBtn() {
        ivIssueInvoice_final.visibility = View.VISIBLE
        btn_cancel_order_order_process_final.setOnClickListener(null)
        tvCancelOrder_final.text = getString(R.string.issuing_an_invoice)
    }

    private fun handleVisibilityRelatedToSlider() {
        if (isExpanded) {
            rvDetails_final.visibility = View.GONE
            if (response.order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                setOrderDetailsVisibility(false)
            }
            isExpanded = false
        } else {
            rvDetails_final.visibility = View.VISIBLE
            if (response.order.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                setOrderDetailsVisibility(true)
            }
            isExpanded = true
        }
    }

    private fun setOrderDetailsVisibility(isVisible: Boolean) {
        rvDetails_final.background = ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
        if (isVisible) {
            extraStoreContainer_final.visibility = View.VISIBLE
            rvExtraStoreItems_final.visibility = View.VISIBLE
            tvProductsDummy_final.visibility = View.VISIBLE
        } else {
            extraStoreContainer_final.visibility = View.GONE
            rvExtraStoreItems_final.visibility = View.GONE
            tvProductsDummy_final.visibility = View.GONE
        }
    }

    override fun onInfoWindowClick(marker: Marker?) {
        when (marker?.tag) {
            PICKUP_LOCATION_MARKER ->
                loadNavigation(currentLatLng?.latitude, currentLatLng?.longitude, response?.order?.pickupLocation!!.latitude, response?.order.pickupLocation.longitude)

            DROP_OFF_LOCATION_MARKER ->
                loadNavigation(oldLocationLat, oldLocationLong, response?.order?.dropOffLocation!!.latitude, response?.order.dropOffLocation.longitude)


        }
    }

    interface OnOrderDetailsFragmentInteract {
        fun onOrderDetailsFragmentInteract()
        fun onOrderDetailsFragmentInteract(userData: Response)
        fun onOrderDetailsFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
        fun onOrderDetailsFragmentInteractRate(orderId: String, userId: String, userName: String, userProfileImage: String)
    }
}
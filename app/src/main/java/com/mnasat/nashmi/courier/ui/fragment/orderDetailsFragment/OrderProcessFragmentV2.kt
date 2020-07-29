package com.mnasat.nashmi.courier.ui.fragment.orderDetailsFragment

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.NavOptions
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.newDriverStateResponse.BuyerInfo
import com.mnasat.nashmi.courier.model.newDriverStateResponse.Response
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.SocketViewModel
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
import dmax.dialog.SpotsDialog
//import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.fragment_order_details.*
import kotlinx.android.synthetic.main.layout_order_is_ready.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*

const val CURRENT_LOCATION_MARKER = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3

class OrderDetails : BaseFragment(), OnMapReadyCallback, View.OnClickListener, GoogleMap.OnInfoWindowClickListener, SignalRService.SocketInterface {
    private lateinit var nashmiMarker: Marker

    //views
    lateinit var rootView: View
    private lateinit var mMap: GoogleMap

    private var response: Response? = Response()

    private var orderStatus: Int? = 0

    private var isExpanded: Boolean? = false
    private var pleaseWaitDialog: AlertDialog? = null

    //payment vars
    private var isDeliveredToCustomer: Boolean? = false
    private var userConfirmed: Boolean? = false
    private var orderPaymentType: Int? = -1
    private var isPaid: Boolean? = false

    // order items vars
    private var orderItems: java.util.ArrayList<com.mnasat.nashmi.courier.model.newDriverStateResponse.Item?>? = ArrayList()
    private var extraStoresItems: java.util.ArrayList<com.mnasat.nashmi.courier.model.newDriverStateResponse.Item?>? = ArrayList()

    private var mListener: OnOrderDetailsFragmentInteract? = null


    lateinit var changeDriverStatusCustomDialog: ChangeDriverStatusCustomDialog

    //location vars
    private var myLatLng: LatLng? = null

    //viewModels
    val model by viewModels<OrderProcessViewModel>()
    val socketViewModel by viewModels<SocketViewModel>()

    val mainActivityViewModel by viewModels<MainActivityViewModel>()
    val sharedViewModel by activityViewModels<SharedViewModel>()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SignalRService.instance?.setListener(this)
        socketViewModel.listenSocketMethods()
        getCurrentLatLng(requireActivity())
        getPassedArgs()
        getOrderDetails()
        // todo subscribe socket error
    }

    private fun getPassedArgs() {
        response?.order?.id = try {
            arguments?.getString(ORDER_ID)
        } catch (e: Exception) {
            ""
        }
    }

    @SuppressLint("InflateParams")
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_order_details, null)
        observeOrderDetails()
        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment!!.getMapAsync(this)
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        if (!this::rootView.isInitialized)
            return
        backPressedDispatcher()
        observeSocketResponses()
        observeFCMOrderCancelledBySystem()
        getCurrentLocation()
        assignOnClicks()
        initPleaseWaitDialog()
    }

    private fun initPleaseWaitDialog() {
        if (pleaseWaitDialog == null)
            pleaseWaitDialog = SpotsDialog.Builder().setCancelable(false).setTheme(R.style.CustomSpotDialog).setContext(requireContext()).build()
    }

    private fun backPressedDispatcher() {
        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            goBack()
        })
    }

    private fun getOrderDetails() {
        mainActivityViewModel.getNewDriverState(response?.order?.id
                ?: FastSave.getInstance().getString(ORDER_ID, ""))
    }

    private fun getCurrentLocation() {
        FusedLocationUtils(requireActivity()).requestLocationUpdates()?.observe(viewLifecycleOwner, Observer {
            Log.d("TEstingUpdateLocation ", "lat " + it.latitude + " lng " + it.longitude)
            myLatLng = LatLng(it.latitude, it.longitude)

            if (!this::nashmiMarker.isInitialized)
                addCourierMarker()
            else
                updateDriverMarker()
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

        mMap.setOnMapLoadedCallback {
            updateDriverLocation()
            addMarkersOnMapAndAnimate()
        }

    }

    private fun observeOrderDetails() {
        mainActivityViewModel.newDriverStateLiveData.observe(viewLifecycleOwner, Observer {
            requireActivity().runOnUiThread {
                if (pleaseWaitDialog?.isShowing!!)
                    pleaseWaitDialog?.dismiss()
            }

            if (it?.order == null) {
                orderReassignedToAnotherDriver()
                return@Observer
            }

            assignOrderVars(it)

            setUi()

            addMarkersOnMapAndAnimate()

        })

        mainActivityViewModel.newDriverStateError.observe(viewLifecycleOwner, Observer {
           requireActivity().runOnUiThread {
               if (pleaseWaitDialog?.isShowing!!)
                   pleaseWaitDialog?.dismiss()
           }
            doToast(requireContext(), it!!)
        })
    }

    private fun assignOrderVars(it: Response?) {
//        FastSave.getInstance().saveString(ORDER_ID, response?.order?.id)
        FastSave.getInstance().saveObject(CLIENT_DATA, response)
        orderStatus = it?.order?.orderStatus
        response = it
        isPaid = it?.order?.isPaid
        isDeliveredToCustomer = it?.order?.isDelivered
        orderPaymentType = it?.order?.paymentType

    }

    private fun initOrderItems() {
        if (response?.order?.items.isNullOrEmpty())
            return
        orderItems?.clear()
        extraStoresItems?.clear()
        for (i in 0 until response?.order?.items?.size!!) {
            if (response?.order?.items?.get(i)?.isExtra!!)
                extraStoresItems?.add(response?.order?.items?.get(i))
            else
                orderItems?.add(response?.order?.items?.get(i))
        }
        initOrderDetailsList()
        initExtraStoreOrderDetailsList()

    }

    private fun initOrderDetailsList() {

        rvDetails_final?.layoutManager = LinearLayoutManager(context)
        rvDetails_final?.setHasFixedSize(false)

        val orderDetailsAdapter: OrderDetailsAdapter? = OrderDetailsAdapter(mapItems(orderItems) as java.util.ArrayList<Item>, requireActivity(), object : OrderDetailsAdapter.OnItemClickListener {
            override fun onOrderDetailsItemClick(pos: Int) {
            }
        }, orderType = response?.order?.orderType?.toInt()!!)
        rvDetails_final?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList() {

        rvExtraStoreItems_final?.layoutManager = LinearLayoutManager(context)
        rvExtraStoreItems_final?.setHasFixedSize(false)

        val extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = OrderDetailsAdapter(mapItems(extraStoresItems!!) as java.util.ArrayList<Item>, requireContext(), object : OrderDetailsAdapter.OnItemClickListener {
            override fun onOrderDetailsItemClick(pos: Int) {
            }
        }, orderType = response?.order?.orderType!!.toInt())
        rvExtraStoreItems_final?.adapter = extraStoreOrderDetailsAdapter
    }

    private fun orderReassignedToAnotherDriver() {
        doToast(requireActivity(), getString(R.string.order_assigned_to_another_driver))
        FastSave.getInstance().deleteValue(ORDER_ID)
        mListener?.onOrderDetailsFragmentInteract()
    }

    private fun observeSocketResponses() {
        socketViewModel.socketErrorLiveData.observe(viewLifecycleOwner, Observer {
            if (it != null && it == DISALLOWED_OPERATION) {
                doToast(requireActivity(), getString(R.string.operation_not_allowed))
                finishOrder()
                mListener?.onOrderDetailsFragmentInteract()
                goBack()
            }
        })
        socketViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            if (it.isNullOrEmpty())
                return@Observer
            if (response?.order?.id == it) {
                finishOrder()
                goBack()
            }
        })

        socketViewModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                goBack()
            }
        })
        socketViewModel.orderStatusResponse.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            try {
                if (Parser.getOrderId(it) == FastSave.getInstance().getString(ORDER_ID, "")) {
                    orderStatus = Parser.getOrderStatusFromJson(it)
                    if (orderStatus == 6) {
                        finishOrder()
                        mListener?.onOrderDetailsFragmentInteractRate(response?.order?.id, response?.order?.buyerInfo?.id, response?.order?.buyerInfo?.fullName, response?.order?.buyerInfo?.profilePictureUrl)
                        mListener?.onOrderDetailsFragmentInteract()
                        return@Observer
                    }
                    getOrderDetails()
                }
            } catch (ex: Exception) {
//                Sentry.captureException(ex)
            }
        })
        socketViewModel.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
            if (response?.order?.id.isNullOrEmpty() || it.isNullOrEmpty()) return@Observer
            if (response?.order?.id == it) {
                incrementChatBadge()
            }

        })
        socketViewModel.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
            if (it) {
                finishOrder()
                mListener?.onOrderDetailsFragmentInteract()
                goBack()

            }

        })
        socketViewModel.userOrderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
            if (it) {
                isDeliveredToCustomer = true
                getOrderDetails()
            }

        })
        socketViewModel.userOrderPaymentTypeUpdated.observe(viewLifecycleOwner, Observer {
            if (it == null) return@Observer
            try {
                if (Parser.getOrderId(it) == response?.order?.id) {
                    orderPaymentType = Parser.getPaymentType(it)

                }
            } catch (ex: Exception) {
//                Sentry.captureException(ex)
            }

        })
        socketViewModel.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            if (it) {
                isPaid = true
                ClientWalletInfoDialog(requireContext()).showDialog()
                setUi()
            }

        })
    }

    private fun incrementChatBadge() {
        tv_number_of_messages_chat_order_process_final.visibility = View.VISIBLE
        val numberOfMessages = tv_number_of_messages_chat_order_process_final.text.toString().toInt() + 1
        tv_number_of_messages_chat_order_process_final.text = numberOfMessages.toString()
    }

    private fun resetChatBadgeMessages() {
        tv_number_of_messages_chat_order_process_final.visibility = View.GONE
        tv_number_of_messages_chat_order_process_final.text = "0"
    }

    private fun setUi() {
        when (orderStatus) {
            1 -> {

            }
            2 -> {
            }
            3 -> {
            }
            4 -> {
                showIssueInvoiceBtn()

            }

            5 -> {
                showIssueInvoiceBtn()



                checkPayment()


            }
            6 -> {
                //todo order grocery finishes at 5
                finishOrder()
                mListener?.onOrderDetailsFragmentInteractRate(response?.order?.id, response?.order?.buyerInfo?.id, response?.order?.buyerInfo?.fullName, response?.order?.buyerInfo?.profilePictureUrl)
                mListener?.onOrderDetailsFragmentInteract()


            }

        }
        initUiBasedOnOrderType()

        initOrderItems()

        assignViews()

        moveToNextStep()
    }

    private fun checkPayment(): Boolean {
        if (isPaid != true) {
            if (orderPaymentType != PaymentType.Cash) {
                doToast(requireContext(), getString(R.string.ask_customer_to_pay))
                return false
            }
        }
        return true
    }

    private fun showClientPaid() {
        when (orderPaymentType) {
            PaymentType.NWallet -> includeOrderPayWalletStatus_final.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
            PaymentType.Online -> includeOrderPayWalletStatus_final.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
        }
        includeOrderPayWalletStatus_final.visibility = View.VISIBLE
        cv_info_process_order_final.visibility = View.GONE
    }

    private fun showClientConfirmed() {
        includeOrderPayWalletStatus_final.visibility = View.GONE
        tvClientConfirmOrder_final.visibility = View.VISIBLE
        cv_info_process_order_final.visibility = View.GONE
    }

    @SuppressLint("SetTextI18n")
    private fun assignViews() {
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response?.order?.orderNumber)
        tv_order_cost_driver_process_final.text = response?.order?.finalTotal.toString().plus(" ").plus(getString(R.string.sar))

        (response?.order?.price
                ?: 0.0) + (response?.order?.deliveryFee ?: 0.0) + (response?.order?.extraFee
                ?: 0.0) + (response?.order?.extraStoreFee ?: 0.0)

        tvLocationName_final.text = response?.order?.pickupLocationDetails
        tv_order_number_order_process_final.text = "${getString(R.string.order_number)} ${response?.order?.orderNumber}"
        tv_driver_name_process_order_final.text = response?.order?.buyerInfo?.fullName

        if (!response?.order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext()).load(identityURL.plus(response?.order?.buyerInfo?.profilePictureUrl)).into(iv_search_driver_loading_final)

        if (isPaid == true && orderPaymentType != PaymentType.Cash)
            showClientPaid()

        if (isDeliveredToCustomer == true)
            showClientConfirmed()
    }

    private fun invokeSocket(Status: Int? = orderStatus) {
        when (Status) {
            1 -> {
            }
            2 -> {

            }
            3 -> {

            }
            4 -> {
                if (needInvoice())
                    return
            }
            5 -> {
                if (!checkPayment())
                    return
                if (isDeliveredToCustomer != true && orderPaymentType != PaymentType.Cash) {
                    OrderAlertConfirmOrderDialog(requireContext()).showDialog(object : OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                        override fun onDialogConfirmed() {
                            invokeShowUserConfirmed()
                        }

                    })

                    return
                }

                if (isLatLngEmptyOrNull(LatLng(response?.order?.dropOffLocation?.latitude
                                ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0))
                        || isLatLngEmptyOrNull(LatLng(response?.order?.dropOffLocation?.latitude
                                ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0))
                        || isLatLngEmptyOrNull(myLatLng))
                    return
                if (!isDriverInRange(myLatLng?.latitude,
                                myLatLng?.longitude, response?.order?.dropOffLocation?.latitude, response?.order?.dropOffLocation?.longitude)) {
                    doToast(requireActivity(), getString(R.string.change_status_customer))
                    return
                }
            }


        }

        updateOrderStateSocket()

    }

    private fun initUiBasedOnOrderType() {
        when (response?.order?.orderType) {
            OrderType.SERVE -> {
                setStepsColors(R.color.dark_pink)
                selectColorsBasedOnOrderType(R.drawable.order_process_dark_pink_header, R.drawable.cornered_darkpink)
            }
            OrderType.PACKAGE -> {
                selectColorsBasedOnOrderType(R.drawable.order_process_international_orange_header, R.drawable.cornered__international_yellow)
                setStepsColors(R.color.international_orange)
            }
            OrderType.SEARCH -> {
                selectColorsBasedOnOrderType(R.drawable.order_process_selective_yellow_header, R.drawable.cornered_selective_yellow)
                setStepsColors(R.color.selective_yellow)
                step_view_order_process_final.state.stepsNumber(2).commit()
                ibIssueInvoice_final.visibility = View.INVISIBLE
            }
            OrderType.GROCERY -> {
                cv_info_process_order_final.visibility = View.VISIBLE
                tv_info_process_order_final.text = getString(R.string.order_from_nearest_gorcery)
                selectColorsBasedOnOrderType(R.drawable.order_process_grocery_header, R.drawable.cornered_gorcery)
                setStepsColors(R.color.dark_slate_blue)
            }
            OrderType.PHARMACY -> {
                cv_info_process_order_final.visibility = View.VISIBLE
                tv_info_process_order_final.text = getString(R.string.order_from_nearest_pharmacy)
                selectColorsBasedOnOrderType(R.drawable.order_process_pharmacy_header, R.drawable.cornered_pharmacy)
                setStepsColors(R.color.mountain_meadow)
            }
            OrderType.MERCHANT -> {
                includeOrderReady_final.visibility = View.VISIBLE
                setStepsColors(R.color.brightMaroon)
                selectColorsBasedOnOrderType(R.drawable.order_process_merchant_header, R.drawable.cornered_merchant)
                tvStoreReceivableOrderReady.text = if ((response?.order?.storeReceivables
                                ?: 0.0) > 0.0) response?.order?.storeReceivables?.toString() else "0"
                FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
            }
        }


    }


    private fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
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

    private fun moveToNextStep() {
        if (orderStatus in 2..4)
            step_view_order_process_final.go(orderStatus!! - 2, true)
        if (orderStatus == 5) {
            step_view_order_process_final.go(3, true)
        }
        setButtonAndContainerSteps()
    }

    private fun setButtonAndContainerSteps() {
        try {
            when (response?.order?.orderType) {
                OrderType.SERVE -> {
                    tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[orderStatus!! - 2].toString()
                    btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[orderStatus!! - 2].toString()

                }
                OrderType.SEARCH -> {
                    tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[orderStatus!! - 2].toString()
                    btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[orderStatus!! - 2].toString()

                }
                else -> {
                    tv_on_way_to_client_final.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[orderStatus!! - 3].toString()
                    btnChangeStatus_final.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[orderStatus!! - 3].toString()
                }
            }

        } catch (e: Exception) {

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
            FastSave.getInstance().deleteValue(ORDER_NUMBER)
        } catch (e: TypeCastException) {
            e.printStackTrace()
        }

    }

    private fun addMarkersOnMapAndAnimate() {
        if (context == null)
            return
        if (!isAdded)
            return
        if (this@OrderDetails.isDetached)
            return
        if (!this::mMap.isInitialized)
            return
        if (response?.order == null)
            return
        try {

            addStoreMarker()
            addUserMarker()
            animateToAvailableMarkers()
        } catch (e: Exception) {
        }
    }

    override fun onDetach() {
        super.onDetach()
    }

    private fun animateToAvailableMarkers() {
        val builder = LatLngBounds.Builder()

        if (!isLatLngEmptyOrNull(myLatLng))
            builder.include(myLatLng)
        if (!isLatLngEmptyOrNull(LatLng(response?.order?.pickupLocation?.latitude
                        ?: 0.0, response?.order?.pickupLocation?.longitude ?: 0.0)))
            builder.include(LatLng(response?.order?.pickupLocation?.latitude
                    ?: 0.0, response?.order?.pickupLocation?.longitude ?: 0.0))


        if (!isLatLngEmptyOrNull(LatLng(response?.order?.dropOffLocation?.latitude
                        ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0)))
            builder.include(LatLng(response?.order?.dropOffLocation?.latitude
                    ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0))



        if (!isLatLngEmptyOrNull(LatLng(response?.order?.dropOffLocation?.latitude
                        ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0))
                || !isLatLngEmptyOrNull(LatLng(response?.order?.dropOffLocation?.latitude
                        ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0))
                || !isLatLngEmptyOrNull(myLatLng))
            mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 150))

    }

    private fun updateDriverMarker() {
        nashmiMarker.isVisible = false
        nashmiMarker.position = myLatLng
        nashmiMarker.isVisible = true
    }

    private fun addCourierMarker() {
        if (!this::mMap.isInitialized)
            return
        if (!isLatLngEmptyOrNull(myLatLng)) {

            val latLng = LatLng(myLatLng?.latitude!!, myLatLng?.longitude!!)
            val markerOptions = MarkerOptions().position(latLng)
            markerOptions.title(getString(R.string.you))
            markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))
            nashmiMarker = mMap.addMarker(markerOptions)
//            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
            nashmiMarker.isVisible = true
        }
    }

    private fun addUserMarker(userLatLng: LatLng? = LatLng(response?.order?.dropOffLocation?.latitude
            ?: 0.0, response?.order?.dropOffLocation?.longitude ?: 0.0)) {
        if (response?.order == null)
            return

        if (!isLatLngEmptyOrNull(userLatLng))
            mMap.addMarker(
                    MarkerOptions()
                            .title(getString(R.string.drop_off))
                            .position(userLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))

            )
    }

    private fun addStoreMarker(storeLatLng: LatLng? = LatLng(response?.order?.pickupLocation?.latitude
            ?: 0.0, response?.order?.pickupLocation?.longitude ?: 0.0)) {
        if (!isLatLngEmptyOrNull(storeLatLng))
            mMap.addMarker(
                    MarkerOptions()
                            .title(getString(R.string.pick_up))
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

    private fun updateOrderStateSocket() {
        // todo listen to location updated in MainActivity

        val updateOrderStatusModel = UpdateOrderStatusModel()
        updateOrderStatusModel.orderId = response?.order?.id
        updateOrderStatusModel.status = response?.order?.orderStatus!! + 1
        Log.d("TestInvoke", "id " + response?.order?.id + " status " + response?.order?.orderStatus)
        model.invokeUpdateOrderStatus("UpdateOrderStatus", updateOrderStatusModel)
    }

    private fun invokeShowUserConfirmed() {
        val showUserConfirmedModel = ShowUserConfirmedModel()
        showUserConfirmedModel.buyerId = response?.order?.buyerId
        showUserConfirmedModel.orderId = response?.order?.id
        model.socketInvoke("ShowUserConfirmed", showUserConfirmedModel)

    }

    private fun needInvoice(): Boolean {
        if (response?.order?.orderStatus!! < 3) {
            doToast(requireActivity(), getString(R.string.cant_issue_invoice))
            return false
        }

        when (response?.order?.orderType) {
            OrderType.NORMAL, OrderType.GROCERY, OrderType.PHARMACY -> {
                // todo check if invoice is needed and already issued or not and do toast
                if (response?.order?.price != -1.0)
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
                        latitude = myLatLng?.latitude
                        longitude = myLatLng?.longitude
                    }
                    orderId = response?.order?.id
                })
    }

    private fun cancelOrder() {
        CancelOrderDialog().showDialog(requireActivity(), object : CancelOrderDialog.ConfirmOrderCanclationListener {

            override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                if (isAdded) {
                    val cancelOrder = CancelOrderModel()
                    if (response?.order?.id != null)
                        cancelOrder.orderId = response?.order?.id

                    if (!extra.isNullOrEmpty()) {
                        cancelOrder.CancellationReasonDesc = extra
                    }
                    cancelOrder.cancellationReasonId = "" + reason.id

                    model.sendCancelReason(cancelOrder)
                    finishOrder()
                }
            }
        }, response?.order?.orderType, response?.order?.orderStatus)

    }

    override fun onPause() {
        resetChatBadgeMessages()
        try {
            if (changeDriverStatusCustomDialog.dialog != null) {
                if (changeDriverStatusCustomDialog.dialog?.isShowing!!)
                    changeDriverStatusCustomDialog.dialog?.dismiss()
            }
        } catch (e: Exception) {

        }
        changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

        super.onPause()
    }

    override fun onClick(v: View?) {
        when (v) {
            ivInfo -> ClientWalletInfoDialog(requireContext()).showDialog()
            btnChangeStatus_final -> {
                if (!this::changeDriverStatusCustomDialog.isInitialized)
                    changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()


                changeDriverStatusCustomDialog.showDialog(requireActivity(), object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                    override fun changeStatus(id: Int) {
                        invokeSocket()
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
                                .putExtra(ORDER_ID, response?.order?.id))
                }
            }
            btn_cancel_order_order_process_final -> {
                if (ivIssueInvoice_final.visibility == View.GONE) {
                    cancelOrder()
                }
            }

            btn_detect_location_final -> animateToAvailableMarkers()

            tvComplain_final, btn_complain_final -> {
                try {
                    mListener?.onOrderDetailsFragmentInteract(response?.order?.orderNumber, response?.order?.id, response?.order?.orderType?.toInt())
                } catch (ex: KotlinNullPointerException) {
//                    Sentry.captureException(ex)
                }
            }
            ivIssueInvoice_final, ibIssueInvoice_final -> {
                if (response?.order?.orderStatus!! < 4) {
                    doToast(requireActivity(), getString(R.string.cant_issue_invoice))
                    return
                }
                if (!needInvoice())
                    startActivity(Intent(activity, OrderDetailsActivity::class.java)
                            .putExtra(ORDER_ID, response?.order?.id))
            }
            iv_search_driver_loading_final -> {
                if (response?.order?.buyerInfo != null && response?.order != null)
                    showDialogCall(response?.order?.buyerInfo)

            }

            ib_chat_driver_order_process_final -> navigateToChat()
            ib_call_driver_order_process_final -> makeCall(this.requireActivity(), "" + response?.order?.buyerInfo?.phoneNumber)
            linearClientGoogleMap_final -> loadNavigation(response?.order?.pickupLocation?.latitude, response?.order?.pickupLocation?.longitude
                    , response?.order?.dropOffLocation?.latitude, response?.order?.dropOffLocation?.longitude)

            linearStoreGoogleMap_final ->
                loadNavigation(myLatLng?.latitude, myLatLng?.longitude, response?.order?.pickupLocation!!.latitude, response?.order?.pickupLocation?.longitude)
            tvGoogleMap_final -> {
                when (orderStatus) {
                    1 -> loadNavigation(myLatLng?.latitude, myLatLng?.longitude, response?.order?.pickupLocation?.latitude, response?.order?.pickupLocation?.longitude)
                    else -> loadNavigation(response?.order?.pickupLocation?.latitude, response?.order?.pickupLocation?.longitude
                            , response?.order?.dropOffLocation?.latitude, response?.order?.dropOffLocation?.longitude)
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
//            Sentry.captureException(e)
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
//            Sentry.captureException(ex)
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


    private fun showDialogCall(user: BuyerInfo?) {
        val callDialog = InfoDialog(this)
        callDialog.user = user
        callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
            override fun onDialogDismissed() {
            }

            override fun onDialogConfirmed(phoneNumber: String?) {
                makeCall(requireActivity(), phoneNumber)
            }
        })
    }


    override fun onResume() {
        super.onResume()
        getOrderDetails()
    }

    private fun showIssueInvoiceBtn() {
        ivIssueInvoice_final.visibility = View.VISIBLE
        btn_cancel_order_order_process_final.setOnClickListener(null)
        tvCancelOrder_final.text = getString(R.string.issuing_an_invoice)

    }

    private fun handleVisibilityRelatedToSlider() {
        if (isExpanded!!) {
            rvDetails_final.visibility = View.GONE
            if (response?.order?.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                setOrderDetailsVisibility(false)
            }
            isExpanded = false
        } else {
            rvDetails_final.visibility = View.VISIBLE
            if (response?.order?.extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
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
                loadNavigation(myLatLng?.latitude, myLatLng?.longitude, response?.order?.pickupLocation?.latitude, response?.order?.pickupLocation?.longitude)

            DROP_OFF_LOCATION_MARKER ->
                loadNavigation(myLatLng?.latitude, myLatLng?.longitude, response?.order?.dropOffLocation?.latitude, response?.order?.dropOffLocation?.longitude)


        }
    }

    fun mapItems(oldItems: java.util.ArrayList<com.mnasat.nashmi.courier.model.newDriverStateResponse.Item?>?): MutableList<Item> {
        val newItems: MutableList<Item> = mutableListOf()
        oldItems?.forEach {
            val item = Item()
            item.quantity = it?.quantity
            item.name = it?.name
            item.extra = it?.isExtra
            item.fromCatalog = it?.isFromCatalog
            item.imageUrl = it?.imageUrl
            newItems.add(item)
        }

        return newItems
    }

    interface OnOrderDetailsFragmentInteract {
        fun onOrderDetailsFragmentInteract()
        fun onOrderDetailsFragmentInteract(userData: Response)
        fun onOrderDetailsFragmentInteract(orderNumber: String?, orderId: String?, orderType: Int?)
        fun onOrderDetailsFragmentInteractRate(orderId: String?, userId: String?, userName: String?, userProfileImage: String?)
    }

    override fun onSocketInvokeSuccess() {
        Log.d("TestingInvoke", "Success")
        requireActivity().runOnUiThread {
            pleaseWaitDialog?.show()
        }
        Handler(Looper.getMainLooper()).postDelayed({
            mainActivityViewModel.getNewDriverState(response?.order?.id!!)
        }, 5000)
    }


    override fun onStop() {
        super.onStop()
        removeObservers()

    }

    private fun removeObservers() {
        socketViewModel.socketErrorLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.userOrderDeliveredConfirmation.removeObservers(viewLifecycleOwner)
        socketViewModel.userOrderPaidConfirmation.removeObservers(viewLifecycleOwner)
        socketViewModel.userOrderPaymentTypeUpdated.removeObservers(viewLifecycleOwner)
        socketViewModel.driverAcceptedOrderLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.removedFromQueueLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.addedToHeatMapLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.orderReceivedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDeclinedLiveData.removeObservers(viewLifecycleOwner)
        socketViewModel.isOrderCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.isStoreCanceled.removeObservers(viewLifecycleOwner)
        socketViewModel.orderDismissLiveData.removeObservers(viewLifecycleOwner)
    }

    override fun onSocketInvokeFailed() {
        Log.d("TestingInvoke", "Failed")
    }
}
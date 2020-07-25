package com.mnasat.nashmi.courier.revamp.order.order_process


import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.navigation.Navigation
import androidx.recyclerview.widget.LinearLayoutManager
import base.shgardi.basestructure.data_layer.Status
import com.appizona.yehiahd.fastsave.FastSave
import com.bumptech.glide.Glide
import com.example.easywaylocation.EasyWayLocation
import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
import com.example.easywaylocation.Listener
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.data.multipleInvoices
import com.mnasat.nashmi.courier.databinding.FragmentOrderProcessBinding
import com.mnasat.nashmi.courier.model.OrderCancelReason
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
import com.mnasat.nashmi.courier.model.rate.RateInfo
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.send_driver_location.Location
import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.revamp.order.*
import com.mnasat.nashmi.courier.revamp.order.order_step_view.StepViewHandler
import com.mnasat.nashmi.courier.revamp.order.order_type.IOrderTypeView
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.ui.dialogs.ClientWalletInfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.InfoDialog
import com.mnasat.nashmi.courier.ui.dialogs.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
import com.mnasat.nashmi.courier.revamp.order.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.hasLocationPermissions
import io.sentry.core.Sentry
import kotlinx.android.synthetic.main.fragment_order_process.*
import kotlinx.android.synthetic.main.layout_order_is_ready.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*
import kotlinx.coroutines.Job
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

const val ORDER_PRICE = "-1.0"
const val DELIVERY_FEE = "0.0"
const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
const val DRAW_DIRECTION_DELAY_TIME = 1000L
const val CURRENT_LOCATION_MARKER = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val EXTRA_FEES = "3"
const val ORDER_PACKAGE = "2"
const val NORMAL_ORDER = "1"
const val SPECIAL_ORDER = "4"
const val COMPLETE_ORDER = 6
const val FINISH = 4

class OrderProcessFragment : CourierAppBaseAFragment<FragmentOrderProcessBinding>()
        , OnMapReadyCallback
        , Listener
        , ChangeDriverStatusCustomDialog.ChangeStatusListener
        , View.OnClickListener
        , GoogleMap.OnInfoWindowClickListener {


    /*------START ORDER STATE OBJECTS */

    private var storeMarker: Marker? = null
    private var userMarker: Marker? = null
    private var nashmiMarker: Marker? = null
    private var mainActivity: MainActivity? = null


    /*Order Acceptance*/
    val orderAcceptanceViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")

            //Set Step Number to 1
            setStepNember(1)

            changeStatusBtnBahavoir = defaultChangeStatusBtnBahavoir


        }
    }


    /*Order Pickup 4*/
    val orderPickupViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {

            Timber.e("orderstatus ${order?.orderStatus}")

            showIssueInvoiceBtn(order)

            //Set Step Number to 2
            setStepNember(2)

            changeStatusBtnBahavoir = object : IChangeStatusBtnBahavoir {
                override fun onClick() {

                    when (order?.orderType) {
                        OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                            // todo check if invoice is needed and already issued or not and do toast
                            if ((order.price ?: 0.0) > 0.0)
                                defaultChangeStatusBtnBahavoir?.onClick()
                            else
                                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
                        }

                        else -> {
                            defaultChangeStatusBtnBahavoir?.onClick()
                        }
                    }
                }

            }
        }
    }

    /*Order Delivering 5*/
    val orderDeliveringViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {
            Timber.e("orderstatus ${order?.orderStatus}")

            //Set Step Number to 3
            setStepNember(3)

            changeStatusBtnBahavoir = object : IChangeStatusBtnBahavoir {
                override fun onClick() {

                    val isCash = when (orderPaymentType) {
                        PaymentType.Cash -> true
                        else -> false
                    }

                    if (order?.isPaid == false) {
                        doToast(requireContext(), "Ask user to pay invoice")
//                        OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                        return
                    }

                    if (order?.isDelivered == false) {
                        OrderAlertConfirmOrderDialog(requireContext()).showDialog()
                        return
                    }

                    getCurrentLocation {

                        if (isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                || isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                                || isLatLngEmptyOrNull(LatLng(it.latitude, it.longitude)))
                            return@getCurrentLocation


                        if (!isDriverInRange(it.latitude, it.longitude, order?.dropOffLocation?.latitude, order?.dropOffLocation?.longitude)) {
                            doToast(requireActivity(), getString(R.string.change_status_customer))
                        } else
                            defaultChangeStatusBtnBahavoir?.onClick()
                    }
                }
            }
        }
    }

    /*Order Delivering*/
    val orderDeliveredViewHandler = object : StepViewHandler {
        override fun update(order: OrderModel?) {

            Timber.e("orderstatus ${order?.orderStatus}")

            //Set Step Number to 4
            setStepNember(4)

            doToast(requireContext(), "order finished status")

            finishOrder(order)

        }
    }

    private fun finishOrder(order: OrderModel?) {
        orderProcessViewModel.finishOrder()
        mainActivity?.showDialogRating(order)
        mainActivity?.onBackPressed()
    }


    /*----------END ORDER STATE OBJECTS*/

    /*ORDER TYPES */


    /*NORMAL*/
    val orderNormalViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            //Set change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 3)
        }

    }

    /*PACKAGE*/
    val orderPackageViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            //Set change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 3)

            selectColorsBasedOnOrderType(R.drawable.order_process_international_orange_header, R.drawable.cornered__international_yellow)
            setStepsColors(R.color.international_orange)

        }

    }

    /*SERVE*/
    val orderServeViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")


            /*Init Orrder*/
            setStepsColors(R.color.dark_pink)
            selectColorsBasedOnOrderType(R.drawable.order_process_dark_pink_header, R.drawable.cornered_darkpink)


            /*Change colors*/
            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
            setStepsColors(R.color.dark_pink)

            /*Change order status text*/
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2, R.array.arr_order_service_steps, R.array.btn_arr_order_service_steps)

        }
    }

    /*SEARCH*/
    val orderSearchiewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")

            selectColorsBasedOnOrderType(R.drawable.order_process_selective_yellow_header, R.drawable.cornered_selective_yellow)
            setStepsColors(R.color.selective_yellow)
            step_view_order_process.state.stepsNumber(2).commit()
            ibIssueInvoice.visibility = View.INVISIBLE


            //change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 2)
        }

    }


    /*MERCHANT*/
    val orderMerchantViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            includeOrderReady.visibility = View.VISIBLE
            setStepsColors(R.color.brightMaroon)
            selectColorsBasedOnOrderType(R.drawable.order_process_merchant_header, R.drawable.cornered_merchant)
            tvStoreReceivableOrderReady.text = if ((response?.order?.storeReceivables
                            ?: 0.0) > 0.0) response?.order?.storeReceivables?.toString() else "0"
            FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)

            //Set change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 3)
        }

    }


    /*GROCERY*/
    val orderGroceryViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            cv_info_process_order.visibility = View.VISIBLE
            cv_info_process_order.visibility = View.VISIBLE
            tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
            selectColorsBasedOnOrderType(R.drawable.order_process_grocery_header, R.drawable.cornered_gorcery)
            setStepsColors(R.color.dark_slate_blue)

            //Set change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 3)
        }

    }


    /*PHARMACY*/
    val orderPharamacyViewHandler = object : IOrderTypeView {
        override fun update(order: OrderModel?) {
            Timber.e("ordersType ${order?.orderType}")
            tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)
            selectColorsBasedOnOrderType(R.drawable.order_process_pharmacy_header, R.drawable.cornered_pharmacy)
            setStepsColors(R.color.mountain_meadow)

            //Set change btn text
            setButtonAndContainerSteps((order?.orderStatus
                    ?: OrderStateEnum.DriverAssigned.status) - 3)
        }

    }


    val orderStepsMap = HashMap<OrderStateEnum, StepViewHandler>().apply {
        put(OrderStateEnum.DriverAssigned, orderAcceptanceViewHandler)
        put(OrderStateEnum.PICKUP, orderPickupViewHandler)
        put(OrderStateEnum.DELIVERING, orderDeliveringViewHandler)
        put(OrderStateEnum.DELIVERED, orderDeliveredViewHandler)
    }

    val orderTypesMap = HashMap<OrderType, IOrderTypeView>().apply {
        put(OrderType.NORMAL, orderNormalViewHandler)
        put(OrderType.PACKAGE, orderPackageViewHandler)
        put(OrderType.SERVE, orderServeViewHandler)
        put(OrderType.SEARCH, orderSearchiewHandler)
        put(OrderType.MERCHANT, orderMerchantViewHandler)
        put(OrderType.GROCERY, orderGroceryViewHandler)
        put(OrderType.PHARMACY, orderPharamacyViewHandler)
    }


    private fun selectColorsBasedOnOrderType(containerBgColor: Int, btnBgColor: Int) {
        orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), containerBgColor)
        btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), btnBgColor)
    }


    private fun setButtonAndContainerSteps(status: Int, arrStepRes: Int = R.array.arr_order_steps, arrBtnRes: Int = R.array.btn_arr_order_steps) {

        Timber.e("setChangeBtnTextBasedOnStatus $status")
        tv_on_way_to_client.text = requireContext().resources.getStringArray(arrStepRes)[status].toString()
        btnChangeStatus.text = requireContext().resources.getStringArray(arrBtnRes)[status].toString()
    }

    var defaultChangeStatusBtnBahavoir: IChangeStatusBtnBahavoir? = object : IChangeStatusBtnBahavoir {
        override fun onClick() {

            val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

            changeDriverStatusCustomDialog.showDialog(requireActivity(), object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                override fun changeStatus(id: Int) {
                    orderProcessViewModel.changeState()
                }

                override fun onUpdateOrderCanceled() {}
            })

        }
    }

    /*Change status btn behavoir*/
    var changeStatusBtnBahavoir: IChangeStatusBtnBahavoir? = defaultChangeStatusBtnBahavoir


    private fun callRateUser(rateInfo: RateInfo) {
        val rateUserModel = RateUserModel()
        rateUserModel.let {
            it.value = rateInfo.rate
            it.comment = rateInfo.notes
            it.orderId = orderId
            it.userId = userId

        }.apply {
            orderProcessViewModel.rateUser(rateUserModel)
        }

    }

    private fun initializeOrderProcessView(data: AbstractOrderStep?) {

        initOrderOnMap(data?.orderModel)

        data?.orderModel?.let { initOrderItems(it) }

        data?.orderModel?.let { assignViews(it) }

    }

    private fun initOrderOnMap(orderModel: OrderModel?) {

        detectLocation()

        map ?: return

        orderModel ?: return

        addStoreMarker(orderModel)
        addUserMarker(orderModel)
        animateToAvailableMarkers(orderModel)

    }

    private fun addStoreMarker(order: OrderModel?) {

        storeMarker?.remove()

        order ?: return

        val storeLatLng: LatLng? = LatLng(order.pickupLocation?.latitude
                ?: 0.0, order.pickupLocation?.longitude ?: 0.0)


        if (!isLatLngEmptyOrNull(storeLatLng))
          storeMarker =   map?.addMarker(
                    MarkerOptions()
                            .title(getString(R.string.pick_up))
                            .position(storeLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_store_new))

            )
    }


    private fun addUserMarker(order: OrderModel?){

        userMarker?.remove()

        order ?: return

        val userLatLng: LatLng? = LatLng(order.dropOffLocation?.latitude
                ?: 0.0, order.dropOffLocation?.longitude ?: 0.0)

        if (!isLatLngEmptyOrNull(userLatLng))
            userMarker = map?.addMarker(
                    MarkerOptions()
                            .title(getString(R.string.drop_off))
                            .position(userLatLng!!)
                            .icon(BitmapDescriptorFactory.fromResource(R.drawable.bitmap_user))

            )
    }


    private fun animateToAvailableMarkers(order: OrderModel?) {


        getCurrentLocation {

            val myLatLng = LatLng(it.latitude , it.longitude)

            val builder = LatLngBounds.Builder()

            if (!isLatLngEmptyOrNull(myLatLng))
                builder.include(myLatLng)


            if (!isLatLngEmptyOrNull(LatLng(order?.pickupLocation?.latitude ?: 0.0, order?.pickupLocation?.longitude ?: 0.0)))
                builder.include(LatLng(order?.pickupLocation?.latitude
                        ?: 0.0, order?.pickupLocation?.longitude ?: 0.0))


            if (!isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                            ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0)))
                builder.include(LatLng(order?.dropOffLocation?.latitude
                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))



            if (!isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                            ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                    || !isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                            ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))
                    || !isLatLngEmptyOrNull(myLatLng))
                map?.animateCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 300))
        }

    }

    private fun setStepNember(step: Int) {
        step_view_order_process.go(step, true)
    }


    private fun assignViews(order: OrderModel) {
        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)
        (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + order?.orderNumber)
        binding.tvOrderCostDriverProcess.text = order?.finalTotal.toString().plus(" ").plus(getString(R.string.sar))

        (order.price
                ?: 0.0) + (order.deliveryFee ?: 0.0) + (response?.order?.extraFee
                ?: 0.0) + (order.extraStoreFee ?: 0.0)

        binding.tvLocationName.text = order.pickupLocationDetails
        binding.tvOrderNumberOrderProcess.text = "${getString(R.string.order_number)} ${order?.orderNumber}"
        binding.tvDriverNameProcessOrder.text = order.buyerInfo?.fullName

        if (!order.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(requireContext()).load(identityURL.plus(order?.buyerInfo?.profilePictureUrl)).into(binding.ivSearchDriverLoading)

        if (order.isDelivered)
            showClientConfirmed()
        if (order.isPaid)
            showClientPaid(order)
    }

    private fun showClientConfirmed() {
        includeOrderPayWalletStatus.visibility = View.GONE
        tvClientConfirmOrder.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE
    }

    private fun showClientPaid(order: OrderModel) {

        when (order.paymentType) {
            PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
            else -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
        }

        if (cv_info_process_order.visibility == View.VISIBLE)
            cv_info_process_order.visibility = View.GONE

        includeOrderPayWalletStatus.visibility = View.VISIBLE
        cv_info_process_order.visibility = View.GONE
    }

    private fun initOrderItems(orderModel: OrderModel) {
        if (orderModel.items.isNullOrEmpty())
            return

        val orderItems: ArrayList<OrderItemModel> = ArrayList()
        val extraStoresItems: ArrayList<OrderItemModel> = ArrayList()

        for (i in 0 until (orderModel.items.size ?: 0)) {
            if (orderModel.items[i].isExtra == true)
                extraStoresItems.add(orderModel.items.get(i))
            else
                orderItems.add(orderModel.items[i])
        }
        initOrderDetailsList(orderItems, orderModel.orderType ?: OrderType.NORMAL.type)
        initExtraStoreOrderDetailsList(extraStoresItems)

    }

    private fun updateOrderStateView(it: AbstractOrderStep?) {
        Timber.e(it.toString())
        initializeOrderProcessView(it)
        it?.updateView(orderStepsMap[it.getOrderStateEnum()], orderTypesMap[it.orderType])
    }


    private fun observeLiveData() {

        orderProcessViewModel.initializeOrderRes.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    updateOrderStateView(it.data)
                }
                else -> showErrorMsgDialog(it.message)
            }
        })



        orderProcessViewModel.orderStateChanged.observe(viewLifecycleOwner, Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> updateOrderStateView(it.data)

                else -> showConfirmMessagDialog(it.message
                        ?: getString(R.string.poorConnectionPleaseTryAgain)) {
                    orderProcessViewModel.resubmitChangeOrderStatus()
                }
            }
        })

        orderProcessViewModel.invoiceIssued.observe(viewLifecycleOwner, Observer {

            when (it.status) {
                Status.SUCCESS -> changeStatusBtnBahavoir = defaultChangeStatusBtnBahavoir
                else -> {
                }
            }

        })

        orderProcessViewModel.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
            try {

                orderProcessViewModel.refreshOrder()

            } catch (e: Exception) {
            }
        })

        orderProcessViewModel.orderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
            try {
                updateOrderStateView(it)
            } catch (e: Exception) {
            }
        })


        orderProcessViewModel.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
            if (orderId.isNullOrEmpty() || it.isNullOrEmpty()) return@Observer
            if (orderId!! == it) {
                tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
                val numberOfMessages = tv_number_of_messages_chat_order_process.text.toString().toInt() + 1
                tv_number_of_messages_chat_order_process.text = numberOfMessages.toString()
            }
        })

        orderProcessViewModel.isOrderCanceled.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                orderProcessViewModel.orderModel?.let { order ->
                    if (order.id == it) {
                        doToast(requireContext(), getString(R.string.order_cancelled))
                        finishOrder(order)
                    }
                }
            }
        })

        orderProcessViewModel.isStoreCanceled.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                orderProcessViewModel.orderModel?.let { order ->
                    if (order.id == it) {
                        doToast(requireContext(), getString(R.string.order_canceled_from_store))
                        finishOrder(order)
                    }
                }
            }
        })


        orderProcessViewModel.closeOrderBySystem.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                orderProcessViewModel.orderModel?.let { order ->
                    if (order.id == it) {
                        doToast(requireContext(), getString(R.string.order_cancelled_by_system))
                        finishOrder(order)
                    }
                }
            }
        })

    }


    private val TAG = OrderProcessFragment::class.java.simpleName

    private var job: Job? = null
    private var map: GoogleMap? = null

    lateinit var easyWayLocation: EasyWayLocation
    private var lati: Double? = null
    private var longi: Double? = null
    var orderId: String? = null
    var step = 1
    private var orderStep = MutableLiveData<Int>()
    var status = 0
    private var orderStatus = MutableLiveData<Int>()
    private var mListener: OnOrderProcessFragmentInteract? = null
    var isDirectionDrawn = false
    var oldLocationLat: Double? = null
    var oldLocationLong: Double? = null
    var clientPhoneNumber: String? = null
    var updateOrderStatusModel = UpdateOrderStatusModel()
    var tvOrderPrice: TextView? = null
    var pickupItemLocation: LatLng? = null
    var dropOffItemLocation: LatLng? = null
    private var mapMarker: Marker? = null
    private var observeOrderDetails = MutableLiveData<Response>()
    private var response = Response()
    var clientName: String? = null
    var orderPrice: String = ORDER_PRICE
    var deliveryFee: String = DELIVERY_FEE
    var userData: Response? = null
    var args: Bundle? = null
    lateinit var rootView: View
    val imageBaseUrl = NetworkConstants.getBaseUrl() + "identity/"
    var locationName = ""
    var orderItems: ArrayList<Item> = ArrayList()
    var extraStoresItems: ArrayList<Item> = ArrayList()

    private var numberOfMessages = 0
    val orderProcessViewModel by viewModel<OrderProcessViewModel>()
    private var orderNumber: String? = null
    private var userId: String = ""
    private var userName: String = ""
    private var extraStoreFee: Double = 0.0

    var orderPaymentType = -1
    var isCash = true

    var isPaid = false
    var isDeliveredToCustomer = false
    private var extraFee = 0.0
    private var orderType = NORMAL_ORDER
    private var isExpanded: Boolean = false
    private var deliveryFeeAfterDiscount = 0.0
    private var isThereDiscount: Boolean = false
    private var currentLatLng: LatLng? = null
    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
    private var userImage = ""
    var totalPrice = 0.0


    override val layoutRes: Int
        get() = R.layout.fragment_order_process


    override fun initUI(savedInstanceState: Bundle?) {

        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
        mapFragment?.getMapAsync(this)

        //Ger Order ID
        arguments ?: showOrderNotFoundError()

        val orderId = arguments?.getString(OrderContants.EXTRA_ORDER_ID)

        if (orderId != null) {
            orderProcessViewModel.initializeOrder(orderId)
        } else {
            showOrderNotFoundError()
            activity?.onBackPressed()
        }

        observeLiveData()

        orderProcessViewModel.reset()

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        assignOnClicks()
        easyWayLocation = EasyWayLocation(activity)
        easyWayLocation.setListener(this)
    }

    private fun updateCourierMarker(myLatLng: LatLng) {

        map ?: return

        val latLng = LatLng(myLatLng.latitude, myLatLng.longitude)
        val markerOptions = MarkerOptions().position(latLng)
        markerOptions.title(getString(R.string.you))
        markerOptions.icon(BitmapDescriptorFactory.fromResource(R.drawable.ic_shgardi_current_location))

        if(nashmiMarker == null)
            nashmiMarker = map?.addMarker(markerOptions)

        nashmiMarker?.isVisible = false
        nashmiMarker?.position = myLatLng
        nashmiMarker?.isVisible = true
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))

        orderProcessViewModel.sendUpdateLocation(latLng)
    }


    private fun assignOnClicks() {
        ib_call_driver_order_process.setOnClickListener(this)
        btnOrderDetails.setOnClickListener(this)
        ibIssueInvoice.setOnClickListener(this)
        ib_chat_driver_order_process.setOnClickListener(this)
        cancelOrderContainer.setOnClickListener(this)
        tvGoogleMap.setOnClickListener(this)
        btnChangeStatus.setOnClickListener(this)
        iv_search_driver_loading.setOnClickListener(this)
        btn_detect_location.setOnClickListener(this)
        tvLocationName.setOnClickListener(this)
        ivFloatingButton.setOnClickListener(this)
        btn_cancel_order_order_process.setOnClickListener(this)
        linearStoreGoogleMap.setOnClickListener(this)
        linearClientGoogleMap.setOnClickListener(this)
        tvCancelOrder.setOnClickListener(this)
        ivIssueInvoice.setOnClickListener(this)
        tvComplain.setOnClickListener(this)
        btn_complain.setOnClickListener(this)
        ivInfo.setOnClickListener(this)

    }


    private fun showIssueInvoiceBtn(orderModel: OrderModel?) {

        when (orderModel?.orderType) {
            OrderType.NORMAL.type, OrderType.GROCERY.type, OrderType.PHARMACY.type -> {
                ivIssueInvoice.visibility = View.VISIBLE
                binding.btnCancelOrderOrderProcess.setOnClickListener(null)
                binding.tvCancelOrder.text = getString(R.string.issuing_an_invoice)
            }
        }
    }

    interface OnOrderProcessFragmentInteract {
        fun onOrderProcessFragmentInteract()
        fun onOrderProcessFragmentInteract(userData: Response)
        fun onOrderProcessFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
        fun onOrderProcessFragmentInteractRate(orderId: String, userId: String, userName: String, userProfileImage: String)
    }


    override fun onInfoWindowClick(marker: Marker?) {
        when (marker?.tag) {
            PICKUP_LOCATION_MARKER -> {
                loadNavigationView(
                        "" + currentLatLng?.latitude, "" + currentLatLng?.longitude,
                        "" + pickupItemLocation?.latitude, "" + pickupItemLocation?.longitude, requireActivity())
            }

            DROP_OFF_LOCATION_MARKER -> {
                loadNavigationView("" + oldLocationLat, "" + oldLocationLong,
                        "" + dropOffItemLocation!!.latitude, "" + dropOffItemLocation!!.longitude, requireActivity())
            }
        }
    }

    override fun locationCancelled() {}


    override fun locationOn() {

        Timber.e("locationOn")

        if (isAdded) {
            if (hasLocationPermissions(requireActivity())) {
                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), 1001)
            } else {
                try {
                    easyWayLocation.beginUpdates()
                    oldLocationLat = easyWayLocation.latitude
                    oldLocationLong = easyWayLocation.longitude
                } catch (e: SecurityException) {

                }
            }
        }
    }

    override fun onPositionChanged() {
        Timber.e("onPositionChanged")
        updateCourierMarker(LatLng(easyWayLocation.latitude , easyWayLocation.longitude))

    }

    override fun onClick(v: View?) {
        when (v) {
            ib_call_driver_order_process -> {
                if (clientPhoneNumber != null)
                    makeCall(this.requireActivity(), "" + clientPhoneNumber)
            }

            btnOrderDetails -> {
                if (isAdded)
                    if (isExpanded) {
                        rvDetails.visibility = View.GONE
                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                            setOrderDetailsVisibility(false)
                        }
                        isExpanded = false
                    } else {
                        rvDetails.visibility = View.VISIBLE
                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                            setOrderDetailsVisibility(true)
                        }
                        isExpanded = true
                    }
            }

            tvLocationName -> {
                if (isExpanded) {
                    rvDetails.visibility = View.GONE
                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(false)
                    }
                    isExpanded = false
                } else {
                    rvDetails.visibility = View.VISIBLE
                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
                        setOrderDetailsVisibility(true)
                    }
                    isExpanded = true
                }
            }

            ibIssueInvoice -> {
                if (NetworkingUtils.isNetworkConnected) {
                    setIssueInvoice()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }


            ib_chat_driver_order_process -> {
                if (NetworkingUtils.isNetworkConnected) {
                    /* if (SocketService.instance == null) {
                         val customServiceIntent = Intent(activity, SocketService::class.java)
                         ContextCompat.startForegroundService(requireActivity().baseContext, customServiceIntent)
                         activity?.bindService(customServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
                     }*/
                    userData?.stepNumber = step
                    args?.putSerializable(ARG_COURIER, userData)
                    Navigation.findNavController(rootView).navigate(R.id.chatFragment, args)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }

            ivIssueInvoice -> {
                setIssueInvoice()
            }
            tvComplain -> {
                if (orderNumber != null && orderId != null)
                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType.toInt())
            }
            btn_complain -> {
                try {
                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType.toInt())
                } catch (e: KotlinNullPointerException) {

                }
            }

            tvCancelOrder -> {
                if (ivIssueInvoice.visibility == View.GONE) {
                    cancelOrder()
                } else {
                    setIssueInvoice()
                }
            }

            btn_cancel_order_order_process -> {
                if (ivIssueInvoice.visibility == View.GONE) {
                    cancelOrder()
                }
            }

            linearClientGoogleMap -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    return
                }


                try {
                    if (response.order != null)
                        loadNavigationView("" + response.order.pickupLocation.latitude,
                                "" + response.order.pickupLocation.longitude,
                                "" + response.order.dropOffLocation.latitude,
                                "" + response.order.dropOffLocation.longitude
                                , requireActivity())
                } catch (e: Exception) {
                    Sentry.captureException(e)
                }


            }

            linearStoreGoogleMap -> {
                if (!NetworkingUtils.isNetworkConnected) {
                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    return
                }

                try {
                    if (response.order != null)
                        loadNavigationView("" + oldLocationLat,
                                "" + oldLocationLong,
                                "" + response.order.pickupLocation.latitude,
                                "" + response.order.pickupLocation.longitude
                                , requireActivity())
                } catch (e: Exception) {
                    Sentry.captureException(e)
                }


            }


            tvGoogleMap -> {

                if (NetworkingUtils.isNetworkConnected) {
                    when {
                        step < 2 -> {

                            if (response.order != null)
                                loadNavigationView("" + oldLocationLat,
                                        "" + oldLocationLong,
                                        "" + response.order.pickupLocation.latitude,
                                        "" + response.order.pickupLocation.longitude
                                        , requireActivity())
                        }
                        else -> {
                            if (response.order != null)
                                loadNavigationView("" + response.order.pickupLocation.latitude,
                                        "" + response.order.pickupLocation.longitude,
                                        "" + response.order.dropOffLocation.latitude,
                                        "" + response.order.dropOffLocation.longitude
                                        , requireActivity())
                        }
                    }
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }

            btn_detect_location -> { detectLocation() }

            btnChangeStatus -> {

                onChangeBtnClick()
            }


            iv_search_driver_loading -> {
                if (response.user != null && response.order != null)
                    showDialogCall(response.user)
                else
                    showDialogCall(response.order.buyerInfo)

            }

            ivFloatingButton -> {
                when {
                    cancelOrderContainer.visibility == View.GONE -> slideViewDownWithAlpha(cancelOrderContainer)
                    else -> slideViewUpWithAlpha(cancelOrderContainer)
                }
            }

            ivInfo -> {
                ClientWalletInfoDialog(requireContext()).showDialog()
            }
        }
    }

    private fun onChangeBtnClick() {
        checkInternetConnection {
            changeStatusBtnBahavoir?.onClick()
        }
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


    private fun setOrderDetailsVisibility(isVisible: Boolean) {
        rvDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
        if (isVisible) {
            extraStoreContainer.visibility = View.VISIBLE
            rvExtraStoreItems.visibility = View.VISIBLE
            tvProductsDummy.visibility = View.VISIBLE
        } else {
            extraStoreContainer.visibility = View.GONE
            rvExtraStoreItems.visibility = View.GONE
            tvProductsDummy.visibility = View.GONE
        }
    }

    private fun setIssueInvoice() {
        if (orderType == OrderType.MERCHANT.toString())
            return
        when {
            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE*/
            !getInvoiceOfCurrentOrder() && (step == 2 || step == 3) -> (activity as MainActivity).addFragment(PutPriceFragment.newInstance())

            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE*/
            getInvoiceOfCurrentOrder() ->
                startActivity(Intent(activity, OrderDetailsActivity::class.java)
                        .putExtra(ORDER_ID, orderId))

            else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelOrder() {
        if (NetworkingUtils.isNetworkConnected) {
            val cancelOrderDialog = CancelOrderDialog()
            cancelOrderDialog.showDialog(requireActivity(), object : CancelOrderDialog.ConfirmOrderCanclationListener {

                override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                    if (isAdded) {
                        val cancelOrder = CancelOrderModel()
                        if (orderId != null)
                            cancelOrder.orderId = orderId
                        else
                            cancelOrder.orderId = FastSave.getInstance().getString(ORDER_ID, "")
                        if (!extra.isNullOrEmpty()) {
                            cancelOrder.CancellationReasonDesc = extra
                        }
                        cancelOrder.cancellationReasonId = "" + reason.id

//                        model.sendCancelReason(cancelOrder)
//                        finishOrder(order)
                        mListener?.onOrderProcessFragmentInteract()
                    }
                }
            }, orderType.toInt(), status)
        } else {
            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
        }
    }


    private fun setStepsColors(@ColorRes colorId: Int) {
        step_view_order_process.state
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
        step_view_order_process.state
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

    private fun showIssuseInvoiceBtn() {
        ivIssueInvoice.visibility = View.VISIBLE
        btn_cancel_order_order_process.setOnClickListener(null)
        tvCancelOrder.text = getString(R.string.issuing_an_invoice)
    }


    private fun observeDriverCurrentLocationUpdate() {
        /*sharedViewModel.updatedLocationLiveData.observe(requireActivity(), Observer {
            if (isAdded && it != null) {
                currentLatLng = LatLng(it.latitude, it.longitude)
                map?.clear()

                when {
                    step > 2 -> if (isAdded && !isRemoving && currentLatLng != null && dropOffItemLocation != null && map != null) {
                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                        mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)

                        Log.d(TAG, "Current location is updated,Lat: "
                                + currentLatLng!!.latitude
                                + " Lng: "
                                + currentLatLng!!.longitude
                                + ","
                                + " Step: " + step)

                    }
                    else -> if (isAdded && !isRemoving && currentLatLng != null && pickupItemLocation != null && map != null) {
                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
                        mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, DROP_OFF_LOCATION_MARKER)

                        Log.d(TAG, "Current location is updated,Lat: "
                                + currentLatLng!!.latitude
                                + " Lng: "
                                + currentLatLng!!.longitude
                                + ","
                                + " Step: " + step)
                    }
                }
            }
        })*/
    }


    private fun initOrderDetailsList(orderItems: ArrayList<OrderItemModel>, orderType: Int) {
        rvDetails?.layoutManager = LinearLayoutManager(context)
        val orderDetailsAdapter = OrderDetailsAdapter(orderItems, requireActivity(), orderType = orderType)
        rvDetails?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList(orderItems: ArrayList<OrderItemModel>) {
        rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
        rvExtraStoreItems?.setHasFixedSize(false)
        val extraStoreOrderDetailsAdapter = OrderDetailsAdapter(orderItems, requireContext())
        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
    }

    override fun onStop() {
        super.onStop()
        isDirectionDrawn = false
    }

    fun resetChatBadgeMessages() {
        numberOfMessages = 0
        tv_number_of_messages_chat_order_process.visibility = View.GONE
        tv_number_of_messages_chat_order_process.text = "0"
    }


    fun setUi() {
        tvLocationName.text = locationName
        val orderNumber = tv_order_number_order_process.text.toString() + " " + orderId
        tv_order_number_order_process.text = orderNumber
        if (clientName != null)
            tv_driver_name_process_order.text = clientName

    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {

            if (activity is MainActivity)
                mainActivity = activity

            mListener = activity as OnOrderProcessFragmentInteract?
        } catch (e: ClassCastException) {
//            throw ClassCastException(activity.toString() + " must implement OnOrderProcessFragmentInteract")
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        map?.uiSettings?.isCompassEnabled = false
        map?.uiSettings?.isRotateGesturesEnabled = false
        setMapStyle(map, requireActivity(), com.mnasat.nashmi.courier.utilis.TAG)



        detectLocation()


/*
        map?.setInfoWindowAdapter(MapCustomInfoWindowAdapter(activity))
        map?.setOnInfoWindowClickListener(this)


        // map.mapType = GoogleMap.MAP_TYPE_NORMAL

        oldLocationLat = easyWayLocation.latitude
        oldLocationLong = easyWayLocation.longitude


        orderStep.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                try {
                    when {
                        step >= 3 ->
                            if (NetworkingUtils.isNetworkConnected && isAdded) {
                                try {
                                    map?.clear()
                                    addMapMarker()
                                    //   getDirections(pickupItemLocation!!, dropOffItemLocation!!,requireActivity(), map)
                                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
                                } catch (e: KotlinNullPointerException) {
                                    e.printStackTrace()
                                }
                            }

                        else -> {
                            if (NetworkingUtils.isNetworkConnected && isAdded && pickupItemLocation != null) {
                                map?.clear()
                                addMapMarker()
                                //  getDirections(currentLocation, pickupItemLocation!!,requireActivity(), map)
                                mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, PICKUP_LOCATION_MARKER)
                            }
                        }
                    }
                } catch (e: NullPointerException) {
                    e.printStackTrace()
                }
            }
        })*/
    }


    private fun addMapMarker() {
        //add marker
        map ?: return
        currentLatLng = LatLng(easyWayLocation.latitude, easyWayLocation.longitude)
        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
    }



    override fun onResume() {
        super.onResume()

        (activity as MainActivity).setFloatingButtonVisibility(false)
        (activity as MainActivity).showOrHideNotificationButton(true)

    }

    override fun onPause() {
        // stop location updates (saves battery)
        easyWayLocation.endUpdates()
        resetChatBadgeMessages()
        super.onPause()

    }


    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        fusedLocationModel?.onRequestPermissionsResult(requestCode, permissions, grantResults)


        when (requestCode) {
            1001 ->
                // If request is cancelled, the result arrays are empty.
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    easyWayLocation.beginUpdates()
                    lati = easyWayLocation.latitude
                    longi = easyWayLocation.longitude
                }
        }
    }

    private fun detectLocation() {
        getCurrentLocation{
            updateCourierMarker(LatLng(it.latitude , it.longitude))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        when (requestCode) {
            LOCATION_SETTING_REQUEST_CODE ->
                easyWayLocation.onActivityResult(resultCode);
        }
    }

    fun getInvoiceOfCurrentOrder(): Boolean {
        if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, ""))) {
            return multipleInvoices.getValue(FastSave.getInstance().getString(ORDER_ID, ""))
        }
        return false
    }

    override fun changeStatus(id: Int) {
        TODO("Not yet implemented")
    }

    override fun onUpdateOrderCanceled() {
        TODO("Not yet implemented")
    }


}

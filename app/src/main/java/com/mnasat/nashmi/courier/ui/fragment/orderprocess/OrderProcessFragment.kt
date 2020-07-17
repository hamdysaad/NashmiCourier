//package com.mnasat.nashmi.courier.ui.fragment.orderprocess
//
//
//import android.Manifest
//import android.annotation.SuppressLint
//import android.content.Context
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.os.Bundle
//import android.util.Log
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.TextView
//import android.widget.Toast
//import androidx.activity.addCallback
//import androidx.annotation.ColorRes
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.fragment.app.viewModels
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import androidx.navigation.Navigation
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.appizona.yehiahd.fastsave.FastSave
//import com.example.easywaylocation.EasyWayLocation
//import com.example.easywaylocation.EasyWayLocation.LOCATION_SETTING_REQUEST_CODE
//import com.example.easywaylocation.Listener
//import com.google.android.gms.maps.CameraUpdateFactory
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.OnMapReadyCallback
//import com.google.android.gms.maps.SupportMapFragment
//import com.google.android.gms.maps.model.LatLng
//import com.google.android.gms.maps.model.Marker
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
//import com.mnasat.nashmi.courier.data.OrderType
//import com.mnasat.nashmi.courier.data.PaymentType
//import com.mnasat.nashmi.courier.data.multipleInvoices
//import com.mnasat.nashmi.courier.model.OrderCancelReason
//import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
//import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
//import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
//import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.User
//import com.mnasat.nashmi.courier.model.send_driver_location.Location
//import com.mnasat.nashmi.courier.model.send_driver_location.SendDriverLocationModel
//import com.mnasat.nashmi.courier.model.update_order_status.UpdateOrderStatusModel
//import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
//import com.mnasat.nashmi.courier.service.signalr.SignalRService
//import com.mnasat.nashmi.courier.socket.UPDATE_DRIVER_LOCATION
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
//import com.mnasat.nashmi.courier.ui.activity.main.SharedViewModel
//import com.mnasat.nashmi.courier.ui.activity.order_details.OrderDetailsActivity
//import com.mnasat.nashmi.courier.ui.dialogs.ChangeDriverStatusCustomDialog
//import com.mnasat.nashmi.courier.ui.dialogs.ClientWalletInfoDialog
//import com.mnasat.nashmi.courier.ui.dialogs.InfoDialog
//import com.mnasat.nashmi.courier.ui.dialogs.OrderAlertConfirmOrderDialog
//import com.mnasat.nashmi.courier.ui.dialogs.cancel_order.CancelOrderDialog
//import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
//import com.mnasat.nashmi.courier.ui.multiple.bean.HomeTabs
//import com.mnasat.nashmi.courier.utilis.*
//import com.mnasat.nashmi.courier.utilis.PermissionsUtils.hasLocationPermissions
//import io.sentry.core.Sentry
//import kotlinx.android.synthetic.main.fragment_order_process.*
//import kotlinx.android.synthetic.main.layout_order_is_ready.*
//import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.*
//import kotlinx.android.synthetic.main.layout_order_paid_wallet_process_status.view.*
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.Job
//import kotlin.coroutines.CoroutineContext
//
//const val ORDER_PRICE = "-1.0"
//const val DELIVERY_FEE = "0.0"
//const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
//const val REQUEST_CODE_LOCATION_PERMISSON = 1001
//const val DRAW_DIRECTION_DELAY_TIME = 1000L
//const val CURRENT_LOCATION_MARKER = 1
//const val PICKUP_LOCATION_MARKER = 2
//const val DROP_OFF_LOCATION_MARKER = 3
//const val EXTRA_FEES = "3"
//const val ORDER_PACKAGE = "2"
//const val NORMAL_ORDER = "1"
//const val SPECIAL_ORDER = "4"
//const val COMPLETE_ORDER = 6
//const val FINISH = 4
//
//class OrderProcessFragment : androidx.fragment.app.Fragment()
//        , OnMapReadyCallback
//        , Listener
//        , ChangeDriverStatusCustomDialog.ChangeStatusListener
//        , CoroutineScope
//        , View.OnClickListener
//        , GoogleMap.OnInfoWindowClickListener
//        , OrderDetailsAdapter.OnItemClickListener {
//
//
//    interface OnOrderProcessFragmentInteract {
//        fun onOrderProcessFragmentInteract()
//        fun onOrderProcessFragmentInteract(userData: Response)
//        fun onOrderProcessFragmentInteract(orderNumber: String, orderId: String, orderType: Int)
//        fun onOrderProcessFragmentInteractRate(orderId: String, userId: String, userName: String, userProfileImage: String)
//    }
//
//    override fun onOrderDetailsItemClick(pos: Int) {
//
//    }
//
//    override fun onInfoWindowClick(marker: Marker?) {
//        when (marker?.tag) {
//            PICKUP_LOCATION_MARKER -> {
//                loadNavigationView(
//                        "" + currentLatLng?.latitude, "" + currentLatLng?.longitude,
//                        "" + pickupItemLocation?.latitude, "" + pickupItemLocation?.longitude, requireActivity())
//            }
//
//            DROP_OFF_LOCATION_MARKER -> {
//                loadNavigationView("" + oldLocationLat, "" + oldLocationLong,
//                        "" + dropOffItemLocation!!.latitude, "" + dropOffItemLocation!!.longitude, requireActivity())
//            }
//        }
//    }
//
//
//    var isPaid: Boolean? = false
//    var isDeliveredToCustomer: Boolean? = false
//    private var extraFee: Double? = 0.0
//    private var orderType: String? = NORMAL_ORDER
//    private var isExpanded = false
//    private var deliveryFeeAfterDiscount: Double? = 0.0
//    private var isThereDiscount: Boolean? = false
//    private var currentLatLng: LatLng? = null
//    private var orderDetailsAdapter: OrderDetailsAdapter? = null
//    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
//    private var userImage: String? = ""
//    var totalPrice: Double? = 0.0
//
//    override val coroutineContext: CoroutineContext
//        get() = Dispatchers.Main + job!!
//
//    override fun changeStatus(id: Int) {
//        try {
//            if (id == 1) {
//                Log.d(TAG, "step " + step)
//
//                when (orderType) {
//                    NORMAL_ORDER, OrderType.GROCERY.toString(), OrderType.PHARMACY.toString(), ORDER_PACKAGE -> updateOrderState(true, false)
//                    else -> updateOrderState(false, false)
//                }
//
//            }
//
//        } catch (e: java.lang.Exception) {
//
//        } catch (e: IllegalStateException) {
//
//        }
//
//    }
//
//    override fun onUpdateOrderCanceled() {
//        step--
//    }
//
//    private fun finishOrder() {
//        try {
//            mainActivityViewModel.mLDDriverStateResponse.removeObservers(this)
//            if (activity != null)
//                (activity as MainActivity).setFloatingButtonVisibility(false)
//            MainActivity.isOrderFinished = true
//            btnChangeStatus.isEnabled = false
//            FastSave.getInstance().deleteValue(ORDER_ID)
//            FastSave.getInstance().deleteValue(CLIENT_DATA)
//            FastSave.getInstance().deleteValue(DELIVERY_FEE)
//            FastSave.getInstance().deleteValue(IS_ISSUE_INVOICED)
//            if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, "")))
//                multipleInvoices.remove(FastSave.getInstance().getString(ORDER_ID, ""))
//            FastSave.getInstance().deleteValue(ORDER_NUMBER)
//        } catch (e: TypeCastException) {
//            e.printStackTrace()
//        }
//
//    }
//
//    override fun locationCancelled() {
//
//    }
//
//    override fun locationOn() {
//        if (isAdded) {
//            if (hasLocationPermissions(requireActivity())) {
//                ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_CODE_LOCATION_PERMISSON)
//            } else {
//                try {
//                    easyWayLocation.beginUpdates()
//                    oldLocationLat = easyWayLocation.latitude
//                    oldLocationLong = easyWayLocation.longitude
//                } catch (ex: SecurityException) {
//                    Sentry.captureException(ex)
//                }
//            }
//        }
//    }
//
//    override fun onPositionChanged() {
//        oldLocationLat = easyWayLocation.latitude
//        oldLocationLong = easyWayLocation.longitude
//    }
//
//    private val TAG = OrderProcessFragment::class.java.simpleName
//
//    private var job: Job? = null
//    private var map: GoogleMap? = null
//    private lateinit var model: OrderProcessViewModel
//    private lateinit var sharedViewModel: SharedViewModel
//    private lateinit var mainActivityViewModel: MainActivityViewModel
//    lateinit var easyWayLocation: EasyWayLocation
//    private var lati: Double? = null
//    private var longi: Double? = null
//    var orderId: String? = null
//    var step: Int = 1
//    private var orderStep = MutableLiveData<Int>()
//    var status: Int? = 0
//    private var orderStatus = MutableLiveData<Int>()
//    private var mListener: OnOrderProcessFragmentInteract? = null
//    var isDirectionDrawn: Boolean? = false
//    var oldLocationLat: Double? = null
//    var oldLocationLong: Double? = null
//    var clientPhoneNumber: String? = null
//    var updateOrderStatusModel = UpdateOrderStatusModel()
//    var tvOrderPrice: TextView? = null
//    var pickupItemLocation: LatLng? = null
//    var dropOffItemLocation: LatLng? = null
//    private var mapMarker: Marker? = null
//    private var observeOrderDetails = MutableLiveData<Response>()
//    private var response: Response? = Response()
//    var clientName: String? = null
//    var orderPrice: String? = ORDER_PRICE
//    var deliveryFee: String? = DELIVERY_FEE
//    var userData: Response? = null
//    var args: Bundle? = null
//    lateinit var rootView: View
//    val imageBaseUrl = NetworkConstants.getBaseUrl() + "identity/"
//    var locationName: String? = ""
//    var orderItems: ArrayList<Item>? = ArrayList()
//    var extraStoresItems: ArrayList<Item>? = ArrayList()
//
//    private var numberOfMessages: Int? = 0
//    val orderProcessViewModel by viewModels<OrderProcessViewModel>()
//    private var orderNumber: String? = null
//    private var userId: String? = ""
//    private var userName: String? = ""
//    private var extraStoreFee: Double? = 0.0
//
//    var orderPaymentType: Int? = -1
//    var isCash: Boolean? = true
//
//
//    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
//                              savedInstanceState: Bundle?): View? {
//        rootView = inflater.inflate(R.layout.fragment_order_process, null)
//        val mapFragment = childFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? SupportMapFragment
//        mapFragment!!.getMapAsync(this)
//        job = Job()
//
//        tvOrderPrice = rootView.findViewById(R.id.tv_order_cost_driver_process)
//
//        if (arguments?.getSerializable(LOCATION) != null) {
//            response = arguments?.getSerializable(LOCATION) as Response
//            observeOrderDetails.postValue(response)
//        }
//
//        easyWayLocation = EasyWayLocation(activity)
//        easyWayLocation.setListener(this)
//
//        return rootView
//    }
//
//    override fun onActivityCreated(savedInstanceState: Bundle?) {
//        super.onActivityCreated(savedInstanceState)
//        model = ViewModelProviders.of(this).get(OrderProcessViewModel::class.java)
//        sharedViewModel = ViewModelProviders.of(requireActivity()).get(SharedViewModel::class.java)
//        mainActivityViewModel = ViewModelProviders.of(this).get(MainActivityViewModel::class.java)
//        model.listenSocketMethods()
//
//        if (NetworkingUtils.isNetworkConnected)
//            mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
//        else
//            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//
//        observeMethods()
//
//
//        if (activity != null) {
//            try {
//                observeIssueInvoiceUpdate()
//                observeDriverCurrentLocationUpdate()
//            } catch (e: KotlinNullPointerException) {
//
//            }
//        }
//
//        model.isOrderCanceled.observe(viewLifecycleOwner, Observer {
//            if (it != null) {
//                finishOrder()
//                mListener?.onOrderProcessFragmentInteract()
//            }
//        })
//
//        model.isStoreCanceled.observe(viewLifecycleOwner, Observer {
//            if (it != null) {
//                finishOrder()
//                doToast(requireContext(), getString(R.string.order_canceled_from_store))
//                mListener?.onOrderProcessFragmentInteract()
//            }
//        })
//
//        observeOrderDetails.observe(viewLifecycleOwner, Observer {
//            if (it != null) {
//                setUiData()
//            }
//        })
//    }
//
//    private fun observeMethods() {
//        observeDriverStateLiveData()
//        observeSocketError()
//        observeOrderStatusLiveData()
//        observeSocketOrderClosedBySystem()
//        observeFCMOrderCancelledBySystem()
//        observeSocketUpdateOrderStatus()
//        observeUserOrderDeliveredConfirmation()
//        observeUserOrderPaidConfirmation()
//        observeUserPaymentMethod()
//    }
//
//    private fun observeUserOrderPaidConfirmation() {
//        model.userOrderPaidConfirmation.observe(viewLifecycleOwner, Observer {
//            Log.d(TAG, "Socket: userOrderPaidConfirmation")
//            try {
//                if (it)
//                    isPaid = true
//
//                ClientWalletInfoDialog(requireContext()).showDialog()
//
////            includeOrderPayWalletStatus.visibility = View.VISIBLE
//                // load data again from server
//                mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
//            } catch (e: Exception) {
//
//            }
//        })
//    }
//
//    private fun observeUserPaymentMethod() {
//        model.userOrderPaymentTypeUpdated.observe(viewLifecycleOwner, Observer {
//            if (it == null) return@Observer
//            try {
//                if (Parser.getOrderId(it) == FastSave.getInstance().getString(ORDER_ID, "")) {
//                    orderPaymentType = Parser.getPaymentType(it)
//                    isCash = when (orderPaymentType) {
//                        PaymentType.Cash -> true
//                        else -> false
//                    }
//                }
//            } catch (ex: Exception) {
//                Sentry.captureException(ex)
//            }
//
//        })
//    }
//
//    private fun observeUserOrderDeliveredConfirmation() {
//        model.userOrderDeliveredConfirmation.observe(viewLifecycleOwner, Observer {
//            try {
//                Log.d(TAG, "Socket: userOrderDeliveredConfirmation")
////            includeOrderPayWalletStatus.visibility = View.GONE
////            tvClientConfirmOrder.visibility = View.GONE
//                // load data again from server
//                isDeliveredToCustomer = true
//                mainActivityViewModel.getDriverStates(FastSave.getInstance().getString(ORDER_ID, ""))
//            } catch (e: Exception) {
//            }
//        })
//    }
//
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
//            (activity as MainActivity).navController!!.popBackStack()
//            (activity as MainActivity).navController!!.navigate(R.id.mainFragment, Bundle().apply {
//                putInt(ARG_SPECIFIC_MAIN_TAB, HomeTabs.RUNNING_ORDER)
//            })
//        })
//
//        FastSave.getInstance().saveObject(CLIENT_DATA, response)
//        if (orderType != SPECIAL_ORDER)
//            step_view_order_process.go(step!!, true)
//        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[0].toString()
//
//
//        orderProcessViewModel.receiveMessageResponse.observe(viewLifecycleOwner, Observer {
//            if (orderId.isNullOrEmpty() || it.isNullOrEmpty()) return@Observer
//            if (orderId!! == it) {
//                tv_number_of_messages_chat_order_process.visibility = View.VISIBLE
//                val numberOfMessages = tv_number_of_messages_chat_order_process.text.toString().toInt() + 1
//                tv_number_of_messages_chat_order_process.text = numberOfMessages.toString()
//            }
//        })
//
//
//        ib_call_driver_order_process.setOnClickListener(this)
//        btnOrderDetails.setOnClickListener(this)
//        ibIssueInvoice.setOnClickListener(this)
//        ib_chat_driver_order_process.setOnClickListener(this)
//        cancelOrderContainer.setOnClickListener(this)
//        tvGoogleMap.setOnClickListener(this)
//        btnChangeStatus.setOnClickListener(this)
//        iv_search_driver_loading.setOnClickListener(this)
//        btn_detect_location.setOnClickListener(this)
//        tvLocationName.setOnClickListener(this)
//        ivFloatingButton.setOnClickListener(this)
//        btn_cancel_order_order_process.setOnClickListener(this)
//        linearStoreGoogleMap.setOnClickListener(this)
//        linearClientGoogleMap.setOnClickListener(this)
//        tvCancelOrder.setOnClickListener(this)
//        ivIssueInvoice.setOnClickListener(this)
//        tvComplain.setOnClickListener(this)
//        btn_complain.setOnClickListener(this)
//        ivInfo.setOnClickListener(this)
//
//    }
//
//
//    override fun onClick(v: View?) {
//        when (v) {
//            ib_call_driver_order_process -> {
//                if (clientPhoneNumber != null)
//                    makeCall(this.requireActivity(), "" + clientPhoneNumber)
//            }
//
//            btnOrderDetails -> {
//                if (isAdded)
//                    if (isExpanded) {
//                        rvDetails.visibility = View.GONE
//                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
//                            setOrderDetailsVisibility(false)
//                        }
//                        isExpanded = false
//                    } else {
//                        rvDetails.visibility = View.VISIBLE
//                        if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
//                            setOrderDetailsVisibility(true)
//                        }
//                        isExpanded = true
//                    }
//            }
//
//            tvLocationName -> {
//                if (isExpanded) {
//                    rvDetails.visibility = View.GONE
//                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
//                        setOrderDetailsVisibility(false)
//                    }
//                    isExpanded = false
//                } else {
//                    rvDetails.visibility = View.VISIBLE
//                    if (extraStoreFee != NO_EXTRA_PRODUCT_ON_ROAD.toDouble()) {
//                        setOrderDetailsVisibility(true)
//                    }
//                    isExpanded = true
//                }
//            }
//
//            ibIssueInvoice -> {
//                if (NetworkingUtils.isNetworkConnected) {
//                    setIssueInvoice()
//                } else {
//                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                }
//            }
//
//
//            ib_chat_driver_order_process -> {
//                if (NetworkingUtils.isNetworkConnected) {
//                    /* if (SocketService.instance == null) {
//                         val customServiceIntent = Intent(activity, SocketService::class.java)
//                         ContextCompat.startForegroundService(requireActivity().baseContext, customServiceIntent)
//                         activity?.bindService(customServiceIntent, SocketService.mConnection, Context.BIND_AUTO_CREATE)
//                     }*/
//                    userData?.stepNumber = step!!
//                    args?.putSerializable(ARG_COURIER, userData)
//                    Navigation.findNavController(rootView).navigate(R.id.chatFragment, args)
//                } else {
//                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                }
//            }
//
//            ivIssueInvoice -> {
//                setIssueInvoice()
//            }
//            tvComplain -> {
//                if (orderNumber != null && orderId != null)
//                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType?.toInt()!!)
//            }
//            btn_complain -> {
//                try {
//                    mListener?.onOrderProcessFragmentInteract(orderNumber!!, orderId!!, orderType?.toInt()!!)
//                } catch (ex: KotlinNullPointerException) {
//                    Sentry.captureException(ex)
//                }
//            }
//
//            tvCancelOrder -> {
//                if (ivIssueInvoice.visibility == View.GONE) {
//                    cancelOrder()
//                } else {
//                    setIssueInvoice()
//                }
//            }
//
//            btn_cancel_order_order_process -> {
//                if (ivIssueInvoice.visibility == View.GONE) {
//                    cancelOrder()
//                }
//            }
//
//            linearClientGoogleMap -> {
//                if (!NetworkingUtils.isNetworkConnected) {
//                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                    return
//                }
//
//                try {
//                    if (response?.order != null)
//                        loadNavigationView("" + response?.order?.pickupLocation?.latitude,
//                                "" + response?.order?.pickupLocation?.longitude,
//                                "" + response?.order?.dropOffLocation?.latitude,
//                                "" + response?.order?.dropOffLocation?.longitude
//                                , requireActivity())
//                } catch (e: Exception) {
//                    Sentry.captureException(e)
//                }
//
//
//            }
//
//            linearStoreGoogleMap -> {
//                if (!NetworkingUtils.isNetworkConnected) {
//                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                    return
//                }
//
//                try {
//                    loadNavigationView("" + oldLocationLat,
//                            "" + oldLocationLong,
//                            "" + response?.order?.pickupLocation?.latitude,
//                            "" + response?.order?.pickupLocation?.longitude
//                            , requireActivity())
//                } catch (e: Exception) {
//                    Sentry.captureException(e)
//                }
//
//
//            }
//
//            tvGoogleMap -> {
//                if (NetworkingUtils.isNetworkConnected) {
//                    when {
//                        step < 2 -> {
//                            loadNavigationView("" + oldLocationLat,
//                                    "" + oldLocationLong,
//                                    "" + response?.order?.pickupLocation?.latitude,
//                                    "" + response?.order?.pickupLocation?.longitude
//                                    , requireActivity())
//                        }
//                        else -> {
//                            loadNavigationView("" +
//                                    response?.order?.pickupLocation?.latitude,
//                                    "" + response?.order?.pickupLocation?.longitude,
//                                    "" + response?.order?.dropOffLocation?.latitude,
//                                    "" + response?.order?.dropOffLocation?.longitude
//                                    , requireActivity())
//                        }
//                    }
//                } else {
//                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                }
//            }
//
//
//            btn_detect_location -> {
//                if (NetworkingUtils.isNetworkConnected)
//                    detectLocation()
//                else
//                    Toast.makeText(activity, requireActivity().getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//            }
//
//
//            btnChangeStatus -> {
//                if (NetworkingUtils.isNetworkConnected) {
//                    step++
//                    val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()
//                    changeDriverStatusCustomDialog.showDialog(requireActivity(), this)
//                    model.subscribeSocketError()
//                } else {
//                    Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                }
//            }
//
//
//            iv_search_driver_loading -> {
//                if (response?.user != null && response?.order != null)
//                    showDialogCall(response?.user)
//                else
//                    showDialogCall(response?.order?.buyerInfo)
//
//            }
//
//            ivFloatingButton -> {
//                when {
//                    cancelOrderContainer.visibility == View.GONE -> slideViewDownWithAlpha(cancelOrderContainer)
//                    else -> slideViewUpWithAlpha(cancelOrderContainer)
//                }
//            }
//
//            ivInfo -> {
//                ClientWalletInfoDialog(requireContext()).showDialog()
//            }
//        }
//    }
//
//    private fun showDialogCall(user: User?) {
//        val callDialog = InfoDialog(this)
//        callDialog.user = user
//        callDialog.showDialog(requireContext(), object : InfoDialog.UserDialogListener {
//            override fun onDialogDismissed() {
//            }
//
//            override fun onDialogConfirmed(phoneNumber: String) {
//                makeCall(requireActivity(), phoneNumber)
//            }
//        })
//    }
//
//
//    private fun setOrderDetailsVisibility(isVisible: Boolean) {
//        rvDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.solid_white_bg)
//        if (isVisible) {
//            extraStoreContainer.visibility = View.VISIBLE
//            rvExtraStoreItems.visibility = View.VISIBLE
//            tvProductsDummy.visibility = View.VISIBLE
//        } else {
//            extraStoreContainer.visibility = View.GONE
//            rvExtraStoreItems.visibility = View.GONE
//            tvProductsDummy.visibility = View.GONE
//        }
//    }
//
//    private fun setIssueInvoice() {
//        if (orderType == OrderType.MERCHANT.toString()){
//            startActivity(Intent(activity, OrderDetailsActivity::class.java)
//                    .putExtra(ORDER_ID, orderId))
//            return
//        }
//        when {
//            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE*/
//            !getInvoiceOfCurrentOrder() && (step == 2 || step == 3) ->
//                (activity as MainActivity).addFragment(PutPriceFragment.newInstance())
//
//            /*FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE*/
//            getInvoiceOfCurrentOrder() ->
//                startActivity(Intent(activity, OrderDetailsActivity::class.java)
//                        .putExtra(ORDER_ID, orderId))
//
//            else -> Toast.makeText(activity, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    private fun cancelOrder() {
//        if (NetworkingUtils.isNetworkConnected) {
//            val cancelOrderDialog = CancelOrderDialog()
//            cancelOrderDialog.showDialog(requireActivity(), object : CancelOrderDialog.ConfirmOrderCanclationListener {
//
//                override fun onConfirm(reason: OrderCancelReason, extra: String?) {
//
//                    if (isAdded) {
//                        val cancelOrder = CancelOrderModel()
//                        if (orderId != null)
//                            cancelOrder.orderId = orderId
//                        else
//                            cancelOrder.orderId = FastSave.getInstance().getString(ORDER_ID, "")
//                        if (!extra.isNullOrEmpty()) {
//                            cancelOrder.CancellationReasonDesc = extra
//                        }
//                        cancelOrder.cancellationReasonId = "" + reason.id
//
//                        model.sendCancelReason(cancelOrder)
//                        finishOrder()
//                        mListener?.onOrderProcessFragmentInteract()
//                    }
//                }
//            }, orderType?.toInt()!!, status)
//        } else {
//            Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    private fun observeDriverStateLiveData() {
//        mainActivityViewModel.mLDDriverStateResponse.observe(viewLifecycleOwner, Observer {
//
//            if (it == null) {
//                return@Observer
//            }
//
//            try {
//                if (it.response == null) {
//                    Toast.makeText(activity, getString(R.string.order_assigned_to_another_driver), Toast.LENGTH_SHORT).show()
//                    FastSave.getInstance().deleteValue(ORDER_ID)
//                    mListener?.onOrderProcessFragmentInteract()
//                    return@Observer;
//                }
//                if (it.response != null) {
//
//                    response = it.response
//                    userData = it.response
//
//                    isDeliveredToCustomer = it.response?.order?.isDelivered
//                    isPaid = it.response?.order?.isPaid
//                    orderPaymentType = it.response?.order?.paymentType
//                    isCash = when (orderPaymentType) {
//                        PaymentType.Cash -> true
//                        else -> false
//                    }
//                }
//                orderItems?.clear()
//                if (it.response?.order != null && it.response?.order?.items != null) {
//                    for (i in 0 until it.response?.order?.items?.size!!) {
//                        if (it.response?.order?.items?.get(i)?.extra!!) {
//
//                            extraStoresItems?.add(it.response?.order?.items?.get(i)!!)
//                        } else {
//
//                            orderItems?.add(it.response?.order?.items?.get(i)!!)
//                        }
//                    }
//                    initOrderDetailsList(orderItems)
//                    initExtraStoreOrderDetailsList(extraStoresItems)
//
//
//                    if (it.response?.user != null) {
//                        if (it.response?.user?.fullName != null)
//                            userName = it.response?.user?.fullName
//
//                        if (it.response?.user?.profilePictureUrl != null)
//                            userImage = it.response?.user?.profilePictureUrl
//
//                    } else {
//                        if (it.response?.order?.buyerInfo?.fullName != null)
//                            userName = response?.order?.buyerInfo?.fullName
//                        if (it.response?.order?.buyerInfo?.profilePictureUrl != null)
//                            userImage = response?.order?.buyerInfo?.profilePictureUrl
//                    }
//
//                    cv_info_process_order.visibility = View.GONE
//                    pickupItemLocation = LatLng(response?.order?.pickupLocation?.latitude!!,
//                            response?.order?.pickupLocation?.longitude!!)
//                    dropOffItemLocation = LatLng(response?.order?.dropOffLocation?.latitude!!,
//                            response?.order?.dropOffLocation?.longitude!!)
//                    extraStoreFee = response?.order?.extraStoreFee
//
//
//                    userId = response?.order?.buyerId
//                    orderType = response?.order?.orderType
//
//                    when {
//                        response?.order?.orderType == EXTRA_FEES -> {
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_dark_pink_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_darkpink)
//                            setStepsColors(R.color.dark_pink)
//                        }
//                        response?.order?.orderType == ORDER_PACKAGE -> {
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_international_orange_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered__international_yellow)
//                            setStepsColors(R.color.international_orange)
//                        }
//                        response?.order?.orderType == SPECIAL_ORDER -> {
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_selective_yellow_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_selective_yellow)
//                            setSpecialOrderStepsColors(R.color.selective_yellow)
//                            ibIssueInvoice.visibility = View.INVISIBLE
//                        }
//                        response?.order?.orderType == OrderType.MERCHANT.toString() -> {
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_merchant_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_merchant)
//                            setStepsColors(R.color.brightMaroon)
//                            includeOrderReady.visibility = View.VISIBLE
//                            tvStoreReceivableOrderReady.text = if (response?.order?.storeReceivables!! > 0) response?.order?.storeReceivables?.toString() else "0"
//                            FastSave.getInstance().saveInt(IS_ISSUE_INVOICED, TRUE)
//                        }
//
//                        response?.order?.orderType == OrderType.GROCERY.toString() -> {
//                            cv_info_process_order.visibility = View.VISIBLE
//                            tv_info_process_order.text = getString(R.string.order_from_nearest_gorcery)
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_grocery_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_gorcery)
//                            setStepsColors(R.color.dark_slate_blue)
//                        }
//                        response?.order?.orderType == OrderType.PHARMACY.toString() -> {
//                            cv_info_process_order.visibility = View.VISIBLE
//                            tv_info_process_order.text = getString(R.string.order_from_nearest_pharmacy)
//                            orderItemsContainer.background = ContextCompat.getDrawable(requireActivity(), R.drawable.order_process_pharmacy_header)
//                            btnOrderDetails.background = ContextCompat.getDrawable(requireActivity(), R.drawable.cornered_pharmacy)
//                            setStepsColors(R.color.mountain_meadow)
//                        }
//
//                    }
//
//
//                    status = response?.order?.orderStatus
//                    if (status!! <= 2) {
//                        finishOrder()
//                        mListener?.onOrderProcessFragmentInteract()
//                        return@Observer
//                    }
//
//                    orderId = response?.order?.id
//                    if (orderId == null) {
//                        orderId = FastSave.getInstance().getString(ORDER_ID, "")
//                    }
//
//                    orderPrice = ORDER_PRICE
//                    deliveryFee = DELIVERY_FEE
//                    if (it.response.order.extraFee != 0.0)
//                        extraFee = response?.order?.extraFee!!
//                    orderPrice = response?.order?.price.toString()
//                    deliveryFee = response?.order?.deliveryFee.toString()
//
//
//                    orderNumber = response?.order?.orderNumber
//                    (activity as
//                            MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response?.order?.orderNumber)
//
//
//                    if (orderPrice != ORDER_PRICE) {
//                        totalPrice = orderPrice?.toDouble()!! + deliveryFee?.toDouble()!! + extraFee!! + extraStoreFee!!
//                    } else {
//                        totalPrice = deliveryFee?.toDouble()!! + extraFee!! + extraStoreFee!!
//                    }
//
//                    //there is a discount
//                    if (response?.order?.deliveryFeeAfterDiscount != response?.order?.deliveryFee) {
//                        isThereDiscount = true
//                        deliveryFeeAfterDiscount = response?.order?.deliveryFeeAfterDiscount
//                        tv_order_cost_driver_process.text = (response?.order?.deliveryFee).toString().plus(" ").plus(getString(R.string.sar))
//                    } else {
//                        tv_order_cost_driver_process.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
//                        isThereDiscount = false
//                    }
//
//                    updateOrderStatusModel.orderId = response?.order?.id
//                    FastSave.getInstance().saveString(ORDER_ID, response?.order?.id)
//                    step = status!! - 2
//                    updateOrderStatusModel.status = status
////                Log.d(TAG, "Status " + updateOrderStatusModel.status)
////                Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
//
//                    if (orderType != SPECIAL_ORDER) {
//                        if (step < 4)
//                            step_view_order_process.go(step, true)
//                        else
//                            step_view_order_process.done(true)
//                    }
//
//                    orderStatus.postValue(step)
//                    orderStep.postValue(step)
//                    observeOrderDetails.postValue(response)
//
////                if (response.order.isPaid && step == 3) {
////                    ClientWalletInfoDialog(requireContext()).showDialog()
////                }
//
//                    if (isDeliveredToCustomer!!) {
//                        includeOrderPayWalletStatus.visibility = View.GONE
//                        tvClientConfirmOrder.visibility = View.VISIBLE
//                        cv_info_process_order.visibility = View.GONE
//                    } else if (isPaid!!) {
//                        when (orderPaymentType) {
//                            PaymentType.NWallet -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_wallet)
//                            else -> includeOrderPayWalletStatus.tvPaymentType.text = getString(R.string.client_pay_online_with_bank)
//                        }
//
//                        includeOrderPayWalletStatus.visibility = View.VISIBLE
//                        cv_info_process_order.visibility = View.GONE
//
//                    }
//
//
//                }
//            } catch (e: Exception) {
//
//            }
//
//        })
//    }
//
//
//    private fun setStepsColors(@ColorRes colorId: Int) {
//        step_view_order_process.state
//                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
//                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
//                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
//                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
//                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
//                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
//                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
//                .commit()
//    }
//
//    private fun setSpecialOrderStepsColors(@ColorRes colorId: Int) {
//        step_view_order_process.state
//                .stepsNumber(2)
//                .selectedStepNumberColor(ContextCompat.getColor(requireActivity(), R.color.white))
//                .selectedCircleColor(ContextCompat.getColor(requireActivity(), colorId))
//                .selectedTextColor(ContextCompat.getColor(requireActivity(), R.color.white))
//                .nextStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
//                .nextTextColor(ContextCompat.getColor(requireActivity(), R.color.darkgray))
//                .doneStepLineColor(ContextCompat.getColor(requireActivity(), colorId))
//                .doneCircleColor(ContextCompat.getColor(requireActivity(), colorId))
//                .commit()
//    }
//
//    private fun observeOrderStatusLiveData() {
//        orderStatus.observe(viewLifecycleOwner, Observer {
//            try {
//                if (it != null) {
//
//                    if (orderType != SPECIAL_ORDER) {
//                        if (it >= 2) {
//                            showIssuseInvoiceBtn()
//                        }
//                        if (it == 4) {
//                            if (NetworkingUtils.isNetworkConnected) {
//                                if (orderId.isNullOrEmpty())
//                                    mListener?.onOrderProcessFragmentInteractRate(FastSave.getInstance().getString(ORDER_ID, ""), userId!!, userName!!, userImage!!)
//                                else
//                                    mListener?.onOrderProcessFragmentInteractRate(orderId!!, userId!!, userName!!, userImage!!)
//
//                                finishOrder()
//                                mListener?.onOrderProcessFragmentInteract()
//
//                            } else
//                                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                        }
//                        try {
//                            if (orderType != EXTRA_FEES) {
//                                tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[it - 1].toString()
//                                btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[it - 1].toString()
//
//                            } else {
//                                tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[it - 1].toString()
//                                btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[it - 1].toString()
//                            }
//                        } catch (e: ArrayIndexOutOfBoundsException) {
//
//                        }
//
//                    } else {
//                        if (it == COMPLETE_ORDER) {
//                            if (NetworkingUtils.isNetworkConnected) {
//                                if (orderId.isNullOrEmpty())
//                                    mListener?.onOrderProcessFragmentInteractRate(FastSave.getInstance().getString(ORDER_ID, ""), userId!!, userName!!, userImage!!)
//                                else
//                                    mListener?.onOrderProcessFragmentInteractRate(orderId!!, userId!!, userName!!, userImage!!)
//
//                                finishOrder()
//                                mListener?.onOrderProcessFragmentInteract()
//
//                            } else
//                                Toast.makeText(activity, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                        }
//                        try {
//                            tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[it - 1].toString()
//                            btnChangeStatus.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[it - 1].toString()
//                        } catch (ex: ArrayIndexOutOfBoundsException) {
//                            Sentry.captureException(ex)
//                        }
//
//                    }
//                }
//            } catch (e: Exception) {
//
//            }
//        })
//    }
//
//    private fun showIssuseInvoiceBtn() {
//        ivIssueInvoice.visibility = View.VISIBLE
//        btn_cancel_order_order_process.setOnClickListener(null)
//        tvCancelOrder.text = getString(R.string.issuing_an_invoice)
//    }
//
//    private fun updateOrderState(isWithRestrictions: Boolean, isFromDashBoard: Boolean) {
////        val isIssuedInvoiced = FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0)
//        val isIssuedInvoiced = getInvoiceOfCurrentOrder()
//
//        if (isWithRestrictions && step == 3) {
//            if (!isIssuedInvoiced && orderPrice == ORDER_PRICE) {
//                step--
//                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
//                return
//            }
//        }
//
//
//        if (isWithRestrictions && step == 4) {
//            if (!isDeliveredToCustomer!!) {
//                if (!isCash!! || isPaid!!) {
//                    step--
//                    OrderAlertConfirmOrderDialog(requireContext()).showDialog()
//                    return
//                }
//
//            }
//
//            val isDriverInLocationRange = isDriverInRange(currentLatLng!!.latitude,
//                    currentLatLng!!.longitude, dropOffItemLocation?.latitude, dropOffItemLocation?.longitude)
//
//            if (!isDriverInLocationRange) {
//                step--
//                Log.d(TAG, "Step: " + step)
//                Toast.makeText(activity, getString(R.string.change_status_customer), Toast.LENGTH_SHORT).show()
//                return;
//            }
//
//            if (!isIssuedInvoiced && orderPrice == ORDER_PRICE) {
//                step--
//                (activity as MainActivity).addFragmentWithMargin(PutPriceFragment.newInstance())
//                return
//            }
//        }
//
//        if (!isDirectionDrawn!! && step > 2) {
//            if (isAdded && !isRemoving) {
//                try {
//                    map?.clear()
//                    mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
//                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
//                } catch (ex: KotlinNullPointerException) {
////                    e.printStackTrace()
//                    Sentry.captureException(ex)
//                }
//
//            }
//        }
//
//
//        if (orderType == EXTRA_FEES) {
//            if (step == 2) {
//                step++
////                moveToNextStep(step)
//            }
//        }
//
//        if (!isFromDashBoard && orderType != SPECIAL_ORDER) {
//            updateOrderStatusModel.status = step + 2
//            updateOrderStatusModel.orderId = response?.order?.id
////            Log.d(TAG, "Status " + updateOrderStatusModel.status)
////            Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
//            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
//        }
//
//        if (orderType == SPECIAL_ORDER && !isWithRestrictions && !isFromDashBoard) {
//
//            updateOrderStatusModel.status = COMPLETE_ORDER
//            updateOrderStatusModel.orderId = response?.order?.id
////            Log.d(TAG, "Status " + updateOrderStatusModel.status)
////            Log.d(TAG, "orderId " + updateOrderStatusModel.orderId)
//            model.sendMessage("UpdateOrderStatus", updateOrderStatusModel)
//        }
//
//        updateOrderStatusOnUI()
//    }
//
//    private fun updateOrderStatusOnUI() {
//        updateDriverLocation()
//        when {
//            orderType == EXTRA_FEES -> {
//                if (step == 3) {
//                    moveToNextStep(step)
//                } else {
//                    step_view_order_process.done(true)
//                    step = FINISH
//                }
//            }
//            orderType != SPECIAL_ORDER -> moveToNextStep(step)
//
//            else -> {
//                step_view_order_process.done(true)
//                step = COMPLETE_ORDER
//            }
//        }
//
//        if (ivIssueInvoice != null) {
//            showIssuseInvoiceBtn()
//        }
//        userData?.isDisableCancelOrder = true
//        orderStatus.postValue(step)
//    }
//
//    private fun observeSocketUpdateOrderStatus() {
//        model.orderStatusResponse.observe(viewLifecycleOwner, Observer {
//            return@Observer
//            Log.d(TAG, "Socket: Order updated")
//            step++
//            updateOrderState(false, true)
//        })
//    }
//
//    private fun observeSocketOrderClosedBySystem() {
//        model.closeOrderBySystemResponse.observe(viewLifecycleOwner, Observer {
//            try {
//                if (it) {
//                    sharedViewModel.orderCancelledBySystemLiveData.value = false
//                    doToast(requireContext(), getString(R.string.order_canceled_by_support))
//                    finishOrder()
//                    mListener?.onOrderProcessFragmentInteract()
//                }
//            } catch (e: Exception) {
//
//            }
//        })
//    }
//
//    private fun observeSocketError() {
//        model.socketErrorType.observe(viewLifecycleOwner, Observer {
//            if (it != null && it == DISALLOWED_OPERATION) {
//                Toast.makeText(activity, getString(R.string.operation_not_allowed), Toast.LENGTH_SHORT).show()
//                finishOrder()
//                mListener?.onOrderProcessFragmentInteract()
//            }
//        })
//    }
//
//    private fun observeDriverCurrentLocationUpdate() {
//        sharedViewModel.updatedLocationLiveData.observe(requireActivity(), Observer {
//            if (isAdded && it != null) {
//                currentLatLng = LatLng(it.latitude, it.longitude)
//                map?.clear()
//
//                when {
//                    step > 2 -> if (isAdded && !isRemoving && currentLatLng != null && dropOffItemLocation != null && map != null) {
//                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
//                        mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
//
//                        Log.d(TAG, "Current location is updated,Lat: "
//                                + currentLatLng!!.latitude
//                                + " Lng: "
//                                + currentLatLng!!.longitude
//                                + ","
//                                + " Step: " + step)
//
//                    }
//                    else -> if (isAdded && !isRemoving && currentLatLng != null && pickupItemLocation != null && map != null) {
//                        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
//                        mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, DROP_OFF_LOCATION_MARKER)
//
//                        Log.d(TAG, "Current location is updated,Lat: "
//                                + currentLatLng!!.latitude
//                                + " Lng: "
//                                + currentLatLng!!.longitude
//                                + ","
//                                + " Step: " + step)
//                    }
//                }
//            }
//        })
//    }
//
//    private fun observeIssueInvoiceUpdate() {
//        sharedViewModel.issueInvoicePriceLiveData.observe(requireActivity(), Observer {
//            if (isAdded && it != null) {
//                try {
//                    tvOrderPrice!!.text = (it.toDouble() + totalPrice!! - deliveryFeeAfterDiscount!!).toString().plus(" ").plus(getString(R.string.sar))
//                } catch (ex: Exception) {
//                    Sentry.captureException(ex)
//                }
//            }
//        })
//    }
//
//    private fun observeFCMOrderCancelledBySystem() {
//        sharedViewModel.orderCancelledBySystemLiveData.value = false
//        sharedViewModel.orderCancelledBySystemLiveData.observe(requireActivity(), Observer {
//            try {
//                if (isAdded && !isRemoving && it != null && it) {
//                    Log.d(TAG, "FCM order cancelled by system")
//                    doToast(requireContext(), getString(R.string.order_canceled_by_support))
//                    sharedViewModel.orderCancelledBySystemLiveData.removeObservers(requireActivity())
//                    finishOrder()
//                    mListener?.onOrderProcessFragmentInteract()
//                }
//            } catch (e: Exception) {
//
//            }
//        })
//    }
//
//    private fun initOrderDetailsList(orderItems: ArrayList<Item>?) {
//        rvDetails?.layoutManager = LinearLayoutManager(context)
//        orderDetailsAdapter = OrderDetailsAdapter(orderItems!!, requireActivity(), this,
//                orderType = response?.order?.orderType!!.toInt())
//        rvDetails?.adapter = orderDetailsAdapter
//    }
//
//    private fun initExtraStoreOrderDetailsList(orderItems: ArrayList<Item>?) {
//        rvExtraStoreItems?.layoutManager = LinearLayoutManager(context)
//        rvExtraStoreItems?.setHasFixedSize(false)
//
//
//        extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraStoresItems!!, requireContext(), this)
//        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
//    }
//
//    override fun onStop() {
//        super.onStop()
//        isDirectionDrawn = false
//    }
//
//    fun resetChatBadgeMessages() {
//        numberOfMessages = 0
//        tv_number_of_messages_chat_order_process.visibility = View.GONE
//        tv_number_of_messages_chat_order_process.text = "0"
//    }
//
//
//    fun setUi() {
//        tvLocationName.text = locationName
//        val orderNumber = tv_order_number_order_process.text.toString() + " " + orderId
//        tv_order_number_order_process.text = orderNumber
//        if (clientName != null)
//            tv_driver_name_process_order.text = clientName
//    }
//
//    override fun onAttach(activity: Context) {
//        super.onAttach(activity)
//        try {
//            mListener = activity as OrderProcessFragment.OnOrderProcessFragmentInteract?
//        } catch (ex: ClassCastException) {
////            throw ClassCastException(activity.toString() + " must implement OnOrderProcessFragmentInteract")
//            Sentry.captureException(ex)
//        }
//    }
//
//
//    private fun moveToNextStep(status: Int) {
//        try {
//            val orderStaus = status
//            step_view_order_process.go(orderStaus, true)
//
//            when {
//                orderType != SPECIAL_ORDER && orderType != EXTRA_FEES -> if (orderStaus < 5) {
//                    tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_steps)[orderStaus - 1].toString()
//                    btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_steps)[orderStaus - 1].toString()
//                }
//                orderType == EXTRA_FEES -> {
//                    if (orderStaus < 5) {
//                        tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.arr_order_service_steps)[orderStaus].toString()
//                        btnChangeStatus.text = requireContext().resources.getStringArray(R.array.btn_arr_order_service_steps)[orderStaus].toString()
//                    }
//                }
//                else -> if (status < 5) {
//                    tv_on_way_to_client.text = requireContext().resources.getStringArray(R.array.special_order_arr_order_steps)[orderStaus - 1].toString()
//                    btnChangeStatus.text = requireContext().resources.getStringArray(R.array.special_btn_arr_order_steps)[orderStaus - 1].toString()
//                }
//
//            }
//
//        } catch (ex: NullPointerException) {
////            e.printStackTrace()
//            Sentry.captureException(ex)
//        }
//    }
//
//    override fun onMapReady(googleMap: GoogleMap) {
//        map = googleMap
//        setMapStyle(map!!, requireActivity(), TAG)
//
//        addMapMarker()
//        Log.d(TAG, "Order Process update driver location")
//        updateDriverLocation()
//        map?.setInfoWindowAdapter(MapCustomInfoWindowAdapter(activity))
//        map?.setOnInfoWindowClickListener(this)
//
//
//        // map.mapType = GoogleMap.MAP_TYPE_NORMAL
//
//        oldLocationLat = easyWayLocation.latitude
//        oldLocationLong = easyWayLocation.longitude
//
//
//        orderStep.observe(viewLifecycleOwner, Observer {
//            if (it != null) {
//                try {
//                    when {
//                        step >= 3 ->
//                            if (NetworkingUtils.isNetworkConnected && isAdded) {
//                                try {
//                                    map?.clear()
//                                    addMapMarker()
//                                    //   getDirections(pickupItemLocation!!, dropOffItemLocation!!,requireActivity(), map)
//                                    mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
//                                } catch (e: KotlinNullPointerException) {
//                                    e.printStackTrace()
//                                }
//                            }
//
//                        else -> {
//                            if (NetworkingUtils.isNetworkConnected && isAdded && pickupItemLocation != null) {
//                                map?.clear()
//                                addMapMarker()
//                                //  getDirections(currentLocation, pickupItemLocation!!,requireActivity(), map)
//                                mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, PICKUP_LOCATION_MARKER)
//                            }
//                        }
//                    }
//                } catch (ex: NullPointerException) {
////                    e.printStackTrace()
//                    Sentry.captureException(ex)
//                }
//            }
//        })
//    }
//
//
//    private fun addMapMarker() {
//        //add marker
//        currentLatLng = LatLng(easyWayLocation?.latitude,
//                easyWayLocation?.longitude)
//        mapMarker = placeCustomMarkerOnMap(currentLatLng!!, 1, map!!, requireActivity(), R.drawable.ic_shgardi_current_location, CURRENT_LOCATION_MARKER)
//        map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
//    }
//
//    private fun updateDriverLocation() {
//        SignalRService.instance?.sendMessage(UPDATE_DRIVER_LOCATION,
//                SendDriverLocationModel().apply {
//                    location = Location().apply {
//                        latitude = easyWayLocation?.latitude
//                        longitude = easyWayLocation?.longitude
//                    }
//                    orderId = FastSave.getInstance().getString(ORDER_ID, "")
//                })
//    }
//
//
//    private fun setUiData() {
//        updateOrderStatusModel.orderId = response?.order?.id
//
//        locationName = response?.order?.pickupLocationDetails
//
//        orderPrice = if (response?.price == null)
//            response?.order?.price.toString()
//        else
//            response?.price.toString()
//
//        if (response?.order?.deliveryFee != null)
//            deliveryFee = response?.order?.deliveryFee.toString()
//
//        pickupItemLocation = LatLng(response?.order?.pickupLocation?.latitude!!, response?.order?.pickupLocation?.longitude!!)
//        dropOffItemLocation = LatLng(response?.order?.dropOffLocation?.latitude!!, response?.order?.dropOffLocation?.longitude!!)
//
//
//        if (response?.order?.buyerInfo != null) {
//            clientName = response?.order?.buyerInfo?.fullName
//
//            clientPhoneNumber = response?.order?.buyerInfo?.phoneNumber
////            Log.d(TAG, clientPhoneNumber)
//
//            if (response?.order?.buyerInfo != null && response?.order?.buyerInfo?.profilePictureUrl != null && response?.order?.buyerInfo?.profilePictureUrl?.isNotEmpty()!!) {
//
////                val options = RequestOptions()
////                        .override(100, 100)
////                        .placeholder(R.drawable.profile_default_image)
//
//                setImage(imageBaseUrl + response?.order?.buyerInfo?.profilePictureUrl, iv_search_driver_loading, requireContext())
////                Glide
////                        .with(requireActivity())
////                        .load(imageBaseUrl + response.order.buyerInfo.profilePictureUrl)
////                        .apply(options)
////                        .into(iv_search_driver_loading)
//            }
//        }
//
//        setUi()
//    }
//
//    override fun onResume() {
//        super.onResume()
//        (activity as MainActivity).setFloatingButtonVisibility(false)
//        (activity as MainActivity).showOrHideNotificationButton(true)
//
//        if (orderNumber != null) {
//            (activity as MainActivity).setToolbarTitle(getString(R.string.app_name) + "#" + response?.order?.orderNumber)
//        } else {
//            (activity as MainActivity).setToolbarTitle(getString(R.string.app_name))
//        }
//        if (!hasLocationPermissions(requireActivity())) {
//            ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), REQUEST_CODE_LOCATION_PERMISSON)
//        } else
//            easyWayLocation.beginUpdates()
//
//        if (step >= 2) {
//            showIssuseInvoiceBtn()
//        }
//
//
//    }
//
//    override fun onPause() {
//        // stop location updates (saves battery)
//        easyWayLocation.endUpdates()
//        resetChatBadgeMessages()
//        super.onPause()
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        job?.cancel()
//    }
//
//
//    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
//        when (requestCode) {
//            REQUEST_CODE_LOCATION_PERMISSON ->
//                // If request is cancelled, the result arrays are empty.
//                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                    easyWayLocation.beginUpdates()
//                    lati = easyWayLocation.latitude
//                    longi = easyWayLocation.longitude
//
//                }
//
//        }
//    }
//
//    @SuppressLint("MissingPermission")
//    private fun detectLocation() {
//        if (activity != null) {
//            if (step >= 3) {
//                if (isAdded) {
//                    try {
//                        map?.clear()
//                        addMapMarker()
//                        mapMarker = placeCustomMarkerOnMap(dropOffItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_user, DROP_OFF_LOCATION_MARKER)
//                    } catch (e: KotlinNullPointerException) {
//                        e.printStackTrace()
//                    }
//                }
//            } else {
//                if (NetworkingUtils.isNetworkConnected && isAdded && pickupItemLocation != null) {
//                    map?.clear()
//                    addMapMarker()
//                    mapMarker = placeCustomMarkerOnMap(pickupItemLocation!!, 1, map!!, requireActivity(), R.drawable.bitmap_store_new, PICKUP_LOCATION_MARKER)
//                }
//            }
//        }
//    }
//
//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        when (requestCode) {
//            LOCATION_SETTING_REQUEST_CODE ->
//                easyWayLocation.onActivityResult(resultCode)
//        }
//    }
//
//    fun getInvoiceOfCurrentOrder(): Boolean {
//        if (multipleInvoices.containsKey(FastSave.getInstance().getString(ORDER_ID, ""))) {
//            return multipleInvoices.getValue(FastSave.getInstance().getString(ORDER_ID, ""))
//        }
//        return false
//    }
//
//}

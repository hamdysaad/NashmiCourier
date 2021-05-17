//package com.mnasat.nashmi.courier.ui.activity.order_details
//
//import android.annotation.SuppressLint
//import android.content.Context
//import android.content.Intent
//import android.content.pm.PackageManager
//import android.location.Criteria
//import android.location.Location
//import android.location.LocationListener
//import android.location.LocationManager
//import android.os.Bundle
//import android.util.Log
//import android.view.View
//import android.widget.Toast
//import androidx.core.content.ContextCompat
//import androidx.lifecycle.MutableLiveData
//import androidx.lifecycle.Observer
//import androidx.lifecycle.ViewModelProviders
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.bumptech.glide.Glide
//import com.google.android.gms.maps.CameraUpdateFactory
//import com.google.android.gms.maps.GoogleMap
//import com.google.android.gms.maps.OnMapReadyCallback
//import com.google.android.gms.maps.SupportMapFragment
//import com.google.android.gms.maps.model.LatLng
//import com.mnasat.nashmi.courier.R
//import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
//import com.mnasat.nashmi.courier.data.Order
//import com.mnasat.nashmi.courier.data.OrderStatus
//import com.mnasat.nashmi.courier.data.OrderType
//import com.mnasat.nashmi.courier.data.PaymentType
//import com.mnasat.nashmi.courier.model.IntegrationSettings
//import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
//import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
//import com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails
//import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
//import com.mnasat.nashmi.courier.revamp.order.OrderModel
//import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
//import com.mnasat.nashmi.courier.revamp.order.put_price.PutPriceFragment
//import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
//import com.mnasat.nashmi.courier.ui.activity.main.MainActivityViewModel
//import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
//import com.mnasat.nashmi.courier.utilis.*
//import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkNetworkPermission
//import com.squareup.picasso.Picasso
//import kotlinx.android.synthetic.main.activity_order_details.*
//import kotlinx.android.synthetic.main.close_order_toolbar.*
//import kotlinx.android.synthetic.main.total_details_card.*
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.async
//import kotlinx.coroutines.launch
//import org.koin.androidx.viewmodel.ext.android.viewModel
//import java.math.BigDecimal
//import kotlin.math.abs
//
//const val USER_CURRENT_LOCATION_TYPE = 1
//const val INVOICE_NOT_ISSUED = "-1.0"
//const val PICKUP_LOCATION_MARKER = 2
//const val DROP_OFF_LOCATION_MARKER = 3
//const val EXTRA_FEES = "3"
//const val SPECIAL_ORDER = "4"
//const val ORDER_PACKAGE = "2"
//const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"
//
//class OrderDetailsActivity :
//        BaseActivity(),
//        OnMapReadyCallback,
//        LocationListener,
//        View.OnClickListener,
//        OrderDetailsAdapter.OnItemClickListener {
//    override fun onOrderDetailsItemClick(pos: Int) {
//
//    }
//
//    override fun onClick(v: View?) {
//        when (v) {
//            ibCall -> {
//                if (phoneNumber != null)
//                    makeCall(this, phoneNumber ?: "")
//            }
//            btnCloseOrder -> finish()
//            //new
//            layout_order_price -> {
//                checkOrderPriceState()
//            }
//            image_view_billing -> {
//                handelBillingImageClicked()
//            }
//            ivBack -> finish()
//
//        }
//    }
//
//    private fun handelBillingImageClicked() {
//        if (isImageInvoiced) {
//            startActivity(Intent(this, PhotoViewActivity::class.java)
//                    .putExtra(PHOTO_URL, orderingURL.plus(issueInvoiceImage)))
//        }
//    }
//
//    private fun checkOrderPriceState() {
//        when {
//            (!viewModel.isInvoiseIssued()) && ((orderStatus?.minus(2)) == 2 || (orderStatus?.minus(2)) == 3) -> {
//                fragmentContainer.visibility = View.VISIBLE
//                scrollView.visibility = View.GONE
//                supportFragmentManager.beginTransaction().add(R.id.fragmentContainer, PutPriceFragment.newInstance(orderId)).addToBackStack("").commit()
//            }
//            (viewModel.isInvoiseIssued()) -> Toast.makeText(this, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()
//
//            else -> Toast.makeText(this, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
//        }
//    }
//
//    override fun onLocationChanged(location: Location) {
//        lastLocation = location
//        lastLocationLiveData.postValue(location)
//    }
//
//    override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {
//
//    }
//
//    override fun onProviderEnabled(provider: String) {
//
//    }
//
//    override fun onProviderDisabled(provider: String) {
//
//    }
//
//    /* common vars in 2 apis */
//
//    //    var invoiceImageUrl: String? = ""
//    var orderType: Int? = 0
//    private var storeId: String? = ""
//    var deliveryFee: Double? = 0.0
//    var dropOffGeoLocation: String? = ""
//    var pickupGeoLocation: String? = ""
//    var profilePictureUrl: String? = ""
//    var orderStatus: Int? = 0
//    var orderNumber: String? = ""
//    var phoneNumber: String? = ""
//    var fullName: String? = ""
//    var rate: Double? = 0.0
//    var price: Double? = -1.0
//    var extraStoreFee: Double? = 0.0
//    var extraFee: Double? = 0.0
//    var distance: Double? = 0.0
//    var pickupLat: Double? = 0.0
//    var pickupLng: Double? = 0.0
//    var dropoffLat: Double? = 0.0
//    var dropoffLng: Double? = 0.0
//    var paymentType: Int? = 0
//    var deliveryFeeAfterDiscount: Double? = 0.0
//    var promoCode: String? = ""
//    var promoCodeId: String? = ""
//    var storeDiscount: Float? = 0f
//    var promoDiscount: Float? = 0f
//    var shgardiDebt: Float? = 0f
//    var storeReceivables: Double? = 0.0
//    var notes: String? = ""
//    var finalTotal: Double? = 0.0
//    val orderProcessViewModel by viewModel<OrderProcessViewModel>()
//
//    private var issueInvoiceImage = ""
//
//    var isRunning = false
//
//    private lateinit var orderId: String
//    private var clientLatLng: LatLng? = null
//    private var storeLatLng: LatLng? = null
//    private val TAG = OrderDetailsActivity::class.java.simpleName
//    private var locationManager: LocationManager? = null
//    private var locationProvider: String? = null
//    private var lastLocation: Location? = null
//    private val lastLocationLiveData = MutableLiveData<Location>()
//    private var map: GoogleMap? = null
//    private var orderResponse: com.mnasat.nashmi.courier.model.old_order_details.Response? = null
//    private var getDriveOrderState: GetDriverOrderStatesResponse? = null
//    private var orderDetailsAdapter: OrderDetailsAdapter? = null
//    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
//    private lateinit var viewModel: OrderDetailsViewModel
//    private var isImageInvoiced = false
//    private var storeLocationLiveData = MutableLiveData<LatLng?>()
//    private var clientLocationLiveData = MutableLiveData<LatLng?>()
//    private var imageBaseUrlIdentity = NetworkConstants.getBaseUrl() + "identity/"
//    private var imageBaseUrlInvoiceImages = NetworkConstants.getBaseUrl() + "ordering/"
//    private var extraStoresItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()
//    private var extraStoresItemsNew: ArrayList<Item> = ArrayList()
//    private var orderItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()
//    private var orderItemsNew: ArrayList<Item> = ArrayList()
//    private var settings: com.mnasat.nashmi.courier.model.settingsResponse.Response? = com.mnasat.nashmi.courier.model.settingsResponse.Response()
//    val mainActivityViewModel: MainActivityViewModel by viewModel()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        intent?.getStringExtra(ORDER_ID)?.let {
//            if (it.isNullOrEmpty()) onBackPressed()
//            orderId = it
//        }
//
//        setContentView(R.layout.activity_order_details)
//
//        val mapFragment = this.supportFragmentManager
//                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
//
//
//        viewModel = ViewModelProviders.of(this).get(OrderDetailsViewModel::class.java)
//
//        lastLocationLiveData.observe(this, Observer {
//            detectLocation(false)
//        })
//
//        observeDropOffUpdated()
//
//        mainActivityViewModel.mLDDriverStateResponse.observe(this@OrderDetailsActivity, Observer {
//
//            hideDialogLoading()
//
//            if (it?.response == null)
//                return@Observer
//
//
//            getDriveOrderState = it
//            if (it.response?.order != null && it.response?.order?.invoiceImageUrl != null && it.response.order.invoiceImageUrl.isNotEmpty()) {
//                issueInvoiceImage = it.response.order.invoiceImageUrl
//
//                val fullPath = imageBaseUrlInvoiceImages + issueInvoiceImage
//
//                //Setting the InvoiceImage
//                Glide.with(applicationContext).load(fullPath)
////                            .placeholder(R.drawable.placeholder_order_image)
//                        .into(image_view_billing)
//                isImageInvoiced = true
//
//            } else {
//                layout_invoice_image_container.visibility = View.GONE
//            }
//            assignVarsRunning(it)
//
//            setUserData()
//
//        })
//
//        viewModel.oldOrderDetailsLiveData.observe(this, Observer {
//            hideDialogLoading()
//            if (it != null) {
//
//                assignVarsOld(it)
//                orderResponse = it.response
//                if (it?.response?.order != null && it?.response?.order?.invoiceImageUrl != null && it.response.order.invoiceImageUrl.isNotEmpty()) {
//                    issueInvoiceImage = it.response.order.invoiceImageUrl
//                    val fullPath = imageBaseUrlInvoiceImages + issueInvoiceImage
//
//                    //Setting the InvoiceImage
//                    Glide.with(applicationContext).load(fullPath)
////                            .placeholder(R.drawable.placeholder_order_image)
//                            .into(image_view_billing)
//
//                    isImageInvoiced = true
//                    layout_invoice_image_container.visibility = View.VISIBLE
//
//                } else {
//                    //hiding the invoice image container
//                    layout_invoice_image_container.visibility = View.GONE
//
//                }
//                setUserData()
//            }
//        })
//        viewModel.oldOrderDetailsError.observe(this, Observer {
//            hideDialogLoading()
//            doToast(this@OrderDetailsActivity, it)
//        })
//
//        headerContainer.requestFocus()
//        mapFragment.getMapAsync(this)
//        ibCall.setOnClickListener(this)
//        btnCloseOrder.setOnClickListener(this)
//        ivBack.setOnClickListener(this)
//
////        tvOrderPrice.setOnClickListener(this)
////        ivOrderPrice.setOnClickListener(this)
////        layout_order_price.setOnClickListener(this)
//        image_view_billing.setOnClickListener(this)
//
//
//        val userDataIntent = intent
//        if (userDataIntent != null) {
//            /*  if (userDataIntent.getSerializableExtra(ARG_COURIER) != null) {
//
//                  if (NetworkingUtils.isNetworkConnected) {
//                      if (userDataIntent.getBooleanExtra(IS_RUNNING, false)) {
//                          Log.d("TestingIsRunning", "arg courier true " + userDataIntent.getBooleanExtra(IS_RUNNING, false).toString())
//                          showDialogLoading()
//                          mainActivityViewModel.getDriverStates((userDataIntent.getSerializableExtra(ARG_COURIER) as Response).order.id)
//                      } else {
//                          Log.d("TestingIsRunning", "arg courier false " + userDataIntent.getBooleanExtra(IS_RUNNING, false).toString())
//
//                          showDialogLoading()
//                          viewModel.getOldOrdersDetails((userDataIntent.getSerializableExtra(ARG_COURIER) as Response).order.id)
//                      }
//
//  //                        setUserData()
//                      // todo call new order details
//
//
//                  } else {
//                      Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                  }
//
//
//              } else */ if (userDataIntent.getStringExtra(ORDER_ID) != null) {
//
//                val orderId = userDataIntent.getStringExtra(ORDER_ID)
//                isRunning = userDataIntent.getBooleanExtra(IS_RUNNING, false)
//                if (NetworkingUtils.isNetworkConnected)
//                    if (isRunning) {
//                        Log.d("TestingIsRunning", "order id true " + userDataIntent.getBooleanExtra(IS_RUNNING, false).toString())
//
//                        showDialogLoading()
//                        mainActivityViewModel.getDriverStates(orderId!!)
//                    } else {
//                        Log.d("TestingIsRunning", "order id false " + userDataIntent.getBooleanExtra(IS_RUNNING, false).toString())
//
//                        showDialogLoading()
//                        viewModel.getOldOrdersDetails(orderId!!)
//                    }
//                else {
//                    Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
//                }
//            }
//        }
//
//
//    }
//
//    private fun observeDropOffUpdated() {
//        orderProcessViewModel.orderDropOffUpdated.observe(this@OrderDetailsActivity, Observer {
//            if (it == orderId)
//                refreshOrder()
//        })
//    }
//
//    override fun onMapReady(googleMap: GoogleMap?) {
//        map = googleMap
//        checkNetworkPermission(this)
//        initMap()
//
//        try {
//            locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
//            locationProvider = locationManager?.getBestProvider(Criteria(), false)
//            locationProvider?.let { locationManager?.requestLocationUpdates(it, 1, 10f, this) }
//            lastLocation = locationProvider?.let { locationManager!!.getLastKnownLocation(it) }
//        } catch (e: Exception) {
//        }
//
//    }
//
//
//    private fun initListItems(items: ArrayList<Item>) {
//       /* rvMainItems?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
//        orderDetailsAdapter = OrderDetailsAdapter(items, this,
//                orderType!!)
//        rvMainItems?.adapter = orderDetailsAdapter*/
//    }
//
//
//    private fun initExtraStoreOrderDetailsList(extraStoresItems: ArrayList<Item>) {
//       /* rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
//        extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraStoresItems, this, this)
//        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter*/
//    }
//
//
//    private fun assignVarsRunning(response: GetDriverOrderStatesResponse?) {
//        try {
//
//            orderType = response?.response?.order?.orderType?.toInt()
//            pickupGeoLocation = response?.response?.order?.pickupGeoLocation
//            dropOffGeoLocation = response?.response?.order?.dropOffGeoLocation
//            storeId = response?.response?.order?.store?.id
//            deliveryFee = response?.response?.order?.deliveryFee
//
//            profilePictureUrl = response?.response?.order?.buyerInfo?.profilePictureUrl
//            orderStatus = response?.response?.order?.orderStatus
//            orderNumber = response?.response?.order?.orderNumber
//            phoneNumber = response?.response?.order?.buyerInfo?.phoneNumber
//            fullName = response?.response?.order?.buyerInfo?.fullName
//            rate = response?.response?.order?.buyerInfo?.rate
//            price = response?.response?.order?.price
//
//            extraStoreFee = response?.response?.order?.extraStoreFee
//            extraFee = response?.response?.order?.extraFee
//            distance = response?.response?.order?.distance
//            pickupLat = response?.response?.order?.pickupLocation?.latitude
//            pickupLng = response?.response?.order?.pickupLocation?.longitude
//            dropoffLat = response?.response?.order?.dropOffLocation?.longitude
//            dropoffLng = response?.response?.order?.dropOffLocation?.longitude
//            paymentType = response?.response?.order?.paymentType
//            deliveryFeeAfterDiscount = response?.response?.order?.deliveryFeeAfterDiscount
//            promoCode = response?.response?.order?.promoCode
//            promoCodeId = response?.response?.order?.promoCodeId
//            storeDiscount = response?.response?.order?.storeDiscount
//            promoDiscount = response?.response?.order?.promoDiscount
//            shgardiDebt = response?.response?.order?.shgardiDebt
//            storeReceivables = response?.response?.order?.storeReceivables
//            notes = response?.response?.order?.notes
//            finalTotal = response?.response?.order?.finalTotal
//
//        } catch (e: Exception) {
//
//        }
//    }
//
//    private fun assignVarsOld(response: OldOrderDetails?) {
//        try {
//            orderType = response?.response?.order?.orderType
//            pickupGeoLocation = response?.response?.order?.pickupGeoLocation
//            dropOffGeoLocation = response?.response?.order?.dropOffGeoLocation
//            storeId = response?.response?.order?.storeId
//
//            deliveryFee = response?.response?.order?.deliveryFee
//            profilePictureUrl = response?.response?.user?.profilePictureUrl
//            orderStatus = response?.response?.order?.orderStatus
//            orderNumber = response?.response?.order?.orderNumber
//            phoneNumber = response?.response?.user?.phoneNumber
//            fullName = response?.response?.user?.fullName
//            rate = response?.response?.user?.rate
//            price = response?.response?.order?.price
//            extraStoreFee = response?.response?.order?.extraStoreFee
//            extraFee = response?.response?.order?.extraFee
//            distance = response?.response?.order?.distance
//            pickupLat = response?.response?.order?.pickupLocation?.latitude
//            pickupLng = response?.response?.order?.pickupLocation?.longitude
//            dropoffLat = response?.response?.order?.dropOffLocation?.longitude
//            dropoffLng = response?.response?.order?.dropOffLocation?.longitude
//            paymentType = response?.response?.order?.paymentType
//            deliveryFeeAfterDiscount = response?.response?.order?.deliveryFeeAfterDiscount
//            storeReceivables = response?.response?.order?.storeReceivables
//            notes = response?.response?.order?.notes
//            finalTotal = response?.response?.order?.finalTotal
//
//        } catch (e: Exception) {
//
//        }
//    }
//
//    @SuppressLint("SetTextI18n")
//    private fun setUserData() {
//
////        getSettingsIfOrderIntegration()
//
//        //Setting the pickup location initially
//        setPickupText()
//
//        hideViewsIfOrderExtraOrSpecial()
//
//        //maximiaing the height of dashed separator view from/to
//        //in case of the textPickUp lines 3
//        handleLinesOfTvPickup()
//
//        setTvOrderStatus()
//
//        //Setting the order number
//        setTvOrderNumber()
//
//        //user image, name and rating
//        setUserNameAndRate()
//
//        setUserProfilePicture()
//
//        //destination
//        setTvDistenation()
//
//        //old
//        setPriceOld()
//        //new
//        checkIfPriceEqualsMinus(price)
//
//
//        setDistance()
//
//        setExtraFees()
//
//        //new
//        setTvDeliveryFee()
//
//        setStoreAndUserLocation()
//
//        //Showing up the extraStore recyclerView if list is not empty
//        setExtraStore()
//
//        setPayemntText(paymentType)
//
//        //there is a discount - new
//        setDiscounts()
//
//        //Handling notes view for all types - old and new
//        setNotesText()
//
//
//        inflateOrderItemsFinal()
//
//
//        //the total after discount - final total
//        setTotalAfterDiscount()
//
//        //the first total
//        //Adding the sub total for the deliveryPrice + extreFees
////        setSubTotalText()
//
//        //handling the toggling among old/new invoice
//        handleOrderMerchant()
//
//
//    }
//
//    private fun setDiscounts() {
//
////        val discount = getDeliveryFeeDiff()
//        var discount = shgardiDebt ?: round(
//
//                (deliveryFee?.toFloat() ?: 0f) - ((promoDiscount
//                        ?: 0f).plus(deliveryFeeAfterDiscount?.toFloat() ?: 0f)),
//                2
//        ).toFloat()
//
//
//
//        setPromoDiscount()
//
//        setShgardiDebt(discount)
//
//        showAmountWillBeAdded((promoDiscount ?: 0f).plus(discount))
//
//        if (orderType in listOf(OrderType.INTEGRATION, OrderType.SYSTEM_INTEGRATION_CASH_SILENT , OrderType.SYSTEM_INTEGRATION_CASH)) {
//
//            layout_order_price?.visibility = View.GONE
//            layout_shgardi_debt?.visibility = View.GONE
//            layout_delivery_fees_container?.visibility = View.GONE
//        }
//
//        if (orderType in listOf(OrderType.SYSTEM_INTEGRATION, OrderType.SYSTEM_INTEGRATION_SILENT)) {
//            // layout_delivery_fees_container?.visibility = View.GONE
//            showAmountWillBeAdded((deliveryFee?.toFloat() ?: 0f).minus(finalTotal?.toFloat() ?: 0f))
//        }
//        /*if (orderType in listOf(OrderType.SYSTEM_INTEGRATION, OrderType.SYSTEM_INTEGRATION_SILENT) && finalTotal == 0.0) {
//           // layout_delivery_fees_container?.visibility = View.GONE
//            layout_order_price?.visibility = View.GONE
//
//        }*/
//
//
//
//        if ((orderType == OrderType.FOOD && (paymentType in listOf(PaymentType.NWallet, PaymentType.Bank))))
//            showAmountWillBeAdded(((deliveryFee ?: 0.0) + (extraFee ?: 0.0)).toFloat())
//
//        /*if(orderType == OrderType.SYSTEM_INTEGRATION){
//            layout_shgardi_debt?.visibility = View.GONE
//            layout_promo_container?.visibility = View.GONE
//
//        }*/
//
//    }
//
//    private fun setShgardiDebt(discount: Float) {
//
//        if (((orderType in listOf(
//                        OrderType.SYSTEM_INTEGRATION,
//                        OrderType.SYSTEM_INTEGRATION_SILENT,
//                        OrderType.SYSTEM_INTEGRATION_CASH,
//                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT))
//
//                        && (price ?: 0.0) <= 0.0 || (finalTotal ?: 0.0) <= 0.0)
//
//                || (orderType == OrderType.SYSTEM_INTEGRATION_CASH)
//                || (orderType in listOf(OrderType.SYSTEM_INTEGRATION, OrderType.SYSTEM_INTEGRATION_SILENT) && paymentType == PaymentType.Cash)
//                || (orderType == OrderType.MERCHANT && storeDiscount ?: 0f > 0f)
//                || (orderType == OrderType.FOOD && (paymentType in listOf(PaymentType.NWallet, PaymentType.Bank)))) {
//
//            layout_shgardi_debt.visibility = View.GONE
//
//            return
//        }
//
//        if (discount != 0f) {
//            tvShgardiDebt.text = (-discount).toString()
//
//            layout_shgardi_debt.visibility = View.VISIBLE
//
//        } else
//            layout_shgardi_debt.visibility = View.GONE
//
//    }
//
//
//    private fun getDeliveryFeeDiff(): Float {
//        return try {
//            round(deliveryFee?.minus(deliveryFeeAfterDiscount ?: 0.0)?.toFloat()
//                    ?: 0.0f, 2).toFloat()
//        } catch (e: Exception) {
//            0f
//        }
//    }
//
//
//    private fun inflateOrderItemsFinal() {
//        if (isRunning)
//            inflateOrderItemsNew()
//        else
//            inflateOrderItems()
//    }
//
//    private fun handleLinesOfTvPickup() {
//        tvPickUp.post {
//            val lineCount: Int = tvPickUp.lineCount
//            when (lineCount) {
//                1 -> {
//                    separator_one_line.visibility = View.VISIBLE
//                    separator_two_lines.visibility = View.GONE
//                    separator_three_lines.visibility = View.GONE
//
//                }
//                2 -> {
//                    separator_one_line.visibility = View.GONE
//                    separator_two_lines.visibility = View.VISIBLE
//                    separator_three_lines.visibility = View.GONE
//
//                }
//                3 -> {
//                    separator_one_line.visibility = View.GONE
//                    separator_two_lines.visibility = View.GONE
//                    separator_three_lines.visibility = View.VISIBLE
//
//                }
//            }
//
//        }
//    }
//
//    private fun setPickupText() {
//        if (orderType == OrderType.GROCERY) {
//            tvPickUp.text = getString(R.string.nearest_grocery)
//            return
//        }
//
//        if (orderType == OrderType.PHARMACY) {
//            tvPickUp.text = getString(R.string.nearest_pharmacy)
//            return
//        }
//
//        tvPickUp.text = pickupGeoLocation
//    }
//
//    @Suppress("IMPLICIT_CAST_TO_ANY")
//    private fun setSubTotalText() {
//        /*var orderPrice = price
//        if (orderPrice == -1.0) {
//            orderPrice = 0.0
//        }
//        var totalAfterDiscount = ""
//        when (orderType) {
//            OrderType.INTEGRATION -> totalAfterDiscount = ((finalTotal ?: 0.0) + (settings?.value
//                    ?: 0.0)).toString()
//            OrderType.MERCHANT -> {
//                if (isLatLngEmptyOrNull(LatLng(dropoffLat ?: 0.0, dropoffLng ?: 0.0))) {
//                    totalAfterDiscount = getString(R.string.to_be_determined)
//                    fees_currency7.visibility = View.GONE
//                    text_view_sub_total.text = totalAfterDiscount
//
//                } else {
//                    totalAfterDiscount = ((orderPrice ?: 0.0) +
//                            (extraStoreFee ?: 0.0) +
//                            (deliveryFee ?: 0.0) +
//                            (if (promoCodeId != null || promoCode != null) 0.0
//                            else
//                                (-(getDeliveryFeeDiff() ?: 0.0))) +
//                                        (extraFee ?: 0.0)).toString()
//                    fees_currency7.visibility = View.VISIBLE
//
//                    text_view_sub_total.text = totalAfterDiscount
//
//                }
//
//            }
//            else -> {
//                totalAfterDiscount = ((orderPrice ?: 0.0) +
//                        (extraStoreFee ?: 0.0) +
//                        (deliveryFee ?: 0.0) +
//                        (if (promoCodeId != null || promoCode != null) 0.0
//                        else
//                            (-(getDeliveryFeeDiff() ?: 0.0))) +
//                        (extraFee ?: 0.0)).toString()
//                fees_currency7.visibility = View.VISIBLE
//                text_view_sub_total.text = totalAfterDiscount
//            }
//        }
//*/
//
////                        orderResponse!!.order.femaleFee
//
//    }
//
//    private fun setTotalAfterDiscount() {
//        if (isLatLngEmptyOrNull(LatLng(dropoffLat ?: 0.0, dropoffLng
//                        ?: 0.0)) && orderType == OrderType.MERCHANT) {
//            text_view_total_after_discount.text = getString(R.string.to_be_determined)
//            text_view_total_after_discount.textSize = 16f
//            fees_currency9.visibility = View.GONE
//        } else {
//            text_view_total_after_discount.text = finalTotal.toString()
//            text_view_total_after_discount.textSize = 14f
//            fees_currency9.visibility = View.VISIBLE
//        }
//    }
//
//    private fun handleOrderMerchant() {
//        if (orderType == OrderType.MERCHANT) {
//            layout_total_after_discount.visibility = View.VISIBLE
//
////                    layout_fees_container_merchant.visibility = View.VISIBLE
//
//            if (storeDiscount ?: 0f > 0f) {
//                layout_store_discount.visibility = View.VISIBLE
//                layout_shgardi_debt.visibility = View.GONE
//            }
//            layout_total_after_discount.visibility = View.VISIBLE
//            tv_store_discount.text = "- " + storeDiscount?.toString()
//
//
//            layout_cash_to_store.visibility = View.VISIBLE
//            if (isLatLngEmptyOrNull(LatLng(dropoffLat ?: 0.0, dropoffLng
//                            ?: 0.0)) && orderType == OrderType.MERCHANT) {
//                tv_cash_to_store.text = getString(R.string.to_be_determined)
//                fees_currency15.visibility = View.GONE
//            } else {
//                tv_cash_to_store.text = storeReceivables.toString()
//                fees_currency15.visibility = View.VISIBLE
//            }
//
//
////                    if (orderResponse?.order != null) {
////                        tv_store_discount.text = if (orderResponse?.order?.storeDiscount != 0.0) orderResponse?.order?.storeDiscount.toString() else ""
////                    }
//        } else {
////                    layout_fees_container_merchant.visibility = View.GONE
//            layout_store_discount.visibility = View.GONE
//            layout_cash_to_store.visibility = View.GONE
//
//        }
//    }
//
//    private fun setTvDeliveryFee() {
//        if (deliveryFee == 0.0) {
//            tv_deliveryFees.text = getString(R.string.to_be_determined)
//            fees_currency4.visibility = View.GONE
//        } else {
//            tv_deliveryFees.text = deliveryFee.toString()
//            fees_currency4.visibility = View.VISIBLE
//        }
//    }
//
//    private fun setTvOrderNumber() {
//        tvOrderNumber.text = orderNumber
//    }
//
//    private fun setTvOrderStatus() {
//        when (orderStatus) {
//            OrderStatus.ASSIGNING_DRIVER -> {
//                tv_order_status.text = getString(R.string.order_assiging)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//            OrderStatus.CANCELED -> {
//                tv_order_status.text = getString(R.string.order_cancelled)
//                image_order_status.setImageResource(R.drawable.ic_error_red)
//            }
//
//            OrderStatus.CANCELED_BY_SYSTEM -> {
//                tv_order_status.text = getString(R.string.order_cancelled_by_system)
//                image_order_status.setImageResource(R.drawable.ic_error_red)
//            }
//
//            OrderStatus.DELIVERING -> {
//                tv_order_status.text = getString(R.string.order_delivering)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//
//            OrderStatus.SUBMITTED -> {
//                tv_order_status.text = getString(R.string.order_submit)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//
//            OrderStatus.DELIVERED -> {
//                tv_order_status.text = getString(R.string.order_delivered)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//
//            OrderStatus.PICKING_UP -> {
//                tv_order_status.text = getString(R.string.order_picking_up)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//
//            OrderStatus.DRIVER_ASSIGNED -> {
//                tv_order_status.text = getString(R.string.order_assigned_to_another_driver2)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//            else -> {
//                tv_order_status.text = getString(R.string.order_assigned_to_another_driver2)
//                image_order_status.setImageResource(R.drawable.vector_delivered)
//            }
//
//        }
//    }
//
//    private fun setUserProfilePicture() {
//        if (profilePictureUrl != null && profilePictureUrl?.isNotEmpty() == true) {
//            val fullPath = imageBaseUrlIdentity + profilePictureUrl
//            Picasso.get().load(fullPath).into(ivUserPhoto)
//        }
//    }
//
//    private fun setUserNameAndRate() {
//        if (fullName != null) {
//            tvName.text = fullName
//            val rating = round(rate?.toFloat()
//                    ?: 0.0f, 1).toString()
//            rateBar_rate.rating = rating.toFloat()
//
//        }
//    }
//
//    private fun setTvDistenation() {
//        tvDestination.text = if (isLatLngEmptyOrNull(LatLng(dropoffLat ?: 0.0, dropoffLng
//                        ?: 0.0))) getString(R.string.to_be_determined) else dropOffGeoLocation
//
//    }
//
//    private fun setDistance() {
//        var calculatedPlaceDistance: BigDecimal? = null
//
//        if (distance != null) {
//            calculatedPlaceDistance = round(distance?.toFloat() ?: 0.0f, 2)
//
//            //is gone yet - According to
//            tv_distance_from.text = calculatedPlaceDistance.toString()
//                    .plus(" ")
//                    .plus(getString(R.string.km))
//
//            tv_distance_to.text = calculatedPlaceDistance.toString()
//                    .plus(" ")
//                    .plus(getString(R.string.km))
//
//        }
//    }
//
//    private fun setPriceOld() {
//        if (price == null || price == INVOICE_NOT_ISSUED.toDouble()) {
//            if (orderStatus in Order.ASSIGNING_DRIVER..Order.Delivering) {
//                showAddInvoice()
//            } else {
//                showPrice(0.0)
//            }
//
//        } else {
//            showPrice(price)
//        }
//    }
//
//
//    private fun setExtraFees() {
//        if (extraFee ?: 0.0 > 0.0) {
//            layout_extra_fees_container.visibility = View.VISIBLE
////                    tvExtraFees.text = orderResponse!!.order.extraFee.toString().plus(" ").plus(getString(R.string.sar))
//            text_extra_fees.text = extraFee.toString()
//        }
//
//    }
//
//    private fun setStoreAndUserLocation() {
//        storeLatLng = LatLng(pickupLat ?: 0.0,
//                pickupLng ?: 0.0)
//        clientLatLng = LatLng(dropoffLat ?: 0.0,
//                dropoffLng ?: 0.0)
//
//        storeLocationLiveData.postValue(storeLatLng)
//        clientLocationLiveData.postValue(clientLatLng)
//    }
//
//    private fun setExtraStore() {
//        if (extraStoreFee.toString() != NO_EXTRA_PRODUCT_ON_ROAD) {
//            //new
//            text_view_extra_items.visibility = View.VISIBLE
//            rvExtraStoreItems.visibility = View.VISIBLE
//            tv_extra_store_fees.text = extraStoreFee.toString()
//            text_view_extra_items.visibility = View.VISIBLE
//            layout_extra_order_fees_container.visibility = View.VISIBLE
//        }
//    }
//
//    private fun setPromoDiscount() {
//
//
//        if (promoDiscount != null && (promoDiscount ?: 0f) > 0f) {
//            //show promo discount
//
//            layout_promo_container.visibility = View.VISIBLE
//            layout_total_after_discount.visibility = View.VISIBLE
//
//            val discount = promoDiscount ?: 0.0f
//
//            if (orderType != OrderType.SYSTEM_INTEGRATION)
//                text_view_promo_code.text = discount.toString()
//
////            showAmountWillBeAdded(discount.toString())
//
//
//        } else //hide promo discount
//            layout_promo_container.visibility = View.GONE
//
//
//        /* if ((promoCode != null || promoCodeId != null) && (orderType !in listOf(OrderType.MERCHANT, OrderType.INTEGRATION))) {
// //                    tvCashRequirment.visibility = View.VISIBLE
//             layout_promo_container.visibility = View.VISIBLE
//             layout_total_after_discount.visibility = View.VISIBLE
// //                    tvSubtotal.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
//
//
//             val discount = round(deliveryFee?.minus(deliveryFeeAfterDiscount ?: 0.0)?.toFloat() ?: 0.0f, 2).toFloat()
//
//             if (orderType != OrderType.SYSTEM_INTEGRATION)
//                 text_view_promo_code.text = discount.toString()
//
//             showAmountWillBeAdded(discount.toString())
//
//
// //                    text_view_promo_code.text = (discount).toString()
//         }*/
//
//        /*if(orderType == OrderType.FOOD) {
//            layout_promo_container.visibility = View.GONE
//            layout_sub_total.visibility = View.GONE
//        }*/
//    }
//
//    private fun showAmountWillBeAdded(value: Float?) {
//
//        if (value?.compareTo(0f) == 0) return
//
//        val valueText = abs(value ?: 0f)
//        cl_amount_added.visibility = View.VISIBLE
//
//
//        /*  if (orderType in listOf(OrderType.SYSTEM_INTEGRATION, OrderType.SYSTEM_INTEGRATION_SILENT) && (price
//                          ?: 0.0) > 0.0 && paymentType == PaymentType.Cash) {
//              will_be_added_to_wallet.text = "${getString(R.string.fee_will_removed_from_wallet_part1)} $valueText ${getString(R.string.sar)} ${getString(R.string.fee_will_removed_from_wallet_part2)}"
//              return
//          }*/
//
//        will_be_added_to_wallet.text = if (value ?: 0f > 0f)
//            "${getString(R.string.fee_will_added_to_wallet_part1)} $valueText ${getString(R.string.sar)} ${getString(R.string.fee_will_added_to_wallet_part2)}"
//        else
//            "${getString(R.string.fee_will_removed_from_wallet_part1)} $valueText ${getString(R.string.sar)} ${getString(R.string.fee_will_removed_from_wallet_part2)}"
//
//    }
//
//    private fun setNotesText() {
//        if (notes != null && notes?.isNotEmpty() == true) {
//            text_view_notes.text = notes
//        } else
//            text_view_notes.text = getString(R.string.no_notes)
//    }
//
//    private fun inflateOrderItems() {
//        extraStoresItems.clear()
//        orderItems.clear()
//       /* if (orderResponse?.order?.items != null) {
//            for (i in orderResponse?.order?.items?.indices!!) {
//                if (orderResponse?.order?.items?.get(i)?.isExtra == true) {
//                    extraStoresItems.add(orderResponse?.order?.items?.get(i)!!)
//                } else {
//                    orderItems.add(orderResponse?.order?.items?.get(i)!!)
//                }
//            }
//            initListItems(mapOldItems(orderItems) as ArrayList<Item>)
//            initExtraStoreOrderDetailsList(mapOldItems(extraStoresItems) as ArrayList<Item>)
//        }*/
//    }
//
//    private fun inflateOrderItemsNew() {
//        extraStoresItemsNew.clear()
//        orderItemsNew.clear()
//        if (getDriveOrderState?.response?.order?.items != null) {
//            for (i in getDriveOrderState?.response?.order?.items?.indices!!) {
//                if (getDriveOrderState?.response?.order?.items?.get(i)?.isExtra == true) {
//                    extraStoresItemsNew.add(getDriveOrderState?.response?.order?.items?.get(i)!!)
//                } else {
//                    getDriveOrderState?.response?.order?.items?.get(i)?.itemDetailsModel =
//                            Parser.parseItemDetails(getDriveOrderState?.response?.order?.items?.get(i)?.itemDetail
//                                    ?: "")
//                    orderItemsNew.add(getDriveOrderState?.response?.order?.items?.get(i)!!)
//                }
//            }
//            initListItems(orderItemsNew)
//            initExtraStoreOrderDetailsList(extraStoresItemsNew)
//        }
//    }
//
//
//    @SuppressLint("SetTextI18n")
//    private fun checkIfPriceEqualsMinus(price: Double?) {
//        //Setting the price 0.00 if it equals -1
//
//        /* if (orderType == OrderType.SERVE || orderType == OrderType.PACKAGE) {
//             layout_order_price?.visibility = View.GONE
//             return
//         }
//
//         if (orderType == OrderType.INTEGRATION) {
//             tv_order_price.text = finalTotal.toString()
//             return
//         }
//
//         if (price ?: 0.0 <= -1.0) {
//             tv_order_price.text = getString(R.string.to_be_determined)
//             fees_currency.visibility = View.GONE
//
//         } else {
//             tv_order_price.text = price.toString()
//             fees_currency.visibility = View.VISIBLE
//
//         }*/
//
//
//    }
//
//
//    private fun setPayemntText(paymentType: Int?) {
//        //new
//        when (paymentType) {
//            PaymentType.Cash -> text_view_payment_method.text = getString(R.string.paid_with_cash2)
//            PaymentType.NWallet -> text_view_payment_method.text = getString(R.string.paid_with_wallet2)
//            PaymentType.Online -> text_view_payment_method.text = getString(R.string.paid_with_bank2)
//            else -> text_view_payment_method.text = getString(R.string.paid_with_cash2)
//        }
//
//    }
//
//    fun mapOldItems(oldItems: MutableList<com.mnasat.nashmi.courier.model.old_order_details.Item>): MutableList<Item> {
//        val newItems: MutableList<Item> = mutableListOf()
//        oldItems.forEach {
//            val item = Item()
//            item.quantity = it.quantity
//            item.name = it.name
//            item.extra = it.isExtra
//            item.fromCatalog = it.isFromCatalog
//            item.imageUrl = it.imageUrl
//            newItems.add(item)
//        }
//
//        return newItems
//    }
//
//    fun mapNewItems(oldItems: MutableList<Item>): MutableList<com.mnasat.nashmi.courier.model.old_order_details.Item> {
//        val newItems: MutableList<com.mnasat.nashmi.courier.model.old_order_details.Item> = mutableListOf()
//        oldItems.forEach {
//            val item = com.mnasat.nashmi.courier.model.old_order_details.Item()
//            item.quantity = it.quantity
//            item.name = it.name
//            item.isExtra = it.extra
//            item.isFromCatalog = it.fromCatalog
//            item.imageUrl = it.imageUrl
//            newItems.add(item)
//        }
//
//        return newItems
//    }
//
//    private fun showPrice(number: Double?) {
//
//        if (orderType == OrderType.SERVE || orderType == OrderType.PACKAGE) {
//            layout_order_price?.visibility = View.GONE
//            return
//        }
//
//        if (orderType == OrderType.INTEGRATION) {
//            tv_order_price.text = finalTotal.toString()
//            return
//        }
//
//
//        if (price ?: 0.0 <= -1.0) {
//            tv_order_price.text = getString(R.string.to_be_determined)
//            fees_currency.visibility = View.GONE
//
//        } else {
//            tv_order_price.text = price.toString()
//            fees_currency.visibility = View.VISIBLE
//
//        }
//
//
//
//        //new
//        layout_order_price.isEnabled = false
//        tv_set_order_price.setTextColor(ContextCompat.getColor(this, R.color.outerspace))
////        tv_order_price.text = number?.toString()
//        /*if (number == 0.0) {
//            tv_order_price.text = getString(R.string.to_be_determined)
//            fees_currency.visibility = View.GONE
//        } else {*/
//        tv_order_price.text = if ((price ?: 0.0) < 0.0) getString(R.string.paid) else price.toString()
//        fees_currency.visibility = View.VISIBLE
//        //   }
//
//        if (orderType == OrderType.FOOD && (paymentType in listOf(PaymentType.NWallet, PaymentType.Bank))) {
//            tv_order_price.text = getString(R.string.order_paid_accept_it)
//            layout_total_after_discount.visibility = View.GONE
//            fees_currency.visibility = View.GONE
//        }
//
//        if (OrderModel(paymentType = paymentType
//                        ?: PaymentType.Cash, orderType = orderType, price = price).shouldShowPaid()) {
//            tv_order_price.text = getString(R.string.paid)
//            fees_currency.visibility = View.GONE
//        }else
//            tv_order_price.text = price?.toString()
//
//        if (orderType in listOf(OrderType.SYSTEM_INTEGRATION,
//                        OrderType.SYSTEM_INTEGRATION_CASH,
//                        OrderType.SYSTEM_INTEGRATION_SILENT,
//                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT)
//                && (paymentType in listOf(PaymentType.NWallet, PaymentType.Online) && finalTotal ?: 0.0 <= 0.0))
//
//            layout_total_after_discount.visibility = View.GONE
//    }
//
//    private fun showAddInvoice() {
//        layout_order_price.isEnabled = true
//    }
//
//    private fun hideViewsIfOrderExtraOrSpecial() {
//        if (orderType.toString() == EXTRA_FEES || orderType.toString() == SPECIAL_ORDER) {  //new
//            tv_deliver_fees.text = getString(R.string.service_fees)
//            layout_order_price.visibility = View.GONE
//            layout_sub_total.visibility = View.GONE
//            cl_amount_added.visibility = View.GONE
//            layout_extra_fees_container.visibility = View.GONE
//        }
//    }
//
//
//    override fun onBackPressed() {
//        super.onBackPressed()
//        finish()
//    }
//
//    fun removeFragment(fragment: androidx.fragment.app.Fragment) {
//        fragmentContainer.visibility = View.GONE
//        scrollView.visibility = View.VISIBLE
//        supportFragmentManager.beginTransaction().remove(fragment).commit()
//    }
//
//
//    private fun initMap() {
//        map?.uiSettings?.isCompassEnabled = false
//        map?.uiSettings?.isZoomControlsEnabled = false
//        map?.uiSettings?.isScrollGesturesEnabled = false
//        map?.uiSettings?.setAllGesturesEnabled(false)
//        setMapStyle(map!!, this, TAG)
//
//        storeLocationLiveData.observe(this, Observer {
//            if (it != null) {
//                placeCustomMarkerOnMap(storeLatLng!!, USER_CURRENT_LOCATION_TYPE, map!!, this, R.drawable.ic_store, PICKUP_LOCATION_MARKER)
//                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(storeLatLng, 15f))
//            }
//        })
//
//        clientLocationLiveData.observe(this, Observer {
//            if (it != null) {
//                placeCustomMarkerOnMap(clientLatLng!!, USER_CURRENT_LOCATION_TYPE, map!!, this, R.drawable.ic_client, DROP_OFF_LOCATION_MARKER)
//                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(clientLatLng, 15f))
//
//            }
//        })
//    }
//
//    private fun detectLocation(animateCamera: Boolean) {
//        if (lastLocation != null) {
//            map?.clear()
//            val currentLatLng = LatLng(lastLocation?.latitude ?: 0.0, lastLocation?.longitude
//                    ?: 0.0)
//            if (animateCamera)
//                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
//            else
//                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
//        }
//    }
//
//
//    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
//        when (requestCode) {
//            REQUEST_NETWORK_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                onMapReady(map)
//            }
//            REQUEST_CALL_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
//                if (phoneNumber != null)
//                    makeCall(this, phoneNumber.toString())
//            }
//        }
//    }
//
//    fun refreshOrder() {
//        if (isRunning)
//            mainActivityViewModel.getDriverStates(orderId)
//        else
//            viewModel.getOldOrdersDetails(orderId)
//    }
//}

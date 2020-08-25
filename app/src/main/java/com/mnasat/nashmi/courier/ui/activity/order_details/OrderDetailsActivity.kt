package com.mnasat.nashmi.courier.ui.activity.order_details

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.Order
import com.mnasat.nashmi.courier.data.OrderStatus
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.data.PaymentType
import com.mnasat.nashmi.courier.model.IntegrationSettings
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.order.order_process.OrderProcessViewModel
import com.mnasat.nashmi.courier.revamp.order.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkNetworkPermission
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_order_details.*
import kotlinx.android.synthetic.main.close_order_toolbar.*
import kotlinx.android.synthetic.main.total_details_card.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.math.BigDecimal

const val USER_CURRENT_LOCATION_TYPE = 1
const val INVOICE_NOT_ISSUED = "-1.0"
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val EXTRA_FEES = "3"
const val SPECIAL_ORDER = "4"
const val ORDER_PACKAGE = "2"
const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"

class OrderDetailsActivity :
        BaseActivity(),
        OnMapReadyCallback,
        LocationListener,
        View.OnClickListener,
        OrderDetailsAdapter.OnItemClickListener {
    override fun onOrderDetailsItemClick(pos: Int) {

    }

    override fun onClick(v: View?) {
        when (v) {
            ibCall -> {
                if (orderResponse?.user != null && orderResponse?.user?.phoneNumber != null)
                    makeCall(this, orderResponse?.user!!.phoneNumber)
            }
            btnCloseOrder -> finish()
            //new
            layout_order_price -> {
                checkOrderPriceState()
            }
            image_view_billing -> {
                handelBillingImageClicked()
            }
            ivBack -> finish()

        }
    }

    private fun handelBillingImageClicked() {
        if (isImageInvoiced) {
            startActivity(Intent(this, PhotoViewActivity::class.java)
                    .putExtra(PHOTO_URL, orderingURL.plus(issueInvoiceImage)))
        }
    }

    private fun checkOrderPriceState() {
        when {
            (!viewModel.isInvoiseIssued())
                    && orderResponse?.order != null
                    && ((orderResponse?.order!!.orderStatus - 2) == 2 || (orderResponse?.order!!.orderStatus - 2) == 3)
            -> {
                fragmentContainer.visibility = View.VISIBLE
                scrollView.visibility = View.GONE
                supportFragmentManager.beginTransaction().add(R.id.fragmentContainer, PutPriceFragment.newInstance(orderId)).addToBackStack("").commit()
            }
            (viewModel.isInvoiseIssued()) -> Toast.makeText(this, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()

            else -> Toast.makeText(this, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onLocationChanged(location: Location?) {
        lastLocation = location
        lastLocationLiveData.postValue(lastLocation)
    }

    override fun onStatusChanged(provider: String, status: Int, extras: Bundle) {

    }

    override fun onProviderEnabled(provider: String) {

    }

    override fun onProviderDisabled(provider: String) {

    }

    private lateinit var orderId: String
    private var clientLatLng: LatLng? = null
    private var storeLatLng: LatLng? = null
    private val TAG = OrderDetailsActivity::class.java.simpleName
    private var locationManager: LocationManager? = null
    private var locationProvider: String? = null
    private var lastLocation: Location? = null
    private val lastLocationLiveData = MutableLiveData<Location>()
    private var map: GoogleMap? = null
    private var orderResponse: com.mnasat.nashmi.courier.model.old_order_details.Response? = null
    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
    private lateinit var viewModel: OrderDetailsViewModel
    private var isImageInvoiced = false
    private var issueInvoiceImage = ""
    private var storeLocationLiveData = MutableLiveData<LatLng>()
    private var clientLocationLiveData = MutableLiveData<LatLng>()
    private var imageBaseUrlIdentity = NetworkConstants.getBaseUrl() + "identity/"
    private var imageBaseUrlInvoiceImages = NetworkConstants.getBaseUrl() + "ordering/"
    private var extraStoresItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()
    private var orderItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()
    private val orderProcessViewModel by viewModels<OrderProcessViewModel>()
    private var settings: com.mnasat.nashmi.courier.model.settingsResponse.Response? = com.mnasat.nashmi.courier.model.settingsResponse.Response()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        intent?.getStringExtra(ORDER_ID)?.let {
            if (it.isNullOrEmpty()) onBackPressed()
            orderId = it
        }

        setContentView(R.layout.activity_order_details)

        val mapFragment = this.supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment


        viewModel = ViewModelProviders.of(this).get(OrderDetailsViewModel::class.java)
        lastLocationLiveData.observe(this, Observer {
            detectLocation(false)
        })
        observeSettings()

        viewModel.oldOrderDetailsLiveData.observe(this, Observer {
            if (it != null) {
                orderResponse = it.response
                if (it?.response?.order != null && it?.response?.order?.invoiceImageUrl != null && it.response.order.invoiceImageUrl.isNotEmpty()) {
                    issueInvoiceImage = it.response.order.invoiceImageUrl
                    val fullPath = imageBaseUrlInvoiceImages + issueInvoiceImage

                    //Setting the InvoiceImage
                    Glide.with(applicationContext).load(fullPath)
//                            .placeholder(R.drawable.placeholder_order_image)
                            .into(image_view_billing)

                    isImageInvoiced = true
                    layout_invoice_image_container.visibility = View.VISIBLE

                } else {
                    //hiding the invoice image container
                    layout_invoice_image_container.visibility = View.GONE

                }
                setUserData()
            }
        })
        viewModel.oldOrderDetailsError.observe(this, Observer {
            doToast(this@OrderDetailsActivity, it)
        })

        headerContainer.requestFocus()
        mapFragment.getMapAsync(this)
        ibCall.setOnClickListener(this)
        btnCloseOrder.setOnClickListener(this)
        ivBack.setOnClickListener(this)

//        tvOrderPrice.setOnClickListener(this)
//        ivOrderPrice.setOnClickListener(this)
//        layout_order_price.setOnClickListener(this)
        image_view_billing.setOnClickListener(this)


        val userDataIntent = intent
        if (userDataIntent != null) {
            if (userDataIntent.getSerializableExtra(ARG_COURIER) != null) {
                if (orderResponse != null && orderResponse?.order != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        viewModel.getOldOrdersDetails((userDataIntent.getSerializableExtra(ARG_COURIER) as Response).order.id)
//                        setUserData()
                    } else {
                        Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                }

            } else if (userDataIntent.getStringExtra(ORDER_ID) != null) {
                val orderId = userDataIntent.getStringExtra(ORDER_ID)
                if (NetworkingUtils.isNetworkConnected)
                    viewModel.getOldOrdersDetails(orderId!!)
                else {
                    Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                }
            }
        }


    }

    private fun observeSettings() {

        viewModel.settingsLiveData.observe(this@OrderDetailsActivity, Observer {
            if (it?.response == null) return@Observer

            CoroutineScope(Dispatchers.Main).launch {
                async {
                    settings = it.response?.first {
                        it.type == IntegrationSettings.CourierFixedDeliveryFees
                    }
                }.await()
                async {
                    tv_deliveryFees.text = settings?.value
                    layout_delivery_fees_discount.visibility = View.VISIBLE
                    tv_delivery_fee_discount.text = "- " + settings?.value
                    layout_total_after_discount.visibility = View.VISIBLE
                    val totalAfterDiscount =
                            orderResponse!!.order.price +
                                    orderResponse!!.order.extraStoreFee +
                                    settings?.value?.toDouble()!! +
//                        orderResponse!!.order.femaleFee +
                                    orderResponse!!.order.extraFee
                    text_view_sub_total.text = totalAfterDiscount.toString()

                }.await()
            }


        })
        viewModel.settingsError.observe(this@OrderDetailsActivity, Observer {
            doToast(this@OrderDetailsActivity, getString(it))
        })
    }

    override fun onMapReady(googleMap: GoogleMap?) {
        map = googleMap
        checkNetworkPermission(this)
        initMap()

        try {
            locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
            locationProvider = locationManager?.getBestProvider(Criteria(), false)
            locationManager?.requestLocationUpdates(locationProvider, 1, 10f, this)
            lastLocation = locationManager!!.getLastKnownLocation(locationProvider)
        } catch (e: Exception) {
        }

    }


    private fun initListItems(items: ArrayList<Item>) {
        rvMainItems?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        orderDetailsAdapter = OrderDetailsAdapter(items, this, this,
                orderResponse!!.order.orderType)
        rvMainItems?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList(extraStoresItems: ArrayList<Item>) {
        rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
        extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraStoresItems, this, this)
        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
    }

    @SuppressLint("SetTextI18n")
    private fun setUserData() {

        try {
            if (orderResponse?.order?.orderType == OrderType.INTEGRATION) {
                viewModel.getSettings(orderResponse?.order?.storeId
                        ?: "", IntegrationSettings.CourierFixedDeliveryFees)
            }

            //Setting the pickup location initially
            tvPickUp.text = orderResponse!!.order.pickupGeoLocation

            if (orderResponse != null) {
                if (orderResponse?.order != null && orderResponse?.order?.orderType != null) {
                    when {
                        orderResponse!!.order.orderType.toString() == EXTRA_FEES -> {
                            hideViews()
                        }
                        orderResponse!!.order.orderType.toString() == ORDER_PACKAGE -> {

                        }

                        orderResponse!!.order.orderType.toString() == SPECIAL_ORDER -> {
                            hideViews()
                        }


                        orderResponse!!.order.orderType == OrderType.GROCERY -> {
                            //overwrite pickup location inCaseOf
                            tvPickUp.text = getString(R.string.nearest_grocery)

                        }
                        orderResponse!!.order.orderType == OrderType.PHARMACY -> {
                            //overwrite pickup location inCaseOf
                            tvPickUp.text = getString(R.string.nearest_pharmacy)

                        }
                    }
                }

                //maximiaing the height of dashed separator view from/to
                //in case of the textPickUp lines 3
                tvPickUp.post({
                    val lineCount: Int = tvPickUp.lineCount
                    when (lineCount) {
                        1 -> {
                            separator_one_line.visibility = View.VISIBLE
                            separator_two_lines.visibility = View.GONE
                            separator_three_lines.visibility = View.GONE

                        }
                        2 -> {
                            separator_one_line.visibility = View.GONE
                            separator_two_lines.visibility = View.VISIBLE
                            separator_three_lines.visibility = View.GONE

                        }
                        3 -> {
                            separator_one_line.visibility = View.GONE
                            separator_two_lines.visibility = View.GONE
                            separator_three_lines.visibility = View.VISIBLE

                        }
                    }

                })

                when (orderResponse?.order?.orderStatus) {
                    OrderStatus.ASSIGNING_DRIVER -> {
                        tv_order_status.text = getString(R.string.order_assiging)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }
                    OrderStatus.CANCELED -> {
                        tv_order_status.text = getString(R.string.order_cancelled)
                        image_order_status.setImageResource(R.drawable.ic_error_red)
                    }

                    OrderStatus.CANCELED_BY_SYSTEM -> {
                        tv_order_status.text = getString(R.string.order_cancelled_by_system)
                        image_order_status.setImageResource(R.drawable.ic_error_red)
                    }

                    OrderStatus.DELIVERING -> {
                        tv_order_status.text = getString(R.string.order_delivering)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }

                    OrderStatus.SUBMITTED -> {
                        tv_order_status.text = getString(R.string.order_submit)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }

                    OrderStatus.DELIVERED -> {
                        tv_order_status.text = getString(R.string.order_delivered)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }

                    OrderStatus.PICKING_UP -> {
                        tv_order_status.text = getString(R.string.order_picking_up)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }

                    OrderStatus.DRIVER_ASSIGNED -> {
                        tv_order_status.text = getString(R.string.order_assigned_to_another_driver2)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }
                    else -> {
                        tv_order_status.text = getString(R.string.order_assigned_to_another_driver2)
                        image_order_status.setImageResource(R.drawable.vector_delivered)
                    }

                }

                //Setting the order number
                tvOrderNumber.text = orderResponse?.order?.orderNumber


                //user image, name and rating
                if (orderResponse?.user != null) {
                    if (orderResponse?.user?.fullName != null) {
                        tvName.text = orderResponse?.user?.fullName
                        val rating = round(orderResponse?.user?.rate?.toFloat()
                                ?: 0.0f, 1).toString()
                        rateBar_rate.rating = rating.toFloat()

                    }

                    if (orderResponse?.user?.profilePictureUrl != null && orderResponse?.user?.profilePictureUrl?.isNotEmpty() == true) {
                        val fullPath = imageBaseUrlIdentity + orderResponse?.user?.profilePictureUrl
                        Picasso.get().load(fullPath).into(ivUserPhoto)
                    }
                }

                //destination
                tvDestination.text = orderResponse?.order?.dropOffGeoLocation


                //old
                var calculatedPlaceDistance: BigDecimal? = null
                if (orderResponse?.order?.price == null || orderResponse?.order?.price == INVOICE_NOT_ISSUED.toDouble()) {
                    if (orderResponse?.order?.orderStatus in Order.ASSIGNING_DRIVER..Order.Delivering) {
                        showAddInvoice()
                    } else {
                        showPrice(0.0)
                    }

                } else {
                    showPrice(orderResponse?.order?.price)
                }
                //new
                if (orderResponse?.order?.price == 0.0) {
                    tv_order_price.text = getString(R.string.to_be_determined)
                    fees_currency.visibility = View.GONE

                } else orderResponse?.order?.price.toString()
                checkIfPriceEqualsMinus(orderResponse?.order?.price)

                if (orderResponse?.order?.distance != null) {

                    calculatedPlaceDistance = round(orderResponse!!.order.distance.toFloat(), 2)

                    //is gone yet - According to
                    tv_distance_from.text = calculatedPlaceDistance.toString()
                            .plus(" ")
                            .plus(getString(R.string.km))

                    tv_distance_to.text = calculatedPlaceDistance.toString()
                            .plus(" ")
                            .plus(getString(R.string.km))

                }

                if (orderResponse?.order != null && orderResponse?.order?.extraFee ?: 0.0 > 0.0) {
                    layout_extra_fees_container.visibility = View.VISIBLE
//                    tvExtraFees.text = orderResponse!!.order.extraFee.toString().plus(" ").plus(getString(R.string.sar))
                    text_extra_fees.text = orderResponse!!.order.extraFee.toString()
                }




                if (orderResponse?.order != null) {
                    //new
                    tv_deliveryFees.text = orderResponse!!.order.deliveryFee.toString()


                    storeLatLng = LatLng(orderResponse?.order?.pickupLocation?.latitude ?: 0.0,
                            orderResponse?.order?.pickupLocation?.longitude ?: 0.0)
                    clientLatLng = LatLng(orderResponse?.order?.dropOffLocation?.latitude ?: 0.0,
                            orderResponse?.order?.dropOffLocation?.longitude ?: 0.0)

                    //Showing up the extraStore recyclerView if list is not empty
                    if (orderResponse?.order?.extraStoreFee.toString() != NO_EXTRA_PRODUCT_ON_ROAD) {

                        //new
                        text_view_extra_items.visibility = View.VISIBLE
                        rvExtraStoreItems.visibility = View.VISIBLE
                        tv_extra_store_fees.text = orderResponse?.order?.extraStoreFee.toString()
                        text_view_extra_items.visibility = View.VISIBLE
                        layout_extra_order_fees_container.visibility = View.VISIBLE


                    }


                    setPayemntText(orderResponse?.order?.paymentType)

                    storeLocationLiveData.postValue(storeLatLng)
                    clientLocationLiveData.postValue(clientLatLng)

                }

                //there is a discount - new
                if (orderResponse!!.order.deliveryFeeAfterDiscount != orderResponse!!.order.deliveryFee
                        && orderResponse!!.order.orderType != OrderType.MERCHANT) {
//                    tvCashRequirment.visibility = View.VISIBLE
                    layout_promo_container.visibility = View.VISIBLE
                    layout_total_after_discount.visibility = View.VISIBLE
//                    tvSubtotal.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
                    val discount = orderResponse?.order!!.deliveryFee - orderResponse!!.order.deliveryFeeAfterDiscount
                    text_view_promo_code.text = "- " + (discount).toString()

//                    text_view_promo_code.text = (discount).toString()
                }

                //Handling notes view for all types - old and new
                if (orderResponse?.order?.notes != null && orderResponse!!.order.notes.isNotEmpty()) {
                    text_view_notes.text = orderResponse?.order?.notes
                } else
                    text_view_notes.text = getString(R.string.no_notes)

                //recyclers old and new
                extraStoresItems.clear()
                orderItems.clear()
                if (orderResponse?.order?.items != null) {
                    for (i in orderResponse?.order?.items?.indices!!) {
                        if (orderResponse!!.order.items[i].isExtra) {
                            extraStoresItems.add(orderResponse!!.order.items[i])
                        } else {
                            orderItems.add(orderResponse!!.order.items[i])
                        }
                    }
                    initListItems(mapItems(orderItems) as ArrayList<Item>)
                    initExtraStoreOrderDetailsList(mapItems(extraStoresItems) as ArrayList<Item>)
                }

                //the total after discount - final total
                text_view_total_after_discount.text = orderResponse!!.order.finalTotal.toString()


                var orderPrice = orderResponse!!.order.price
                if (orderPrice == -1.0) {
                    orderPrice = 0.0
                }

                //the first total
                //Adding the sub total for the deliveryPrice + extreFees
                val totalAfterDiscount =
                        orderPrice +
                                orderResponse!!.order.extraStoreFee +
                                orderResponse!!.order.deliveryFee +
//                        orderResponse!!.order.femaleFee +
                                orderResponse!!.order.extraFee
                text_view_sub_total.text = totalAfterDiscount.toString()


                //handling the toggling among old/new invoice
                if (orderResponse?.order?.orderType == OrderType.MERCHANT) {
                    layout_total_after_discount.visibility = View.VISIBLE

//                    layout_fees_container_merchant.visibility = View.VISIBLE

                    layout_store_discount.visibility = View.VISIBLE
                    layout_total_after_discount.visibility = View.VISIBLE
                    tv_store_discount.text = "- " + orderResponse?.order?.storeDiscount.toString()


                    layout_cash_to_store.visibility = View.VISIBLE
                    tv_cash_to_store.text = orderResponse?.order?.storeReceivables.toString()


//                    if (orderResponse?.order != null) {
//                        tv_store_discount.text = if (orderResponse?.order?.storeDiscount != 0.0) orderResponse?.order?.storeDiscount.toString() else ""
//                    }
                } else {
//                    layout_fees_container_merchant.visibility = View.GONE
                    layout_store_discount.visibility = View.GONE
                    layout_cash_to_store.visibility = View.GONE

                }


            }
        } catch (e: Exception) {

        }
    }


    @SuppressLint("SetTextI18n")
    private fun checkIfPriceEqualsMinus(price: Double?) {
        //Setting the price 0.00 if it equals -1
        if (price == -1.0) {
            tv_order_price.text = getString(R.string.to_be_determined)
            fees_currency.visibility = View.GONE
        }
    }


    private fun setPayemntText(paymentType: Int?) {
        //new
        when (paymentType) {
            PaymentType.Cash -> text_view_payment_method.text = getString(R.string.paid_with_cash2)
            PaymentType.NWallet -> text_view_payment_method.text = getString(R.string.paid_with_wallet2)
            PaymentType.Online -> text_view_payment_method.text = getString(R.string.paid_with_bank2)
            else -> text_view_payment_method.text = getString(R.string.paid_with_cash2)
        }

    }

    fun mapItems(oldItems: MutableList<com.mnasat.nashmi.courier.model.old_order_details.Item>): MutableList<Item> {
        val newItems: MutableList<Item> = mutableListOf()
        oldItems.forEach {
            val item = Item()
            item.quantity = it.quantity
            item.name = it.name
            item.extra = it.isExtra
            item.fromCatalog = it.isFromCatalog
            item.imageUrl = it.imageUrl
            newItems.add(item)
        }

        return newItems
    }

    private fun showPrice(number: Double?) {

        //new
        layout_order_price.isEnabled = false
        tv_set_order_price.setTextColor(ContextCompat.getColor(this, R.color.outerspace))
//        tv_order_price.text = number?.toString()
        tv_order_price.text = if (number == 0.0) getString(R.string.to_be_determined) else orderResponse?.order?.price.toString()


    }

    private fun showAddInvoice() {
        layout_order_price.isEnabled = true
    }

    private fun hideViews() {
        //new
        tv_deliver_fees.text = getString(R.string.service_fees)
        layout_order_price.visibility = View.GONE
        layout_extra_fees_container.visibility = View.GONE


    }


    override fun onBackPressed() {
        super.onBackPressed()
        finish()
    }

    fun removeFragment(fragment: androidx.fragment.app.Fragment) {
        fragmentContainer.visibility = View.GONE
        scrollView.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction().remove(fragment).commit()
    }


    private fun initMap() {
        map?.uiSettings?.isCompassEnabled = false
        map?.uiSettings?.isZoomControlsEnabled = false
        map?.uiSettings?.isScrollGesturesEnabled = false
        map?.uiSettings?.setAllGesturesEnabled(false)
        setMapStyle(map!!, this, TAG)

        storeLocationLiveData.observe(this, Observer {
            if (it != null) {
                placeCustomMarkerOnMap(storeLatLng!!, USER_CURRENT_LOCATION_TYPE, map!!, this, R.drawable.ic_store, PICKUP_LOCATION_MARKER)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(storeLatLng, 15f))
            }
        })

        clientLocationLiveData.observe(this, Observer {
            if (it != null) {
                placeCustomMarkerOnMap(clientLatLng!!, USER_CURRENT_LOCATION_TYPE, map!!, this, R.drawable.ic_client, DROP_OFF_LOCATION_MARKER)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(clientLatLng, 15f))

            }
        })
    }

    private fun detectLocation(animateCamera: Boolean) {
        if (lastLocation != null) {
            map?.clear()
            val currentLatLng = LatLng(lastLocation!!.latitude, lastLocation!!.longitude)
            if (animateCamera)
                map?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
            else
                map?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        when (requestCode) {
            REQUEST_NETWORK_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                onMapReady(map)
            }
            REQUEST_CALL_PERMISSIONS -> if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (orderResponse?.user?.phoneNumber != null)
                    makeCall(this, orderResponse?.user?.phoneNumber.toString())
            }
        }
    }

    fun refreshOrder() {
        viewModel.getOldOrdersDetails(orderId)
    }
}

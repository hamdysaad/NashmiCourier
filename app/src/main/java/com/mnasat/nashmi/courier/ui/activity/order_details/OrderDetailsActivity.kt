package com.mnasat.nashmi.courier.ui.activity.order_details

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Criteria
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.view.marginTop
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
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.revamp.order.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkNetworkPermission
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_order_details.*
import kotlinx.android.synthetic.main.close_order_toolbar.*
import kotlinx.android.synthetic.main.total_details_card.*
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
    val space = "".plus("      ")

    override fun onOrderDetailsItemClick(pos: Int) {

    }

    override fun onClick(v: View?) {
        when (v) {
            ibCall -> {
                if (orderResponse?.user != null && orderResponse?.user!!.phoneNumber != null)
                    makeCall(this, orderResponse?.user!!.phoneNumber)
            }
            btnCloseOrder -> finish()

            ivBack -> finish()

            //old
            tvOrderPrice -> {
                checkOrderPriceState()
            }
            ivOrderPrice -> {
                handelBillingImageClicked()
            }

            //new
            layout_order_price -> {
                checkOrderPriceState()
            }
            image_view_billing -> {
                handelBillingImageClicked()
            }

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
    private var totalPrice: Double = 0.0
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
    var extraStoresItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()
    var orderItems: ArrayList<com.mnasat.nashmi.courier.model.old_order_details.Item> = ArrayList()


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

        viewModel.oldOrderDetailsLiveData.observe(this, Observer {
            if (it != null) {
                orderResponse = it.response
                if (it.response.order != null && it.response.order.invoiceImageUrl != null && it.response.order.invoiceImageUrl.isNotEmpty()) {
                    issueInvoiceImage = it.response.order.invoiceImageUrl
                    Log.e(TAG, "issueInvoiceImage: ${issueInvoiceImage}")
//                    ivOrderPrice.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_order_price))
                    val fullPath = imageBaseUrlInvoiceImages + issueInvoiceImage
                    Log.e(TAG, "fullPath_2382 = ${fullPath}")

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

        tvOrderPrice.setOnClickListener(this)
        ivOrderPrice.setOnClickListener(this)
//        layout_order_price.setOnClickListener(this)
        image_view_billing.setOnClickListener(this)


        val userDataIntent = intent
        if (userDataIntent != null) {
            if (userDataIntent.getSerializableExtra(ARG_COURIER) != null) {
                if (orderResponse != null && orderResponse!!.order != null) {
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
                orderResponse!!.order.orderType.toInt())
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


            //Setting the pickup location initially
            tvPickUp.text = orderResponse!!.order.pickupGeoLocation

            if (orderResponse != null) {
                if (orderResponse!!.order != null && orderResponse!!.order.orderType != null) {
                    when {
                        orderResponse!!.order.orderType.toString() == EXTRA_FEES -> {
                            setServiceColor(R.color.Blush, R.drawable.close_order_pink_bg)
                            setContainersBackground(subTotalContainer, R.drawable.sum_bg_blush)
                            hideViews()
                        }
                        orderResponse!!.order.orderType.toString() == ORDER_PACKAGE -> {
                            setServiceColor(R.color.international_orange, R.drawable.close_order_orange_bg)
                            setContainersBackground(subTotalContainer, R.drawable.bg_details_package)

                        }

                        orderResponse!!.order.orderType.toString() == SPECIAL_ORDER -> {
                            setServiceColor(R.color.selective_yellow, R.drawable.close_order_selective_yellow_bg)
                            setContainersBackground(subTotalContainer, R.drawable.bg_details_special)
                            hideViews()
                        }

                        orderResponse!!.order.orderType == OrderType.MERCHANT -> {
                            setServiceColor(R.color.brightMaroon, R.drawable.close_order_bright_marron_bg)
                            setContainersBackground(subTotalContainer, R.drawable.bg_details_merchant)
                        }

                        orderResponse!!.order.orderType == OrderType.GROCERY -> {
                            setServiceColor(R.color.dark_slate_blue, R.drawable.bg_details_grocery)
                            setContainersBackground(subTotalContainer, R.drawable.bg_details_grocery)

                            //overwrite pickup location inCaseOf
                            tvPickUp.text = getString(R.string.nearest_grocery)

                        }
                        orderResponse!!.order.orderType == OrderType.PHARMACY -> {
                            setServiceColor(R.color.mountain_meadow, R.drawable.bg_details_pharmacy)
                            setContainersBackground(subTotalContainer, R.drawable.bg_details_pharmacy)

                            //overwrite pickup location inCaseOf
                            tvPickUp.text = getString(R.string.nearest_pharmacy)

                        }
                    }
                }

                //maximiaing the height of dashed separator view from/to
                //in case of the textPickUp lines 3
                tvPickUp.post(Runnable {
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

                Log.e(TAG, "OrderStatus: ${orderResponse!!.order.orderStatus}")
                when (orderResponse!!.order.orderStatus) {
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
                val tvTitle = include_view_tool_bar.findViewById<TextView>(R.id.tvTitle)
//                tvTitle.text = getString(R.string.app_name2).plus("\n").plus(orderResponse!!.order.orderNumber)
                tvOrderNumber.text = orderResponse!!.order.orderNumber


                //user image, name and rating
                if (orderResponse!!.user != null) {
                    if (orderResponse!!.user.fullName != null) {
                        tvName.text = orderResponse!!.user.fullName
                        val rating = round(orderResponse!!.user.rate.toFloat(), 1).toString();
                        Log.e(TAG, "tvRating: " + rating)
                        rateBar_rate.rating = rating.toFloat()

                    }

                    if (orderResponse!!.user.profilePictureUrl != null && orderResponse!!.user.profilePictureUrl.isNotEmpty()) {
                        val fullPath = imageBaseUrlIdentity + orderResponse!!.user.profilePictureUrl
                        Picasso.get().load(fullPath).into(ivUserPhoto)
                        Log.e(TAG, "fullPath: ${fullPath}")
                    }
                }

                //destination
                tvDestination.text = orderResponse!!.order.dropOffGeoLocation


                //old
                var calculatedPlaceDistance: BigDecimal? = null
                if (orderResponse?.order?.price == null || orderResponse?.order?.price!! == INVOICE_NOT_ISSUED.toDouble()) {
                    if (orderResponse?.order?.orderStatus in Order.ASSIGNING_DRIVER..Order.Delivering) {
                        showAddInvoice()
                        Log.e(TAG, "shoePrice: 1")
                    } else {
                        showPrice(0.0)
                        Log.e(TAG, "shoePrice: 2")
                    }

                } else {
                    showPrice(orderResponse?.order?.price!!)
                    Log.e(TAG, "shoePrice: 3")
                }
                //new
                tv_order_price.text = orderResponse!!.order.price.toString().plus(space).plus(getString(R.string.sar))
                checkIfPriceEqualsMinus(orderResponse!!.order.price)

                if (orderResponse!!.order.distance != null) {

                    calculatedPlaceDistance = round(orderResponse!!.order.distance.toFloat(), 2)
                    Log.e(TAG, "calculatedPlaceDistance: ${calculatedPlaceDistance}")

                    //is gone yet - According to
                    tv_distance_from.text = calculatedPlaceDistance.toString()
                            .plus(" ")
                            .plus(getString(R.string.km))

                    tv_distance_to.text = calculatedPlaceDistance.toString()
                            .plus(" ")
                            .plus(getString(R.string.km))

                }

                if (orderResponse!!.order != null && orderResponse!!.order.extraFee > 0.0) {
                    layout_extra_fees_container.visibility = View.VISIBLE
//                    tvExtraFees.text = orderResponse!!.order.extraFee.toString().plus(" ").plus(getString(R.string.sar))
                    text_extra_fees.text = orderResponse!!.order.extraFee.toString().plus(space).plus(getString(R.string.sar))
                }


                //Not used - According to design and business
//                if (orderResponse!!.order != null && orderResponse!!.order.storeDiscount != null) {
//                    tvStoreDiscountValue.text = orderResponse!!.order.storeDiscount.toString().plus(" ").plus(getString(R.string.sar))
//                }

                if (orderResponse!!.order != null && orderResponse!!.order.storeReceivables != null
                        && orderResponse!!.order.orderType == OrderType.MERCHANT) {
                    storeReceivablesContainer.visibility = View.VISIBLE
                    tvStoreReceivablesValue.text = if (orderResponse!!.order.storeReceivables > 0)
                        orderResponse!!.order.storeReceivables.toString().plus(space).plus(getString(R.string.sar))
                    else
                        " 0 ".plus(getString(R.string.sar))
                }

                if (orderResponse!!.order != null) {
                    //new
                    tv_deliveryFees.text = orderResponse!!.order.deliveryFee.toString().plus(space).plus(getString(R.string.sar))
//                    tv_deliveryFees.text = orderResponse!!.order.deliveryFee.toString()
                    //old
                    tvDeliveryFees.text = orderResponse!!.order.deliveryFee.toString().plus(space).plus(getString(R.string.sar))


                    //Disabled yet - According to design  -> Marian
//                    if (orderResponse!!.order.orderStatus == 2 || orderResponse!!.order.orderStatus == 3 || orderResponse!!.order.orderStatus == 4 || orderResponse!!.order.orderStatus == 5) {
//                        ibCall.visibility = View.VISIBLE
//                    }

                    storeLatLng = LatLng(orderResponse!!.order.pickupLocation!!.latitude, orderResponse!!.order.pickupLocation!!.longitude)
                    clientLatLng = LatLng(orderResponse!!.order.dropOffLocation!!.latitude, orderResponse!!.order.dropOffLocation!!.longitude)

                    //Showing up the extraStore recyclerView if list is not empty
                    if (orderResponse?.order?.extraStoreFee.toString() != NO_EXTRA_PRODUCT_ON_ROAD) {

                        //new
                        text_view_extra_items.visibility = View.VISIBLE
                        tv_extra_store_fees.text = orderResponse?.order?.extraStoreFee.toString().plus(space).plus(getString(R.string.sar))
                        text_view_extra_items.visibility = View.VISIBLE
                        layout_extra_order_fees_container.visibility = View.VISIBLE


                        //old
                        tvExtraStoresDummy.visibility = View.VISIBLE
                        rvExtraStoreItems.visibility = View.VISIBLE
                        extraStoresContainer.visibility = View.VISIBLE
                        tvExtraStoreFees.text = orderResponse?.order?.extraStoreFee.toString().plus(space).plus(getString(R.string.sar))


                    }

//                    if (orderResponse?.order?.femaleFee != 0.0) {
//                        //old
//                        femaleFeeView.visibility = View.VISIBLE
//                        tvFemaleExtraFee.text = "${orderResponse?.order?.femaleFee.toString()} ${getString(R.string.sar)}"
//
//
//                        //new
//                        layout_female_fees.visibility = View.VISIBLE
////                        tv_female_extraFee.text = "${orderResponse?.order?.femaleFee.toString()} ${getString(R.string.sar)}"
//                        tv_female_extraFee.text = "${orderResponse?.order?.femaleFee.toString()}"
//
//                    }

                    setPayemntText(orderResponse?.order?.paymentType)

                    storeLocationLiveData.postValue(storeLatLng)
                    clientLocationLiveData.postValue(clientLatLng)

                }

                //Disabled from revamp branch
//                if (orderResponse?.order!!.price != null && orderResponse?.order!!.price.toDouble() !=
//                        INVOICE_NOT_ISSUED.toDouble()) {
//                    totalPrice = orderResponse?.order!!.deliveryFee +
//                            orderResponse?.order!!.price +
//                            orderResponse?.order!!.extraFee.toFloat() +
//                            orderResponse!!.order.extraStoreFee
//                } else {
//                    totalPrice = orderResponse?.order!!.deliveryFee + orderResponse?.order!!.extraFee.toFloat() + orderResponse!!.order.extraStoreFee
//                }

                //there is a discount - old
                if (orderResponse!!.order.deliveryFeeAfterDiscount != orderResponse!!.order.deliveryFee
                        && orderResponse!!.order.orderType != OrderType.MERCHANT) {
                    tvCashRequirment.visibility = View.VISIBLE
                    dummyPromoCost.visibility = View.VISIBLE
                    textView9.visibility = View.VISIBLE
                    tvSubtotal.text = totalPrice.toString().plus(space).plus(getString(R.string.sar))
                    val discount = orderResponse?.order!!.deliveryFee - orderResponse!!.order.deliveryFeeAfterDiscount
                    tvPromoCost.text = "- "+(discount).toString()
                            .plus(space)
                            .plus(getString(R.string.sar))
                }

                //there is a discount - new
                if (orderResponse!!.order.deliveryFeeAfterDiscount != orderResponse!!.order.deliveryFee
                        && orderResponse!!.order.orderType != OrderType.MERCHANT) {
//                    tvCashRequirment.visibility = View.VISIBLE
                    layout_promo_container.visibility = View.VISIBLE
                    layout_total_after_discount.visibility = View.VISIBLE
//                    tvSubtotal.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
                    val discount = orderResponse?.order!!.deliveryFee - orderResponse!!.order.deliveryFeeAfterDiscount
                    text_view_promo_code.text = "- "+(discount).toString()
                            .plus(space)
                            .plus(getString(R.string.sar))
//                    text_view_promo_code.text = (discount).toString()
                }

                //Handling notes view for all types - old and new
                if (orderResponse?.order?.notes != null && orderResponse!!.order.notes.isNotEmpty()) {
                    layout_notes.visibility = View.VISIBLE
                    text_view_notes.text = orderResponse?.order?.notes
                }

                //recyclers old and new
                extraStoresItems.clear()
                orderItems.clear()
                if (orderResponse!!.order.items != null) {
                    for (i in 0 until orderResponse!!.order.items.size) {
                        if (orderResponse!!.order.items[i].isExtra) {
                            extraStoresItems.add(orderResponse!!.order.items[i])
                        } else {
                            orderItems.add(orderResponse!!.order.items[i])
                        }
                    }
                    initListItems(mapItems(orderItems) as ArrayList<Item>)
                    initExtraStoreOrderDetailsList(mapItems(extraStoresItems) as ArrayList<Item>)
                }

                //sub total , final total - old
                tvOrderSum.text = orderResponse!!.order.finalTotal.toString().plus(space).plus(getString(R.string.sar))
                tvSubtotal.text = (orderResponse!!.order?.finalTotal!! + (orderResponse?.order?.deliveryFee!!
                        - orderResponse?.order?.deliveryFeeAfterDiscount!!)).toString()
                        .plus(space)
                        .plus(getString(R.string.sar))

                //the total after discount - final total
                text_view_total_after_discount.text = orderResponse!!.order.finalTotal.toString()
                        .plus(space)
                        .plus(getString(R.string.sar))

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
                        .plus(space)
                        .plus(getString(R.string.sar))

                //handling the toggling among old/new invoice
                if (orderResponse!!.order.orderType == OrderType.MERCHANT) {
                    layout_fees_container_merchant.visibility = View.VISIBLE
                    paymentTypeContainer.visibility = View.VISIBLE
                    layout_fees_new.visibility = View.GONE
                } else {
                    layout_fees_container_merchant.visibility = View.GONE
                    paymentTypeContainer.visibility = View.GONE
                    layout_fees_new.visibility = View.VISIBLE
                }


            }
        } catch (e: Exception) {

        }
    }


    private fun checkIfPriceEqualsMinus(price: Double) {
        //Setting the price 0.00 if it equals -1
        if (price == -1.0) {
            tv_order_price.text = "0.00".plus(space).plus(getString(R.string.sar))
            Log.e(TAG, "checkIfPriceEqualsMinus: 000")

        }
    }

//    override val layoutRes: Int
//        get() = R.layout.activity_order_details


//    @BindingAdapter("imageUserPhoto")
//    fun loadImageUserAvatar(ivUserPhoto: CircleImageView, imageUrl: String?) {
//        if (!imageUrl.isNullOrEmpty()) {
////            Picasso.get().load(imageUrl).into(ivUserPhoto)
//            Glide.with(applicationContext).load(imageBaseUrl + imageUrl).into(ivUserPhoto)
//        }
//    }
//
//    @BindingAdapter("imageBilligPicture")
//    fun loadImageBillingImage(ivBillingImage: RoundedImageView, imageBilligPicture: String?) {
//        if (!imageBilligPicture.isNullOrEmpty()) {
////            Picasso.get().load(imageUrl).into(ivUserPhoto)
//            Glide.with(applicationContext).load(imageBaseUrl + imageBilligPicture).into(ivBillingImage)
//        }
//    }

    private fun setPayemntText(paymentType: Int?) {
        //old
        when (paymentType) {
            PaymentType.Cash -> tvPaymentType.text = getString(R.string.paid_with_cash)
            PaymentType.NWallet -> tvPaymentType.text = getString(R.string.paid_with_wallet)
            PaymentType.Online -> tvPaymentType.text = getString(R.string.paid_with_bank)
            else -> tvPaymentType.text = getString(R.string.paid_with_cash)
        }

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

    private fun showPrice(number: Double) {
        Log.e(TAG, "showPrice: ".plus(number))

        //old
        tvOrderPrice.isEnabled = false
        tvOrderPrice.setTextColor(ContextCompat.getColor(this, R.color.outerspace))
        tvOrderPrice.text = number.toString().plus(space).plus(getString(R.string.sar))
        Log.e(TAG, "checkIfPriceEqualsMinus: 002")


        //new
        layout_order_price.isEnabled = false
        tv_set_order_price.setTextColor(ContextCompat.getColor(this, R.color.outerspace))
        tv_order_price.text = number.toString().plus(space).plus(getString(R.string.sar))

        Log.e(TAG, "checkIfPriceEqualsMinus: 001")


    }

    private fun showAddInvoice() {

        //old for merchant usage
        tvOrderPrice.isEnabled = true
        tvOrderPrice.text = getString(R.string.set_a_price)
        tvOrderPrice.setTextColor(ContextCompat.getColor(this, R.color.yellow_orange))


        layout_order_price.isEnabled = true
//        tv_set_order_price.text = getString(R.string.set_a_price)
//        tv_set_order_price.setTextColor(ContextCompat.getColor(this, R.color.yellow_orange))


    }

    private fun hideViews() {
        //old
        tvFee.text = getString(R.string.service_fees)
        orderFeeContainer.visibility = View.GONE
        extraFeesContainer.visibility = View.GONE

        //new
        tv_deliver_fees.text = getString(R.string.service_fees)
        layout_order_price.visibility = View.GONE
        layout_extra_fees_container.visibility = View.GONE


    }

    private fun setServiceColor(@ColorRes colorId: Int, @DrawableRes drawableId: Int) {

        //old
        setTextColor(colorId, tvNotesDummy)
        setTextColor(colorId, tvBill)
        setTextColor(colorId, tvProductsDummy)
        setContainersBackground(subTotalContainer, drawableId)
        setContainersBackground(totalContainer, drawableId)


        //new
//        setTextColor(colorId, text_view_notes)
//        setTextColor(colorId, text_view_billing)
//        setTextColor(colorId, text_view_products)
//        setContainersBackground(layout_sub_total, drawableId)
//        setContainersBackground(layout_total_after_discount, drawableId)


    }

    private fun setTextColor(@ColorRes colorId: Int, text: TextView) {
        text.setTextColor(ContextCompat.getColor(this, colorId))
    }

    private fun setContainersBackground(container: ConstraintLayout, @DrawableRes drawableId: Int) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            container.background = ContextCompat.getDrawable(this, drawableId)
        }else{
            container.setBackgroundResource(drawableId)
        }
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

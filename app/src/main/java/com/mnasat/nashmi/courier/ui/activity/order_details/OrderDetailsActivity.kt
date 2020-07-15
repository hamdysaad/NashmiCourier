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
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.OrderType
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Item
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.Response
import com.mnasat.nashmi.courier.repo.repo.NetworkConstants
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.photoviewer.PhotoViewActivity
import com.mnasat.nashmi.courier.ui.fragment.put_price.PutPriceFragment
import com.mnasat.nashmi.courier.utilis.*
import com.mnasat.nashmi.courier.utilis.PermissionsUtils.checkNetworkPermission
import com.squareup.picasso.Picasso
import kotlinx.android.synthetic.main.activity_close_order.*
import kotlinx.android.synthetic.main.close_order_toolbar.*
import java.math.BigDecimal

const val USER_CURRENT_LOCATION_TYPE = 1
const val INVOICE_NOT_ISSUED = "-1.0"
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3
const val EXTRA_FEES = "3"
const val SPECIAL_ORDER = "4"
const val ORDER_PACKAGE = "2"
const val NO_EXTRA_PRODUCT_ON_ROAD = "0.0"


class OrderDetailsActivity : BaseActivity(),
        OnMapReadyCallback,
        LocationListener,
        View.OnClickListener,
        OrderDetailsAdapter.OnItemClickListener {


    override fun onOrderDetailsItemClick(pos: Int) {

    }

    override fun onClick(v: View?) {
        when (v) {
            ibCall -> {
                if (user?.user != null && user?.user!!.phoneNumber != null)
                    makeCall(this, user?.user!!.phoneNumber)
            }
            btnCloseOrder -> finish()

            ivBack -> finish()

            tvOrderPrice -> {

                when {
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) != TRUE
                            && user?.order != null
                            && ((user?.order!!.orderStatus - 2) == 2 || (user?.order!!.orderStatus - 2) == 3)
                    -> {
                        fragmentContainer.visibility = View.VISIBLE
                        scrollView.visibility = View.GONE
                        supportFragmentManager.beginTransaction().add(R.id.fragmentContainer, PutPriceFragment.newInstance()).addToBackStack("").commit()
                    }
                    FastSave.getInstance().getInt(IS_ISSUE_INVOICED, 0) == TRUE ->
                        Toast.makeText(this, getString(R.string.invoice_is_issued), Toast.LENGTH_SHORT).show()

                    else -> Toast.makeText(this, getString(R.string.cant_issue_invoice), Toast.LENGTH_SHORT).show()
                }
            }


            ivOrderPrice -> {
                if (isImageInvoiced) {
                    startActivity(Intent(this, PhotoViewActivity::class.java)
                            .putExtra(PHOTO_URL, orderingURL.plus(issueInvoiceImage)))
                }
            }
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

    private var totalPrice: Double = 0.0
    private var clientLatLng: LatLng? = null
    private var storeLatLng: LatLng? = null
    private val TAG = OrderDetailsActivity::class.java.simpleName
    private var locationManager: LocationManager? = null
    private var locationProvider: String? = null
    private var lastLocation: Location? = null
    private val lastLocationLiveData = MutableLiveData<Location>()
    private var map: GoogleMap? = null
    private var user: Response? = null
    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null
    private lateinit var viewModel: OrderDetailsViewModel
    private var isImageInvoiced = false
    private var issueInvoiceImage = ""
    private var storeLocationLiveData = MutableLiveData<LatLng>()
    private var clientLocationLiveData = MutableLiveData<LatLng>()
    private var imageBaseUrl = NetworkConstants.getBaseUrl() + "identity/"
    var extraStoresItems: ArrayList<Item> = ArrayList()
    var orderItems: ArrayList<Item> = ArrayList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_close_order)

        val mapFragment = this.supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment

        viewModel = ViewModelProviders.of(this).get(OrderDetailsViewModel::class.java)
        lastLocationLiveData.observe(this, Observer {
            detectLocation(false)
        })

        viewModel.observedOrderDetailsResponse.observe(this, Observer {
            if (it != null) {
                user = it.response
                if (it.response != null && it.response.order != null && it.response.order.invoiceImageUrl != null && it.response.order.invoiceImageUrl.isNotEmpty()) {
                    issueInvoiceImage = it.response.order.invoiceImageUrl
                    ivOrderPrice.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_order_price))
                    isImageInvoiced = true
                }
                setUserData()
            }
        })
        headerContainer.requestFocus()
        mapFragment.getMapAsync(this)
        ibCall.setOnClickListener(this)
        btnCloseOrder.setOnClickListener(this)
        ivBack.setOnClickListener(this)
        tvOrderPrice.setOnClickListener(this)
        ivOrderPrice.setOnClickListener(this)


        val userDataIntent = intent
        if (userDataIntent != null) {
            if (userDataIntent.getSerializableExtra(ARG_COURIER) != null) {
                user = userDataIntent.getSerializableExtra(ARG_COURIER) as Response

                if (user != null && user!!.order != null) {
                    if (NetworkingUtils.isNetworkConnected) {
                        viewModel.getOrdersDetails(user!!.order.id)
                        setUserData()
                    } else {
                        Toast.makeText(this, getString(R.string.no_internet_connection), Toast.LENGTH_SHORT).show()
                    }
                }

            } else if (userDataIntent.getStringExtra(ORDER_ID) != null) {
                val orderId = userDataIntent.getStringExtra(ORDER_ID)
                if (NetworkingUtils.isNetworkConnected)
                    viewModel.getOrdersDetails(orderId!!)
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
        itemsList?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        orderDetailsAdapter = OrderDetailsAdapter(items, this, this,
                user!!.order.orderType.toInt())
        itemsList?.adapter = orderDetailsAdapter
    }

    private fun initExtraStoreOrderDetailsList(extraStoresItems: ArrayList<Item>) {
        rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
        extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraStoresItems, this, this)
        rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
    }

    @SuppressLint("SetTextI18n")
    private fun setUserData() {
        try {
            if (user != null) {

                if (user!!.order != null && user!!.order.orderType != null) {
                    when {
                        user!!.order.orderType == EXTRA_FEES -> {
                            setServiceColor(R.color.dark_pink, R.drawable.close_order_pink_bg)
                            hideViews()
                        }
                        user!!.order.orderType == ORDER_PACKAGE -> {
                            setServiceColor(R.color.international_orange, R.drawable.close_order_orange_bg)
                        }

                        user!!.order.orderType == SPECIAL_ORDER -> {
                            setServiceColor(R.color.selective_yellow, R.drawable.close_order_selective_yellow_bg)
                            hideViews()
                        }

                        user!!.order.orderType == OrderType.MERCHANT.toString() -> {
                            setServiceColor(R.color.brightMaroon, R.drawable.close_order_bright_marron_bg)
                            setContainersBackground(subTotalContainer, R.drawable.sum_bg_blush)
                        }
                    }
                }

                if (user!!.order != null && user!!.order.extraFee > 0.0) {
                    extraFeesContainer.visibility = View.VISIBLE
                    tvExtraFees.text = user!!.order.extraFee.toString().plus(" ").plus(getString(R.string.sar))
                }

                if (user!!.order != null && user!!.order.storeDiscount != null) {
                    tvStoreDiscountValue.text = user!!.order.storeDiscount.toString().plus(" ").plus(getString(R.string.sar))
                }

                if (user!!.order != null && user!!.order.storeReceivables != null
                        && user!!.order.orderType == OrderType.MERCHANT.toString()) {
                    storeReceivablesContainer.visibility = View.VISIBLE
                    tvStoreReceivablesValue.text = if (user!!.order.storeReceivables > 0) user!!.order.storeReceivables.toString().plus(" ").plus(getString(R.string.sar)) else " 0 ".plus(getString(R.string.sar))
                }


                if (user!!.user != null) {
                    if (user!!.user.fullName != null) {
                        tvName.text = user!!.user.fullName
                        tvRating.text = round(user!!.user.rate.toFloat(), 1).toString()

                    }

                    if (user!!.user.profilePictureUrl != null && user!!.user.profilePictureUrl.isNotEmpty()) {
                        Picasso.get().load(imageBaseUrl + user!!.user.profilePictureUrl).into(ivUserPhoto)
                    }
                }
                tvPickUp.text = user!!.order.pickupGeoLocation
                tvDestination.text = user!!.order.dropOffGeoLocation
                var calculatedPlaceDistance: BigDecimal? = null


                if (user?.order?.price == null || user?.order?.price!! == INVOICE_NOT_ISSUED.toDouble()) {
                    tvOrderPrice.isEnabled = true
                    tvOrderPrice.text = getString(R.string.set_a_price)
                    tvOrderPrice.setTextColor(ContextCompat.getColor(this, R.color.yellow_orange))
                } else {
                    tvOrderPrice.isEnabled = false
                    tvOrderPrice.setTextColor(ContextCompat.getColor(this, R.color.outerspace))
                    tvOrderPrice.text = user?.order?.price.toString().plus(" ").plus(getString(R.string.sar))
                }
                if (user!!.distance != null)
                    calculatedPlaceDistance = round(user!!.distance.toFloat(), 2)
                else
                    calculatedPlaceDistance = round(user!!.order.distance.toFloat(), 2)

                if (user!!.order != null) {
                    tvDeliveryFees.text = user!!.order.deliveryFee.toString().plus(" ").plus(getString(R.string.sar))

                    if (user!!.order.orderStatus == 2 || user!!.order.orderStatus == 3 || user!!.order.orderStatus == 4 || user!!.order.orderStatus == 5) {
                        ibCall.visibility = View.VISIBLE
                    }

                    storeLatLng = LatLng(user!!.order.pickupLocation!!.latitude, user!!.order.pickupLocation!!.longitude)
                    clientLatLng = LatLng(user!!.order.dropOffLocation!!.latitude, user!!.order.dropOffLocation!!.longitude)

                    if (user?.order?.extraStoreFee.toString() != NO_EXTRA_PRODUCT_ON_ROAD) {
                        tvExtraStoresDummy.visibility = View.VISIBLE
                        rvExtraStoreItems.visibility = View.VISIBLE
                        extraStoresContainer.visibility = View.VISIBLE
                        tvExtraStoreFees.text = user?.order?.extraStoreFee.toString().plus(" ").plus(getString(R.string.sar))
                    }
                    storeLocationLiveData.postValue(storeLatLng)
                    clientLocationLiveData.postValue(clientLatLng)
                }


                if (user?.order!!.price != null && user?.order!!.price.toDouble() !=
                        INVOICE_NOT_ISSUED.toDouble()) {
                    totalPrice = user?.order!!.deliveryFee +
                            user?.order!!.price +
                            user?.order!!.extraFee.toFloat() +
                            user!!.order.extraStoreFee
                } else {
                    totalPrice = user?.order!!.deliveryFee + user?.order!!.extraFee.toFloat() + user!!.order.extraStoreFee
                }

                //there is a discount
                if (user!!.order.deliveryFeeAfterDiscount != user!!.order.deliveryFee
                        && user!!.order.orderType != OrderType.MERCHANT.toString()) {
                    tvCashRequirment.visibility = View.VISIBLE
                    dummyPromoCost.visibility = View.VISIBLE
                    textView9.visibility = View.VISIBLE
                    tvSubtotal.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))
                    val discount = user?.order!!.deliveryFee - user!!.order.deliveryFeeAfterDiscount
                    tvPromoCost.text = (discount).toString().plus(" ").plus(getString(R.string.sar))
                }

                //sub total , final total
                tvOrderSum.text = user!!.order.finalTotal.toString().plus(" ").plus(getString(R.string.sar))
                tvSubtotal.text = totalPrice.toString().plus(" ").plus(getString(R.string.sar))


                if (user?.order?.notes != null && user!!.order?.notes!!.isNotEmpty()) {
                    tvNotes.visibility = View.VISIBLE
                    tvNotesDummy.visibility = View.VISIBLE
                    tvNotes.text = user?.order?.notes
                }


                tvPickUpLocationDistance.text = calculatedPlaceDistance.toString() + " " + getString(R.string.kilometers)

                extraStoresItems.clear()
                orderItems.clear()

                if (user!!.order.items != null) {
                    for (i in 0 until user!!.order.items.size) {
                        if (user!!.order.items[i].extra) {
                            extraStoresItems.add(user!!.order.items[i])
                        } else {
                            orderItems.add(user!!.order.items[i])
                        }
                    }
                    initListItems(orderItems)
                    initExtraStoreOrderDetailsList(extraStoresItems)
                }

            }
        } catch (e: Exception) {
           
        }
    }


    private fun hideViews() {
        tvFee.text = getString(R.string.service_fees)
        orderFeeContainer.visibility = View.GONE
        extraFeesContainer.visibility = View.GONE
    }


    private fun setServiceColor(@ColorRes colorId: Int, @DrawableRes drawableId: Int) {
        setTextColor(colorId, tvNotesDummy)
        setTextColor(colorId, tvBill)
        setTextColor(colorId, tvProductsDummy)
        setContainersBackground(subTotalContainer, drawableId)
        setContainersBackground(totalContainer, drawableId)
    }

    private fun setTextColor(@ColorRes colorId: Int, text: TextView) {
        text.setTextColor(ContextCompat.getColor(this, colorId))
    }

    private fun setContainersBackground(container: ConstraintLayout, @DrawableRes drawableId: Int) {
        container.background = ContextCompat.getDrawable(this, drawableId)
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
                if (user?.user?.phoneNumber != null)
                    makeCall(this, user?.user?.phoneNumber.toString())
            }
        }
    }
}

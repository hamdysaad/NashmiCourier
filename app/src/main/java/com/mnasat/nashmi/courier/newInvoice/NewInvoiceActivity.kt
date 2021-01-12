package com.mnasat.nashmi.courier.newInvoice

import android.os.Bundle
import android.view.View
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.data_layer.Status
import com.bumptech.glide.Glide
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.adapters.OrderDetailsAdapter
import com.mnasat.nashmi.courier.data.OrderStatus
import com.mnasat.nashmi.courier.databinding.ActivityNewInvoiceBinding
import com.mnasat.nashmi.courier.newInvoice.model.CustomDetails
import com.mnasat.nashmi.courier.newInvoice.model.Item
import com.mnasat.nashmi.courier.newInvoice.model.Order
import com.mnasat.nashmi.courier.revamp.order.OrderType
import com.mnasat.nashmi.courier.ui.activity.order_details.DROP_OFF_LOCATION_MARKER
import com.mnasat.nashmi.courier.ui.activity.order_details.PICKUP_LOCATION_MARKER
import com.mnasat.nashmi.courier.ui.activity.order_details.USER_CURRENT_LOCATION_TYPE
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_order_details.*
import kotlinx.android.synthetic.main.new_invoice_details_card.*
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*
import kotlin.math.abs

class NewInvoiceActivity : BaseActivity<ActivityNewInvoiceBinding>() {

    val viewModel: NewInvoiceViewModel by viewModel()

    lateinit var map: GoogleMap

    var order: Order? = Order()

    private var orderDetailsAdapter: OrderDetailsAdapter? = null
    private var extraStoreOrderDetailsAdapter: OrderDetailsAdapter? = null

    override val layoutRes: Int
        get() = R.layout.activity_new_invoice

    override fun initUI(savedInstanceState: Bundle?) {


        val mapFragment = this.supportFragmentManager
                .findFragmentById(R.id.fragment_map_pickup_location) as SupportMapFragment
        mapFragment.getMapAsync {
            map = it
            initMap()
            setMarkers()

        }

        val orderId = intent?.getStringExtra(ORDER_ID)
        val isRunning = intent?.getBooleanExtra(IS_RUNNING, false)

        viewModel.getOrderDetails.value = Pair(orderId ?: "", isRunning ?: false)

        viewModel.orderDetails.observe(this@NewInvoiceActivity, Observer {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    if (it.data?.response != null)
                        order = it?.data?.response?.order ?: Order()
                    val result = handleDifferentScenarios()
                    Timber.e("customDetails is deliveryFee ${result?.deliveryFee} to ${result?.toStore} from ${result?.formCustomer} debt ${result?.shgardiDebt}")
                    binding?.customDetails = result
                    binding?.activity = this@NewInvoiceActivity
                    binding?.order = order
                    setUi()

                }
                else -> {
                }
            }
        })

    }


    private fun initMap() {
        map.uiSettings?.isCompassEnabled = false
        map.uiSettings?.isZoomControlsEnabled = false
        map.uiSettings?.isScrollGesturesEnabled = false
        map.uiSettings?.setAllGesturesEnabled(false)
        setMapStyle(map, this, TAG)
    }

    private fun setMarkers() {

        if (!::map.isInitialized)
            return

        if (!isLatLngEmptyOrNull(LatLng(order?.pickupLocation?.latitude
                        ?: 0.0, order?.pickupLocation?.longitude ?: 0.0))) {
            placeCustomMarkerOnMap(LatLng(order?.pickupLocation?.latitude
                    ?: 0.0, order?.pickupLocation?.longitude
                    ?: 0.0), USER_CURRENT_LOCATION_TYPE, map, this, R.drawable.ic_store, PICKUP_LOCATION_MARKER)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(order?.pickupLocation?.latitude
                    ?: 0.0, order?.pickupLocation?.longitude ?: 0.0), 15f))
        }

        if (!isLatLngEmptyOrNull(LatLng(order?.dropOffLocation?.latitude
                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0))) {
            placeCustomMarkerOnMap(LatLng(order?.dropOffLocation?.latitude
                    ?: 0.0, order?.dropOffLocation?.longitude
                    ?: 0.0), USER_CURRENT_LOCATION_TYPE, map, this, R.drawable.ic_client, DROP_OFF_LOCATION_MARKER)
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(order?.dropOffLocation?.latitude
                    ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0), 15f))
        }

    }

    private fun setUi() {
        setMarkers()
        setPP()
        setInvoice()
        order?.setStatusIcon()
        inflateOrderItems()
    }

    private fun inflateOrderItems() {
        val items = arrayListOf<Item>()
        val extraItems = arrayListOf<Item>()

        if (!order?.items.isNullOrEmpty())
            order?.items?.forEach {
                it.itemDetailsModel = Parser.parseItemDetails(it.itemDetail ?: "")

                if (it.isExtra == true)
                    extraItems.add(it) else items.add(it)
            }

        initListItems(items, extraItems)
    }


    private fun handleDifferentScenarios(): CustomDetails? {
        val listOfCases = arrayListOf<Case>()

        // case normal cash
        listOfCases.add(Case(condition = order?.orderType in listOf(OrderType.NORMAL.type, OrderType.PACKAGE.type, OrderType.GROCERY.type
                , OrderType.PHARMACY.type) && order?.isCash() == true,
                value = CustomDetails(shgardiDebt = calculateShgardiDebt(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        toStore = order?.handlePrice(this),
                        formCustomer = order?.finalTotal?.toString()?.sar())))

        //case normal online
        listOfCases.add(Case(condition = (order?.orderType in listOf(OrderType.NORMAL.type, OrderType.PACKAGE.type, OrderType.GROCERY.type
                , OrderType.PHARMACY.type, OrderType.MERCHANT.type)) && order?.isOnline() == true,
                value = CustomDetails(
                        toStore = order?.handlePrice(this),
                        formCustomer = getString(R.string.paid),
                        deliveryFee = getDeliveryFee()?.sar(),
                        shgardiDebt = calculateShgardiDebt((order?.deliveryFee
                                ?: 0.0) + (order?.priceValue() ?: 0.0) + (order?.extraFee
                                ?: 0.0) + (order?.extraStoreFee ?: 0.0)))))

        // case merchant cash -> delivery payment 1
        listOfCases.add(Case(condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType == DeliveryPaymentType.FEES_ON_CUSTOMER /*&& order?.isCash() == true*/,
                value = CustomDetails(shgardiDebt = calculateShgardiDebt(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        toStore = order?.handlePrice(this),
                        formCustomer = ((order?.priceValue() ?: 0.0) + (order?.deliveryFee
                                ?: 0.0)).toString().sar())))

        // case merchant cash -> delivery payment 2
        listOfCases.add(Case(condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType == DeliveryPaymentType.FEES_ON_STORE /*&& order?.isCash() == true*/,
                value = CustomDetails(shgardiDebt = calculateShgardiDebt(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        toStore = ((order?.priceValue() ?: 0.0) - (order?.deliveryFee
                                ?: 0.0)).toString().sar(),
                        formCustomer = (order?.priceValue() ?: 0.0).toString().sar())))

        // case merchant cash -> delivery payment 3, 4
        listOfCases.add(Case(condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType in listOf(DeliveryPaymentType.STORE_PAYS_AMOUNT, DeliveryPaymentType.STORE_PAYS_IN_EXCESS_OF) /*&& order?.isCash() == true*/,
                value = CustomDetails(shgardiDebt = calculateShgardiDebt(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        toStore = ((order?.priceValue() ?: 0.0) - (order?.storeDiscount
                                ?: 0.0)).toString().sar(),
                        formCustomer = ((order?.priceValue() ?: 0.0) + (order?.deliveryFee
                                ?: 0.0)).toString().sar())))

        //case food online
        listOfCases.add(Case(condition = (order?.orderType == OrderType.FOOD.type) && order?.isOnline() == true,
                value = CustomDetails(
                        toStore = getString(R.string.paid),
                        formCustomer = getString(R.string.paid),
                        deliveryFee = getDeliveryFee()?.sar(),
                        shgardiDebt = calculateShgardiDebt((order?.deliveryFee
                                ?: 0.0) + (order?.extraFee
                                ?: 0.0) + (order?.extraStoreFee ?: 0.0)))) {
            tvFromCustomerStatic.text = getString(R.string.paid_through_wallet_to_store)
        })
        //todo final 8
        listOfCases.add(Case(condition = order?.orderType == OrderType.INTEGRATION.type,
                value = CustomDetails(
                        toStore = order?.finalTotal?.toString(),
                        formCustomer = order?.finalTotal?.toString(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        shgardiDebt = calculateShgardiDebt(order?.deliveryFee))))

        listOfCases.addIntegrationCases()

        // else
        listOfCases.add(Case(condition = true,
                value = CustomDetails(
                        toStore = order?.handlePrice(this),
                        formCustomer = order?.finalTotal?.toString()?.sar(),
                        deliveryFee = getDeliveryFee()?.sar(),
                        shgardiDebt = calculateShgardiDebt()
                )))

        val caseHandler = ScenarioHandler(listOfCases)

        return caseHandler.getValue() as? CustomDetails?
    }


    fun pickUpText(): String? {
        val listOfCases = arrayListOf<Case>()

        listOfCases.add(Case(condition = order?.orderType == OrderType.GROCERY.type, value = getString(R.string.nearest_grocery)))
        listOfCases.add(Case(condition = order?.orderType == OrderType.PHARMACY.type, value = getString(R.string.nearest_pharmacy)))

        // handle generic cases
        listOfCases.add(Case(condition = true, value = order?.pickupGeoLocation))

        val caseHandler = ScenarioHandler(listOfCases)

        return caseHandler.getValue() as? String?

    }


    fun calculateShgardiDebt(value: Double? = null): String? {

        val shgardiDebt = value?.toFloat()
                ?: round(((order?.deliveryFee ?: 0.0) - (/*(order?.promoDiscount
                        ?: 0.0) +*/ (order?.deliveryFeeAfterDiscount
                        ?: 0.0))).toFloat(), 2).toFloat()
        if (shgardiDebt.compareTo(0f) == 0) {
            return null
        }

        val debt = abs(shgardiDebt ?: 0f)

        return if (shgardiDebt ?: 0f > 0f)
            String.format(Locale.ENGLISH, getString(R.string.fee_added_to_wallet), debt) else String.format(Locale.ENGLISH, getString(R.string.fee_removed_from_wallet), debt)
    }

    fun getDeliveryFee(value: Double? = (order?.deliveryFee ?: 0.0) + (order?.extraFee
            ?: 0.0) + (order?.extraStoreFee ?: 0.0)): String? {
        return String.format(Locale.ENGLISH, getString(R.string.total_delivery_fee), value.toString())
    }

    fun String.sar(): String? {
        return "$this ${getString(R.string.sar)}"
    }


    private fun setPP() {
        if (!order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(this@NewInvoiceActivity).load(identityURL.plus(order?.buyerInfo?.profilePictureUrl)).into(ivUserPhoto)
    }

    private fun setInvoice() {
        if (!order?.invoiceImageUrl.isNullOrEmpty()) {
            layout_invoice_image_container.visibility = View.VISIBLE
            Glide.with(this@NewInvoiceActivity).load(orderingURL.plus(order?.invoiceImageUrl)).into(image_view_billing)
        }
    }

    fun setDropOff(): String? {
        return if (order?.dropOffGeoLocation.isNullOrEmpty()) getString(R.string.to_be_determined) else order?.dropOffGeoLocation
    }

    fun setNotes(): String? {
        return if (order?.notes.isNullOrBlank()) getString(R.string.no_notes) else order?.notes
    }

    private fun Order.setStatusIcon() {
        image_order_status.setImageDrawable(if (this.orderStatus in (OrderStatus.ASSIGNING_DRIVER..OrderStatus.DELIVERED)) getDrawable(R.drawable.vector_delivered) else getDrawable(R.drawable.ic_error_red))
    }

    private fun initListItems(items: ArrayList<Item>, extraItems: ArrayList<Item>) {
        if (!items.isNullOrEmpty()) {
            rvMainItems?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
            orderDetailsAdapter = OrderDetailsAdapter(items, this, order?.orderType ?: 0)
            rvMainItems?.adapter = orderDetailsAdapter
        }

        if (!extraItems.isNullOrEmpty()) {
            rvExtraStoreItems.visibility = View.VISIBLE
            rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
            extraStoreOrderDetailsAdapter = OrderDetailsAdapter(extraItems, this, order?.orderType
                    ?: 0)
            rvExtraStoreItems?.adapter = extraStoreOrderDetailsAdapter
        }
    }

    private fun ArrayList<Case>.addIntegrationCases() {
        //  old cases -> in case of OrderExtraInfo is empty
        if (order?.orderExtraInfo.isNullOrEmpty()) {
            // final 9,13 cash
            add(Case(condition = order?.isSystemIntegration() == true && order?.isCash() == true,
                    value = CustomDetails(
                            toStore = getString(R.string.paid),
                            formCustomer = order?.finalTotal?.toString()?.sar(),
                            deliveryFee = getDeliveryFee()?.sar(),
                            shgardiDebt = calculateShgardiDebt((order?.deliveryFee
                                    ?: 0.0) - (order?.finalTotal ?: 0.0)))) {
                tv_toStore_static.text = getString(R.string.paid_through_wallet_to_store)
            })

            // final 9,13 online
            add(Case(condition = order?.isSystemIntegration() == true
                    && order?.isOnline() == true,
                    value = CustomDetails(
                            toStore = getString(R.string.paid),
                            formCustomer = if (order?.finalTotal ?: 0.0 <= 0.0) getString(R.string.paid) else order?.finalTotal?.toString()?.sar(),
                            deliveryFee = getDeliveryFee()?.sar(),
                            shgardiDebt = calculateShgardiDebt((order?.deliveryFee
                                    ?: 0.0) - (order?.finalTotal ?: 0.0)))) {
                tv_toStore_static.text = getString(R.string.paid_through_wallet_to_store)
            })
            // final 11,12
            add(Case(condition = order?.isSystemIntegrationCash() == true,
                    value = CustomDetails(
                            toStore = if ((order?.price
                                            ?: 0.0) <= 0.0) "0.0".sar() else order?.priceValue()?.toString()?.sar(),
                            formCustomer = order?.finalTotal?.toString()?.sar(),
                            deliveryFee = getDeliveryFee()?.sar(),
                            shgardiDebt = if (order?.isCash() == true) calculateShgardiDebt() else calculateShgardiDebt((order?.deliveryFee
                                    ?: 0.0) - (order?.finalTotal ?: 0.0)))))

        }
        // new case for all system integration
        else
            add(Case(condition = order?.isAllOrderIntegration() == true,
                    value = CustomDetails(
                            toStore = order?.orderExtraInfoParsed?.Driver?.PayToStoreAmount?.toString()?.sar(),
                            formCustomer = order?.orderExtraInfoParsed?.Driver?.TakeFromCustomerAmount?.toString()?.sar(),
                            deliveryFee = getDeliveryFee()?.sar(),
                            shgardiDebt = calculateShgardiDebt(order?.orderExtraInfoParsed?.Partner?.WalletDueAMount)
                    )))

    }


}
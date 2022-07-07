package com.mnasat.nashmi.courier.presentation.invoiceorder

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.IShgardiMap
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.huawei.map_handler.ShgardiMarketOption
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.image_url.imageOrderingURL
import com.bumptech.glide.Glide
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewInvoiceBinding
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.orders.FinalOrderDetailsAdapter
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import kotlinx.android.synthetic.main.activity_new_invoice.*
import kotlinx.android.synthetic.main.new_invoice_details_card.*
import kotlinx.android.synthetic.main.order_details_bar.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*
import kotlin.math.abs

const val USER_CURRENT_LOCATION_TYPE = 1
const val PICKUP_LOCATION_MARKER = 2
const val DROP_OFF_LOCATION_MARKER = 3


@Deprecated("Use #HistoryOrderDetailsActivity instead")
class OrderDetailsActivity : BaseActivity<ActivityNewInvoiceBinding>() {

    val orderViewModel: InvoiceOrderViewModel by viewModel()

    var map: IShgardiMap? = null

    var order: Order? = Order()

    private var invoiceOrderProductsAdapter: InvoiceOrderProductsAdapter? = null
    private var extraStoreInvoiceOrderProductsAdapter: InvoiceOrderProductsAdapter? = null

    override val layoutRes: Int
        get() = R.layout.activity_new_invoice

    override fun initUI(savedInstanceState: Bundle?) {


//        val mapFragment = this.supportFragmentManager
//            .findFragmentById(R.id.fragment_map_pickup_location) as? ShgardiMapFragment
//        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
//            override fun onMapReady(iMyMap: IShgardiMap) {
//                map = iMyMap
//                initMap()
//                setMarkers()
//            }
//
//        })


        val orderId = intent?.getStringExtra(ORDER_ID)
        val isRunning = intent?.getBooleanExtra(IS_RUNNING, false)

        orderViewModel.getOrderDetails.value = Pair(orderId ?: "", isRunning ?: false)

        orderViewModel.orderDetails.observe(this@OrderDetailsActivity) {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    if (it.data?.response != null)
                        order = it?.data?.response?.order ?: Order()
                    val result = handleDifferentScenarios()
                    binding?.customDetails = result
                    binding?.activity = this@OrderDetailsActivity
                    binding?.order = order
                    setUi()

                }
                else -> {
                    doToast(
                        this,
                        String.format(Locale.ENGLISH, getString(R.string.api_limit_msg), 10)
                    )
                    finish()
                }
            }
        }


        // ivBack?.setOnClickListener { onBackPressed() }
        iv_back_black.setOnClickListener { onBackPressed() }

    }


    private fun initMap() {
        map?.uiSettingsIsRotateGesturesEnabled = false
        map?.uiSettingsIsCompassEnabled(false)
        //setMapStyle(map, this, TAG)
    }

    private fun setMarkers() {

        map ?: return

        if (!isLatLngEmptyOrNull(
                LatLng(
                    order?.pickupLocation?.latitude
                        ?: 0.0, order?.pickupLocation?.longitude ?: 0.0
                )
            )
        ) {

            val storeLatLng = ShgardiLatLng(
                order?.pickupLocation?.latitude
                    ?: 0.0, order?.pickupLocation?.longitude ?: 0.0
            )

            val markerOptions = ShgardiMarketOption().position(storeLatLng)
            markerOptions.title(getString(R.string.store))
            markerOptions.icon(R.drawable.ic_store, this@OrderDetailsActivity)
            map?.addMarker(markerOptions)
            map?.moveCamera(storeLatLng, 15f)
        }

        if (!isLatLngEmptyOrNull(
                LatLng(
                    order?.dropOffLocation?.latitude
                        ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0
                )
            )
        ) {

            val userLatLng = ShgardiLatLng(
                order?.dropOffLocation?.latitude
                    ?: 0.0, order?.dropOffLocation?.longitude ?: 0.0
            )

            val markerOptions = ShgardiMarketOption().position(userLatLng)
            markerOptions.title(getString(R.string.client))
            markerOptions.icon(R.drawable.ic_client, this@OrderDetailsActivity)
            map?.addMarker(markerOptions)
            map?.moveCamera(userLatLng, 15f)
        }

    }

    private fun setUi() {
        setMarkers()
        setPP()
        setStorePhoto()
        setDriverPhoto()
        setInvoice()
        //order?.setStatusIcon()
        inflateOrderItems()
    }

    private fun inflateOrderItems() {
        val items = arrayListOf<Item>()
        val extraItems = arrayListOf<Item>()

        if (!order?.items.isNullOrEmpty())
            order?.items?.forEach {
                it.itemDetailsModel = Parser.parseItemDetails(
                    it.itemDetail
                        ?: ""
                )

                if (it.isExtra == true)
                    extraItems.add(it) else items.add(it)
            }
        else
            layout_products.visibility = View.GONE

        initListItems(items, extraItems)
    }


    private fun handleDifferentScenarios(): CustomDetails? {
        val listOfCases = arrayListOf<Case>()

        // case normal cash
        listOfCases.add(
            Case(
                condition = order?.orderType in listOf(
                    OrderType.NORMAL.type,
                    OrderType.PACKAGE.type,
                    OrderType.GROCERY.type,
                    OrderType.PHARMACY.type
                ) && order?.isCash() == true,
                value = CustomDetails(
                    shgardiDebt = calculateShgardiDebt(),
                    deliveryFee = getDeliveryFee().sar(),
                    toStore = order?.handlePrice(this),
                    formCustomer = order?.finalTotalR?.toString()?.sar()
                )
            )
        )

        //case normal online
        listOfCases.add(
            Case(
                condition = (order?.orderType in listOf(
                    OrderType.NORMAL.type,
                    OrderType.PACKAGE.type,
                    OrderType.GROCERY.type,
                    OrderType.PHARMACY.type,
                    OrderType.MERCHANT.type
                )) && order?.isOnline() == true,
                value = CustomDetails(
                    toStore = order?.handlePrice(this),
                    formCustomer = getString(R.string.paid),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt(
                        (order?.deliveryFeeR
                            ?: 0.0) + (order?.priceValue() ?: 0.0) + (order?.extraFeeR
                            ?: 0.0) + (order?.extraStoreFeeR ?: 0.0)
                    )
                )
            )
        )

        // case merchant cash -> delivery payment 1
        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType == DeliveryPaymentType.FEES_ON_CUSTOMER /*&& order?.isCash() == true*/,
                value = CustomDetails(
                    shgardiDebt = calculateShgardiDebt(0.0),
                    deliveryFee = getDeliveryFee().sar(),
                    toStore = order?.handlePrice(this),
                    formCustomer = ((order?.priceValue() ?: 0.0) + (order?.deliveryFeeR
                        ?: 0.0)).toString().sar()
                )
            )
        )

        // case merchant cash -> delivery payment 2
        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType == DeliveryPaymentType.FEES_ON_STORE /*&& order?.isCash() == true*/,
                value = CustomDetails(
                    shgardiDebt = calculateShgardiDebt(0.0),
                    deliveryFee = getDeliveryFee().sar(),
                    toStore = ((order?.priceValue() ?: 0.0) - (order?.deliveryFeeR
                        ?: 0.0)).toString().sar(),
                    formCustomer = (order?.priceValue() ?: 0.0).toString().sar()
                )
            )
        )

        // case merchant cash -> delivery payment 3, 4
        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.MERCHANT.type && order?.deliveryPaymentType in listOf(
                    DeliveryPaymentType.STORE_PAYS_AMOUNT,
                    DeliveryPaymentType.STORE_PAYS_IN_EXCESS_OF
                ) /*&& order?.isCash() == true*/,
                value = CustomDetails(
                    shgardiDebt = calculateShgardiDebt(0.0),
                    deliveryFee = getDeliveryFee().sar(),
                    toStore = ((order?.priceValue() ?: 0.0) - (order?.storeDiscountR
                        ?: 0.0)).toString().sar(),
                    formCustomer = ((order?.priceValue()
                        ?: 0.0) + (order?.deliveryFeeAfterDiscountR
                        ?: 0.0)).toString().sar()
                )
            )
        )

        //case food online
        listOfCases.add(Case(
            condition = (order?.orderType == OrderType.FOOD.type) && order?.isOnline() == true,
            value = CustomDetails(
                toStore = getString(R.string.paid),
                formCustomer = getString(R.string.paid),
                deliveryFee = getDeliveryFee().sar(),
                shgardiDebt = calculateShgardiDebt(
                    (order?.deliveryFeeR
                        ?: 0.0) + (order?.extraFeeR
                        ?: 0.0) + (order?.extraStoreFeeR ?: 0.0)
                )
            )
        ) {
            tvFromCustomerStatic.text = getString(R.string.paid_through_wallet_to_store)
        })

        //case food cash
        listOfCases.add(
            Case(
                condition = (order?.orderType == OrderType.FOOD.type) && order?.isOnline() == false,
                value = CustomDetails(
                    toStore = getToStoreInFood(),
                    formCustomer = order?.finalTotalR?.toString()?.sar(),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt(
                        ((order?.deliveryFeeR ?: 0.0) - (order?.deliveryFeeAfterDiscountR
                            ?: 0.0)) + (order?.cashbackVoucherValueR ?: 0.0) + (order?.extraFeeR
                            ?: 0.0) + (order?.extraStoreFeeR ?: 0.0)
                    )
                )
            )
        )

        //todo final 8
        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.INTEGRATION.type,
                value = CustomDetails(
                    toStore = order?.finalTotalR?.toString(),
                    formCustomer = order?.finalTotalR?.toString(),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt(order?.deliveryFeeR)
                )
            )
        )

        listOfCases.addIntegrationCases()

        // else
        listOfCases.add(
            Case(
                condition = true,
                value = CustomDetails(
                    toStore = order?.handlePrice(this),
                    formCustomer = order?.finalTotalR?.toString()?.sar(),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt()
                )
            )
        )

        val caseHandler = InvoiceOrderScenarioHandler(listOfCases)
        return caseHandler.getValue() as? CustomDetails?
    }

    private fun getToStoreInFood(): String? {

        if (order?.partnerPromoDiscountR != null && order?.cashbackVoucherValueR != null) {
            val disounts = order?.partnerPromoDiscountR!!
            return ((order?.priceValue() ?: 0.0) - (disounts)).toString().sar()
        }
        return ((order?.priceValue() ?: 0.0)).toString().sar()
        // if (order?.cashbackVoucherValueR!=null)

    }


    fun pickUpText(): String? {
        val listOfCases = arrayListOf<Case>()

        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.GROCERY.type,
                value = getString(R.string.nearest_grocery)
            )
        )
        listOfCases.add(
            Case(
                condition = order?.orderType == OrderType.PHARMACY.type,
                value = getString(R.string.nearest_pharmacy)
            )
        )

        // handle generic cases
        listOfCases.add(Case(condition = true, value = order?.pickupGeoLocation))

        val caseHandler = InvoiceOrderScenarioHandler(listOfCases)

        return caseHandler.getValue() as? String?

    }


    fun calculateShgardiDebt(value: Double? = null): String? {

        val shgardiDebt = value?.toFloat()
            ?: round(
                ((order?.deliveryFeeR ?: 0.0) - (/*(order?.promoDiscount
                        ?: 0.0) +*/ (order?.deliveryFeeAfterDiscountR
                    ?: 0.0))).toFloat(), 2
            ).toFloat()
        if (shgardiDebt.compareTo(0f) == 0) {
            return null
        }

        val debt = abs(shgardiDebt)

        return if (shgardiDebt > 0f)
            String.format(
                Locale.ENGLISH,
                getString(R.string.fee_added_to_wallet),
                debt
            ) else String.format(Locale.ENGLISH, getString(R.string.fee_removed_from_wallet), debt)
    }

    fun getDeliveryFee(
        value: Double? = (order?.deliveryFeeR ?: 0.0) + (order?.extraFeeR
            ?: 0.0) + (order?.extraStoreFeeR ?: 0.0)
    ): String {
        return String.format(
            Locale.ENGLISH,
            getString(R.string.total_delivery_fee),
            value.toString()
        )
    }

    fun String.sar(): String {
        return "$this ${getString(R.string.sar)}"
    }


    private fun setPP() {
        if (!order?.buyerInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(this@OrderDetailsActivity)
                .load(imageIdentityURL.plus(order?.buyerInfo?.profilePictureUrl))
                .into(iv_user_photo)
    }

    private fun setStorePhoto() {
        if (!order?.storeInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(this@OrderDetailsActivity)
                .load(imageIdentityURL.plus(order?.storeInfo?.profilePictureUrl))
                .into(iv_storePhoto)
    }

    private fun setDriverPhoto() {
        if (!order?.driverInfo?.profilePictureUrl.isNullOrEmpty())
            Glide.with(this@OrderDetailsActivity)
                .load(imageIdentityURL.plus(order?.driverInfo?.profilePictureUrl))
                .into(iv_driver_photo)
    }

    private fun setInvoice() {
        if (!order?.invoiceImageUrl.isNullOrEmpty()) {
            layout_invoice_image_container.visibility = View.VISIBLE
            Glide.with(this@OrderDetailsActivity)
                .load(imageOrderingURL.plus(order?.invoiceImageUrl))
                .into(image_view_billing)
        }
    }

    fun setDropOff(): String? {
        return if (order?.dropOffGeoLocation.isNullOrEmpty()) getString(R.string.to_be_determined) else order?.dropOffGeoLocation
    }

    fun setNotes(): String? {
        return if (order?.notes.isNullOrBlank()) getString(R.string.no_notes) else order?.notes
    }

//    private fun Order.setStatusIcon() {
//        image_order_status.setImageDrawable(
//            if (this.orderStatus in (OrderStatus.ASSIGNING_DRIVER..OrderStatus.DELIVERED)) ContextCompat.getDrawable(
//                this@OrderDetailsActivity, R.drawable.vector_delivered
//            ) else ContextCompat.getDrawable(this@OrderDetailsActivity, R.drawable.ic_error_red)
//        )
//    }

    private fun initListItems(items: ArrayList<Item>, extraItems: ArrayList<Item>) {
        if (!items.isNullOrEmpty()) {
            if (order?.isFood() == true) {
                text_price.isVisible = true
                CoroutineScope(Dispatchers.IO).launch {
                    val finalList = withContext(Dispatchers.IO) {
                        val mainList = mutableListOf<CustomOrderItemHandler>()
                        items.forEach { item ->
                            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
                            val additions = mutableListOf<ItemModel>()
                            additions.addAll(itemsModel?.additions ?: return@forEach)
                            additions.addAll(itemsModel.options ?: return@forEach)

                            mainList.add(
                                CustomOrderItemHandler(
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
                        rvMainItems?.layoutManager = LinearLayoutManager(
                            this@OrderDetailsActivity,
                            RecyclerView.VERTICAL,
                            false
                        )
                        rvMainItems?.adapter =
                            FinalOrderDetailsAdapter(finalList, this@OrderDetailsActivity)
                    }
                }
            } else {
                rvMainItems?.layoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
                invoiceOrderProductsAdapter =
                    InvoiceOrderProductsAdapter(items, this, order?.orderType ?: 0)
                rvMainItems?.adapter = invoiceOrderProductsAdapter
            }
        }
        if (!extraItems.isNullOrEmpty()) {
            if (order?.isFood() == false) {
                rvExtraStoreItems.visibility = View.VISIBLE
                rvExtraStoreItems?.layoutManager = LinearLayoutManager(this)
                extraStoreInvoiceOrderProductsAdapter = InvoiceOrderProductsAdapter(
                    extraItems, this, order?.orderType
                        ?: 0
                )
                rvExtraStoreItems?.adapter = extraStoreInvoiceOrderProductsAdapter
            }
        }
    }


    private fun ArrayList<Case>.addIntegrationCases() {
        //  old cases -> in case of OrderExtraInfo is empty
        if (order?.orderExtraInfo.isNullOrEmpty()) {
            // final 9,13 cash
            add(Case(
                condition = order?.isSystemIntegration() == true && order?.isCash() == true,
                value = CustomDetails(
                    toStore = getString(R.string.paid),
                    formCustomer = order?.finalTotalR?.toString()?.sar(),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt(
                        (order?.deliveryFeeR
                            ?: 0.0) - (order?.finalTotalR ?: 0.0)
                    )
                )
            ) {
                tv_toStore_static.text = getString(R.string.paid_through_wallet_to_store)
            })

            // final 9,13 online
            add(Case(
                condition = order?.isSystemIntegration() == true
                        && order?.isOnline() == true,
                value = CustomDetails(
                    toStore = getString(R.string.paid),
                    formCustomer = if (order?.finalTotalR ?: 0.0 <= 0.0) getString(R.string.paid) else order?.finalTotalR?.toString()
                        ?.sar(),
                    deliveryFee = getDeliveryFee().sar(),
                    shgardiDebt = calculateShgardiDebt(
                        (order?.deliveryFeeR
                            ?: 0.0) - (order?.finalTotalR ?: 0.0)
                    )
                )
            ) {
                tv_toStore_static.text = getString(R.string.paid_through_wallet_to_store)
            })
            // final 11,12
            add(
                Case(
                    condition = order?.isSystemIntegrationCash() == true,
                    value = CustomDetails(
                        toStore = if ((order?.priceR
                                ?: 0.0) <= 0.0
                        ) "0.0".sar() else order?.priceValue()?.toString()?.sar(),
                        formCustomer = order?.finalTotalR?.toString()?.sar(),
                        deliveryFee = getDeliveryFee().sar(),
                        shgardiDebt = if (order?.isCash() == true) calculateShgardiDebt() else calculateShgardiDebt(
                            (order?.deliveryFeeR
                                ?: 0.0) - (order?.finalTotalR ?: 0.0)
                        )
                    )
                )
            )

        }
        // new case for all system integration
        else {
            val driver = order?.orderExtraInfoParsed?.Driver
            add(
                Case(
                    condition = order?.isAllOrderIntegration() == true,
                    value = CustomDetails(
                        toStore = driver?.PayToStoreAmountR?.toString()?.sar(),
                        formCustomer = driver?.TakeFromCustomerAmountR?.toString()?.sar(),
                        deliveryFee = getDeliveryFee(driver?.FareDueAmountR).sar(),
                        shgardiDebt = calculateShgardiDebt(driver?.WalletDueAmountR)
                    )
                )
            )
        }

    }


}
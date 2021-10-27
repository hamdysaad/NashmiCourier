package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.huawei.map_handler.*
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.DialogHandler
import com.mnasat.nashmi.courier.clean.presentation.order_process.handlers.NavigationHandler
import com.mnasat.nashmi.courier.databinding.ActivityFinalOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.changedriverstatus.ChangeDriverStatusCustomDialog
import com.mnasat.nashmi.courier.presentation.dialog.ConfirmOrderFromPartnerDialog
import com.mnasat.nashmi.courier.presentation.dialog.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.final_activity_new_order_process.*
import kotlinx.android.synthetic.main.normal_order_proccess_layout.*
import kotlinx.android.synthetic.main.order_payment_info.*
import kotlinx.android.synthetic.main.order_process_details.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*

class NewOrderProcessActivity : CourierAppBaseActivity<ActivityFinalOrderProcessBinding>() {
    var dialog: NewOrderProcessBottomSheet? = null
    private val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

    private var map: IShgardiMap? = null

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    private var startForResult: ActivityResultLauncher<Intent>? = null

    val chatUnreadMessagesEventSingle by inject<ChatUnreadMessagesEventSingle>()


    val orderModel: OrderModel?
        get() = orderProcessViewModel.orderModelLD.value

    override fun initUI(savedInstanceState: Bundle?) {

        initMap()

        initVars()

        observeOrderDetails()

        collectChannelEvents()

    }

    private fun initVars() {
        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                refreshApi()
            }
    }

    private fun collectChannelEvents() {

        lifecycleScope.launchWhenStarted {

            orderProcessViewModel.channel.collectLatest { event ->
                when (event) {
                    NewOrderProcessViewModel.OrderProcessEvent.OrderFinished -> {
                        finishOrder()
                    }

                    NewOrderProcessViewModel.OrderProcessEvent.StoreNotConfirmedPickup -> {
                        ConfirmOrderFromPartnerDialog(this@NewOrderProcessActivity).showDialog(
                            object :
                                OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                                override fun onDialogConfirmed() {
                                    orderModel?.let { it1 ->
                                        orderProcessViewModel.invokePartnerUserConfirmed(it1)
                                    }
                                }
                            })
                    }
                    NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled -> {
                        MainActivity.sendRefreshCurrentOrdersBoradCast(this@NewOrderProcessActivity)
                        doToast(this@NewOrderProcessActivity, getString(R.string.order_cancelled))
                        onBackPressed()
                    }
                    is NewOrderProcessViewModel.OrderProcessEvent.HandleLoading -> {
                        if (event.isLoading) showDialogLoading() else hideDialogLoading()
                    }
                }
            }
        }
    }

    private fun observeOrderDetails() {
        val orderId: String? = intent?.getStringExtra(EXTRA_ORDER_ID)

        orderProcessViewModel.getOrderDetails(orderId)

        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            Timber.e("orderModelLD fired ${it.toString()}")
            if (checkOrderIsNull())
                return@observe

            if (map == null)
                initMap()

            if (dialog == null)
                dialog =
                    NewOrderProcessBottomSheet(this@NewOrderProcessActivity, orderProcessViewModel)

            dialog?.show()

            handleChatUnreadMessages()

            binding?.activity = this@NewOrderProcessActivity

            orderProcessViewModel.getOrderPaymentInfo().controlVisibilityContainers(
                cash_from_user_container, cash_to_store_container,
                estimated_cost_container, delimiter2
            )

        }
    }

    private fun handleChatUnreadMessages() {
        chatUnreadMessagesEventSingle.registerUnReadMessages(
            orderModel?.id,
            this@NewOrderProcessActivity
        ) {

            dialog?.binding?.includeOrderUserInfo?.tvNumberOfMessagesChatOrderProcess?.apply {
                isVisible = it != 0
                text = if (it == 0) null else it.toString()
            }
        }

    }


    private fun finishOrder() {
        dialog?.dismiss()
        hideDialogLoading()

        MainActivity.sendShowDialogRatingAction(this@NewOrderProcessActivity, orderModel)
    }

    private fun initMap() {
        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {

                map = iMyMap

                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)

                addMarkersAndAnimate()

            }

        })
    }

    private fun addMarkersAndAnimate() {
        try {
            getCurrentLocation { location ->

                location ?: return@getCurrentLocation

                val myLatLng = ShgardiLatLng(
                    location.latitude, location.longitude
                )
                val markerOptions = ShgardiMarketOption().position(
                    myLatLng
                )
                markerOptions.title(getString(R.string.you))
                markerOptions.icon(
                    R.drawable.ic_shgardi_current_location,
                    this@NewOrderProcessActivity
                )
                map?.addMarker(markerOptions)
                map?.animateCamera(myLatLng, 13f)


                val pickupLatLng = ShgardiLatLng(
                    orderModel?.pickupLocation?.latitude ?: 0.0,
                    orderModel?.pickupLocation?.longitude ?: 0.0
                )

                if (!isShgardiLatLngEmpty(pickupLatLng)) {
                    val markerOptions2 = ShgardiMarketOption().position(pickupLatLng)
                    markerOptions2.title(getString(R.string.pick_up))
                    markerOptions2.icon(
                        if (orderModel?.orderType == OrderType.INTEGRATION)
                            R.drawable.bask
                        else
                            R.drawable.bitmap_store_new,
                        this@NewOrderProcessActivity
                    )
                    map?.addMarker(markerOptions2)

                }

                val dropOffLatLng = ShgardiLatLng(
                    orderModel?.dropOffLocation?.latitude ?: 0.0,
                    orderModel?.dropOffLocation?.longitude ?: 0.0
                )

                if (!isShgardiLatLngEmpty(dropOffLatLng)) {
                    val markerOptions3 = ShgardiMarketOption().position(
                        dropOffLatLng
                    )
                    markerOptions3.title(getString(R.string.drop_off))
                    markerOptions3.icon(
                        R.drawable.bitmap_user,
                        this@NewOrderProcessActivity
                    )

                    try {
                        map?.addMarker(markerOptions3)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                //map?.setCameraPosition(arrayListOf(myLatLng, pickupLatLng, dropOffLatLng), true)


            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override val layoutRes: Int
        get() = R.layout.activity_final_order_process

    companion object {
        fun start(
            activity: Activity,
            startForResult: ActivityResultLauncher<Intent>?,
            orderId: String?
        ) {

            startForResult?.launch(
                Intent(activity, NewOrderProcessActivity::class.java).putExtra(
                    EXTRA_ORDER_ID, orderId
                )
            )
        }
    }

    fun showPickupToDropOff() {
        ClickUtills.canClick {
            checkInternetConnection {
                orderModel?.showGoogleMapPickupToDropOff(this@NewOrderProcessActivity)
            }
        }

    }

    fun showCurrentToPickup() {
        ClickUtills.canClick {
            getCurrentLocation { location ->
                location ?: return@getCurrentLocation
                checkInternetConnection {
                    orderModel?.showCurrentToPickup(this@NewOrderProcessActivity, location)
                }
            }
        }
    }

    fun cancelOrder() {

        ClickUtills.canClick {
            try {

                if (checkOrderIsNull())
                    return@canClick

                checkInternetConnection {

                    DialogHandler.showCancelOrderDialog(
                        this@NewOrderProcessActivity,
                        orderModel?.getOrderTypeEnum()?.type ?: OrderType.FOOD,
                        orderModel?.orderStatus
                    ) { reason, extra ->
                        orderProcessViewModel.cancelOrderBySocket(extra, reason)
                    }
                }

            } catch (ex: java.lang.Exception) {
                ex.printStackTrace()
                onBackPressed()
            }
        }

    }

    private fun checkOrderIsNull(): Boolean {
        if (orderModel == null) {
            doToast(this@NewOrderProcessActivity, getString(R.string.something_went_wrong))
            onBackPressed()
            return true
        }
        return false
    }

    fun navigateToOrderDetails() {
        ClickUtills.canClick {
            NavigationHandler.navigateToOrderDetails(this@NewOrderProcessActivity, orderModel?.id)
        }
    }

    fun navigateToPutPriceFragment() {
        ClickUtills.canClick {
            NavigationHandler.navigateToPutPriceFragment(
                startForResult,
                this@NewOrderProcessActivity,
                orderModel?.id
            )
        }
    }

    fun navigateToEitherWhatsappOrChat() {

        ClickUtills.canClick {
            if (orderModel?.orderType == com.mnasat.nashmi.courier.presentation.utiles.OrderType.INTEGRATION.type) {
                goToWhatsappIfNotInContacts(
                    this@NewOrderProcessActivity,
                    orderModel?.buyerInfo?.phoneNumber
                )
            } else
                navigateToChat()
        }
    }

    fun navigateToChat() {

        checkInternetConnection {

            val order = orderModel
            val chatOtherSideInfo = ChatOtherSideInfo(
                order?.buyerInfo?.fullName ?: "", order?.buyerInfo?.phoneNumber ?: "",
                OtherSideLocation(
                    order?.dropOffLocation?.latitude ?: 0.0,
                    order?.dropOffLocation?.longitude
                )
            )
            NavigationHandler.navigateToChat(
                this,
                order?.id ?: "",
                chatOtherSideInfo
            )
        }

    }

    fun navigateToIssueInvoice() {
        navigateToPutPriceFragment()
    }


    fun updateOrderStatus() {

        when (orderModel?.orderStatus) {
            OrderStatus.DRIVER_ASSIGNED -> {
                if (orderModel?.orderType == OrderType.FOOD && GeneralConfig.instance?.foodRestriction == true) {
                    orderModel?.checkIfCourierInRangeInFood(this@NewOrderProcessActivity) {
                        if (!it) {
                            doToast(
                                this@NewOrderProcessActivity,
                                getString(R.string.you_re_still_out_of_range)
                            )
                            return@checkIfCourierInRangeInFood
                        }
                        showConfirmDialogAndInvokeUpdateOrderStatus()
                        return@checkIfCourierInRangeInFood
                    }
                }
                showConfirmDialogAndInvokeUpdateOrderStatus()

            }
            OrderStatus.PICKING_UP -> {
                if (orderModel?.needInvoice() == true) {
                    NavigationHandler.navigateToPutPriceFragment(
                        startForResult,
                        this@NewOrderProcessActivity,
                        orderModel?.id
                    )
                    return
                }
                showConfirmDialogAndInvokeUpdateOrderStatus()

            }
            OrderStatus.DELIVERING -> {
                if (orderModel?.isPaid == false && orderModel?.paymentType != PaymentType.Cash) {
                    doToast(
                        this@NewOrderProcessActivity,
                        getString(R.string.ask_customer_to_pay)
                    )
                    return
                }

                if (orderModel?.isDelivered == false && orderModel?.paymentType != PaymentType.Cash) {
                    DialogHandler.showOrderAlertConfirmDialog(this@NewOrderProcessActivity) {
                        orderProcessViewModel.showUserConfirmedMode()
                    }
                    return
                }

                if (orderModel?.orderType in listOf(
                        OrderType.SYSTEM_INTEGRATION,
                        OrderType.SYSTEM_INTEGRATION_CASH,
                        OrderType.SYSTEM_INTEGRATION_CASH_SILENT,
                        OrderType.SYSTEM_INTEGRATION_SILENT
                    )
                ) {
                    getCurrentLocation {
                        it ?: return@getCurrentLocation

                        if (!isDriverInRange(
                                it.latitude,
                                it.longitude,
                                orderModel?.dropOffLocation?.latitude,
                                orderModel?.dropOffLocation?.longitude
                            )
                        ) {
                            doToast(
                                this@NewOrderProcessActivity,
                                getString(R.string.change_status_customer)
                            )
                            return@getCurrentLocation
                        }
                        showConfirmDialogAndInvokeUpdateOrderStatus()
                    }
                    return
                }
                showConfirmDialogAndInvokeUpdateOrderStatus()

            }
            else -> showConfirmDialogAndInvokeUpdateOrderStatus()

        }


    }

    private fun showConfirmDialogAndInvokeUpdateOrderStatus() {
        changeDriverStatusCustomDialog.showDialog(
            this@NewOrderProcessActivity,
            object : ChangeDriverStatusCustomDialog.ChangeStatusListener {
                override fun changeStatus(id: Int) {
                    orderProcessViewModel.invokeOrderUpdateStatus()
                }
            })
    }

    private fun refreshApi() = orderProcessViewModel.getOrderDetails(orderModel?.id)

    fun navigateToVideoTutorial() = ClickUtills.canClick {
        NavigationHandler.navigateToVideTutorial(this@NewOrderProcessActivity)
    }

    fun navigateToCustomerSupport() = ClickUtills.canClick {
        NavigationHandler.navigateToCustomerSupport(this@NewOrderProcessActivity)
    }

    fun navigateToComplaint() = NavigationHandler.navigateToComplaintRunningOrder(
        this@NewOrderProcessActivity, orderModel?.id, orderModel?.orderType, orderModel?.orderNumber
    )

    fun callUser() =
        DialogHandler.showCallUserDialog(orderModel?.buyerInfo, this@NewOrderProcessActivity)


    fun navigateToCustomerProfileActivity() = NavigationHandler.navigateToCustomerProfileActivity(
        this@NewOrderProcessActivity,
        orderModel?.id
    )
}
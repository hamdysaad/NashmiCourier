package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.data_layer.Status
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
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.models.PaymentType
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.final_activity_new_order_process.*
import kotlinx.android.synthetic.main.order_process_details.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity : CourierAppBaseActivity<ActivityFinalOrderProcessBinding>() {
    var dialog: NewOrderProcessBottomSheet? = null
    private val changeDriverStatusCustomDialog = ChangeDriverStatusCustomDialog()

    private var map: IShgardiMap? = null

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    private var startForResult: ActivityResultLauncher<Intent>? = null

    val orderModel: OrderModel?
        get() = orderProcessViewModel.orderModelLD.value

    override fun initUI(savedInstanceState: Bundle?) {

        initMap()

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                refreshApi()
            }

        val orderId: String? = intent?.getStringExtra(EXTRA_ORDER_ID)

        orderProcessViewModel.getOrderDetails(orderId)

        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            if (checkOrderIsNull())
                return@observe

            if (dialog == null)
                dialog =
                    NewOrderProcessBottomSheet(this@NewOrderProcessActivity, orderProcessViewModel)

            dialog?.show()


        }

        lifecycleScope.launchWhenStarted {

            orderProcessViewModel.channelFlow.collectLatest { event ->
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
                                            .observe(this@NewOrderProcessActivity) {
                                                hideDialogLoading()
                                                when (it.status) {
                                                    Status.LOADING -> showDialogLoading()
                                                    else -> {
                                                        refreshApi()
                                                    }
                                                }
                                            }

                                    }
                                }
                            })
                    }
                    NewOrderProcessViewModel.OrderProcessEvent.OrderCanceled -> {
                        MainActivity.sendRefreshCurrentOrdersBoradCast(this@NewOrderProcessActivity)
                        doToast(this@NewOrderProcessActivity, getString(R.string.order_cancelled))
                        onBackPressed()
                    }
                }
            }
        }


    }

    private fun finishOrder() {
        MainActivity.sendShowDialogRatingAction(this@NewOrderProcessActivity, orderModel)
        onBackPressed()
    }

    private fun initMap() {
        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {

                map = iMyMap

                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)

                val observer = Observer<OrderModel?> { orderModel ->
                    orderModel ?: return@Observer

                    getCurrentLocation { location ->

                        location ?: return@getCurrentLocation

                        val myLatLng = ShgardiLatLng(
                            location.latitude ?: 0.0, location.longitude ?: 0.0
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


                        if (!isShgardiLatLngEmpty(
                                ShgardiLatLng(
                                    orderModel.pickupLocation?.latitude ?: 0.0,
                                    orderModel.pickupLocation?.longitude ?: 0.0
                                )
                            )
                        ) {
                            val markerOptions2 = ShgardiMarketOption().position(
                                ShgardiLatLng(
                                    orderModel.pickupLocation?.latitude ?: 0.0,
                                    orderModel.pickupLocation?.longitude ?: 0.0
                                )
                            )
                            markerOptions2.title(getString(R.string.pick_up))
                            markerOptions2.icon(
                                if (orderModel.orderType == OrderType.INTEGRATION)
                                    R.drawable.bask
                                else
                                    R.drawable.bitmap_store_new,
                                this@NewOrderProcessActivity
                            )
                            map?.addMarker(markerOptions2)

                        }

                        if (!isShgardiLatLngEmpty(
                                ShgardiLatLng(
                                    orderModel.dropOffLocation?.latitude ?: 0.0,
                                    orderModel.dropOffLocation?.longitude ?: 0.0
                                )
                            )
                        ) {
                            val markerOptions3 = ShgardiMarketOption().position(
                                ShgardiLatLng(
                                    orderModel.dropOffLocation?.latitude ?: 0.0,
                                    orderModel.dropOffLocation?.longitude ?: 0.0
                                )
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

                    }


                }

                orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity, observer)

                 orderProcessViewModel.orderModelLD.removeObserver(observer)

            }

        })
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
                            .observe(this@NewOrderProcessActivity) {
                                hideDialogLoading()
                                when (it.status) {
                                    Status.LOADING -> showDialogLoading()
                                    else -> refreshApi()
                                }
                            }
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

    fun checkNeedInvoiceThenNavigate() {
        if (orderModel?.needInvoice() == false)
            navigateToOrderDetails()
        else navigateToPutPriceFragment()
    }


    fun updateOrderStatus() {

        when (orderModel?.orderStatus) {
            OrderStatus.DRIVER_ASSIGNED -> {
                if (orderModel?.orderType == OrderType.FOOD && GeneralConfig.instance?.foodRestriction == true) {
                    checkIfCourierInRangeInFood {
                        showConfirmDialogAndInvokeUpdateOrderStatus()
                    }
                    return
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
                            .observe(this@NewOrderProcessActivity) {
                                hideDialogLoading()
                                when (it.status) {
                                    Status.LOADING -> showDialogLoading()
                                    else -> {
                                    }
                                }
                            }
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
                        .observe(this@NewOrderProcessActivity) {
                            hideDialogLoading()
                            when (it.status) {
                                Status.LOADING -> showDialogLoading()
                                else -> {
                                }
                            }
                        }
                }
            })
    }

    fun refreshApi() {
        orderProcessViewModel.getOrderDetails(orderModel?.id)
    }

    private fun checkIfCourierInRangeInFood(callback: () -> Unit) {
        getCurrentLocation {
            it ?: return@getCurrentLocation
            if (!isDriverInRange(
                    it.latitude,
                    it.longitude,
                    orderModel?.pickupLocation?.latitude,
                    orderModel?.pickupLocation?.longitude,
                    GeneralConfig.instance?.distanceRange ?: 0
                )
            ) {
                doToast(
                    this@NewOrderProcessActivity,
                    getString(R.string.you_re_still_out_of_range)
                )
                return@getCurrentLocation
            }
            callback()

        }
    }

    fun navigateToVideoTutorial() {
        ClickUtills.canClick {
            NavigationHandler.navigateToVideTutorial(this@NewOrderProcessActivity)
        }
    }

    fun navigateToCustomerSupport() {
        ClickUtills.canClick {
            NavigationHandler.navigateToCustomerSupport(this@NewOrderProcessActivity)
        }
    }

    fun navigateToComplaint() {
        //todo
    }

    fun callUser(){
        DialogHandler.showCallUserDialog(orderModel?.buyerInfo, this@NewOrderProcessActivity)
    }

}
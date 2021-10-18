package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.ObservableField
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.domain.entities.ChatOtherSideInfo
import base.shgardi.basestructure.domain.entities.OtherSideLocation
import base.shgardi.basestructure.huawei.map_handler.IShgardiMap
import base.shgardi.basestructure.huawei.map_handler.ShgardiMapFragment
import base.shgardi.basestructure.huawei.map_handler.ShgardiOnMapReadyCallback
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.dialog.ClientWalletInfoDialog
import com.mnasat.nashmi.courier.presentation.dialog.ConfirmOrderFromPartnerDialog
import com.mnasat.nashmi.courier.presentation.dialog.OrderAlertConfirmOrderDialog
import com.mnasat.nashmi.courier.presentation.invoiceorder.OrderDetailsActivity
import com.mnasat.nashmi.courier.presentation.issueinvoice.IssueInvoiceActivity
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity : CourierAppBaseActivity<ActivityNewOrderProcessBinding>() {

    private var map: IShgardiMap? = null

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    private var startForResult: ActivityResultLauncher<Intent>? = null

    val orderModel: OrderModel?
        get() = orderProcessViewModel.orderModelLD.value

    // observable fields
    val showCancelButtonObs = ObservableField<Boolean>()
    val orderStatusBtnObs = ObservableField<String>()
    val orderStatusTextObs = ObservableField<String>()
    val showInvoiceBtnObs = ObservableField<Boolean>()

    override fun initUI(savedInstanceState: Bundle?) {

        initMap()

        startForResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {

                orderProcessViewModel.getOrderDetails(orderModel?.id)
            }

        val orderId: String? = intent?.getStringExtra(EXTRA_ORDER_ID)

        orderProcessViewModel.getOrderDetails(orderId)

        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            if (checkOrderIsNull())
                return@observe

            // todo handle different order types
            showInvoiceBtnObs.set(it?.needInvoice())
            orderStatusBtnObs.set(it?.getOrderStepBtnText(this@NewOrderProcessActivity))
            orderStatusTextObs.set(it?.getOrderStepTvText(this@NewOrderProcessActivity))

            if(it?.updateOrderStatusIfInvoiceIssued() == true)
                //todo update order status

            binding?.activity = this@NewOrderProcessActivity

        }

        lifecycleScope.launchWhenStarted {
            orderProcessViewModel.channelFlow.collectLatest { event ->
                when (event) {
                    NewOrderProcessViewModel.OrderProcessEvent.OrderFinished -> {
                        finishOrder()
                    }
                    NewOrderProcessViewModel.OrderProcessEvent.RefreshOrder -> MainActivity.sendRefreshCurrentOrdersBoradCast(
                        this@NewOrderProcessActivity
                    )
                    NewOrderProcessViewModel.OrderProcessEvent.StoreNotConfirmedPickup -> {
                        ConfirmOrderFromPartnerDialog(this@NewOrderProcessActivity).showDialog(
                            object :
                                OrderAlertConfirmOrderDialog.OrderAlertDialogInterface {
                                override fun onDialogConfirmed() {
                                    orderModel?.let { it1 ->

                                        orderProcessViewModel.invokePartnerUserConfirmed(
                                            it1
                                        )
                                        orderProcessViewModel.getOrderDetails(orderModel?.id)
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
            supportFragmentManager.findFragmentById(R.id.fragment_map_order_process) as? ShgardiMapFragment
        mapFragment?.getMapAsync(object : ShgardiOnMapReadyCallback {
            override fun onMapReady(iMyMap: IShgardiMap) {

                map = iMyMap

                map?.uiSettingsIsRotateGesturesEnabled = false
                map?.uiSettingsIsCompassEnabled(false)

                try {

                    // todo observe liveData

                    // observeLiveData()

                } catch (e: Exception) {
                }
            }

        })
    }

    override val layoutRes: Int
        get() = R.layout.activity_new_order_process

    companion object {
        fun start(activity: Activity, orderId: String?) {
            activity.startActivity(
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
                    val cancelOrderDialog = CancelOrderDialog()
                    cancelOrderDialog.showDialog(
                        this@NewOrderProcessActivity,
                        object : CancelOrderDialog.ConfirmOrderCanclationListener {

                            override fun onConfirm(reason: OrderCancelReason, extra: String?) {

                                orderProcessViewModel.cancelOrderBySocket(CancelOrderModel().apply {
                                    orderId = orderModel?.id
                                    if (!extra.isNullOrEmpty()) cancellationReasonDesc = extra
                                    cancellationReasonId = "" + reason.id

                                })

                            }
                        },
                        orderModel?.getOrderTypeEnum()?.type ?: OrderType.FOOD,
                        orderModel?.orderStatus
                    )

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

    fun showClientWalletInfo() {
        ClickUtills.canClick {
            ClientWalletInfoDialog(this@NewOrderProcessActivity).showDialog()
        }
    }

    fun navigateToOrderDetails() {
        ClickUtills.canClick {
            startActivity(
                Intent(this, OrderDetailsActivity::class.java).putExtra(ORDER_ID, orderModel?.id)
                    .putExtra(IS_RUNNING, true)
            )
        }
    }

    fun navigateToPutPriceFragment() {
        ClickUtills.canClick {
            IssueInvoiceActivity.navigateToPutPriceFragment(startForResult, this, orderModel?.id)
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

    private fun navigateToChat() {

        checkInternetConnection {

            val order = orderModel
            val chatOtherSideInfo = ChatOtherSideInfo(
                order?.buyerInfo?.fullName ?: "", order?.buyerInfo?.phoneNumber ?: "",
                OtherSideLocation(
                    order?.dropOffLocation?.latitude ?: 0.0,
                    order?.dropOffLocation?.longitude
                )
            )
            base.shgardi.basestructure.presentation.chat.ChatActivity.start(
                this,
                order?.id ?: "",
                chatOtherSideInfo
            )
        }

    }
    fun checkNeedInvoiceThenNavigate(){
        if (orderModel?.needInvoice() == false)
            navigateToOrderDetails()
        else navigateToPutPriceFragment()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopLocationUpdates()
    }

}
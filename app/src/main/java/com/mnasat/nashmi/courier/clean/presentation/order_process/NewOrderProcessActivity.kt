package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.databinding.ObservableField
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.cancelorder.CancelOrderDialog
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity : CourierAppBaseActivity<ActivityNewOrderProcessBinding>() {

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    val orderModel: OrderModel?
        get() = orderProcessViewModel.orderModelLD.value

    // observable fields
    val showCancelButtonObs = ObservableField<Boolean>()
    val orderStatusBtnObs = ObservableField<String>()
    val orderStatusTextObs = ObservableField<String>()
    val showInvoiceBtnObs = ObservableField<Boolean>()

    override fun initUI(savedInstanceState: Bundle?) {

        val orderId: String? = intent?.getStringExtra(EXTRA_ORDER_ID)

        orderProcessViewModel.getOrderDetails(orderId)
        orderProcessViewModel.orderModelLD.observe(this@NewOrderProcessActivity) {
            if (checkOrderIsNull())
                return@observe

            // todo handle different order types
            showInvoiceBtnObs.set(it?.needInvoice())
            orderStatusBtnObs.set(it?.getOrderStepBtnText(this@NewOrderProcessActivity))
            orderStatusTextObs.set(it?.getOrderStepTvText(this@NewOrderProcessActivity))
        }
        binding?.activity = this@NewOrderProcessActivity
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
            doToast(this@NewOrderProcessActivity, getString(R.string.cant_cancel_order))
            onBackPressed()
            return true
        }
        return false
    }

}
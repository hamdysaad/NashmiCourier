package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.databinding.ObservableField
import base.shgardi.basestructure.base.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity : CourierAppBaseActivity<ActivityNewOrderProcessBinding>() {

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    val orderModel: OrderModel?
    get() = orderProcessViewModel.orderModelLD.value

    // observable fields
    val showCancelButtonObs = ObservableField<Boolean>()
    val orderStatusObs = ObservableField<String>()
    val showInvoiceBtnObs = ObservableField<Boolean>()

    override fun initUI(savedInstanceState: Bundle?) {

        val orderId: String? = intent?.getStringExtra(EXTRA_ORDER_ID)

        orderProcessViewModel.getOrderDetails(orderId)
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
        checkInternetConnection {
            orderModel?.showGoogleMapPickupToDropOff(this@NewOrderProcessActivity)
        }

    }

    fun showCurrentToPickup() {
        getCurrentLocation { location ->
            location ?: return@getCurrentLocation
            checkInternetConnection {
                orderModel?.showCurrentToPickup(this@NewOrderProcessActivity,location)
            }
        }

    }
}
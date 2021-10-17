package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.databinding.ObservableField
import base.shgardi.basestructure.base.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderProcessViewModel
import com.mnasat.nashmi.courier.presentation.utiles.EXTRA_ORDER_ID
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity : BaseActivity<ActivityNewOrderProcessBinding>() {

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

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
}
package com.mnasat.nashmi.courier.clean.presentation.order_process

import android.os.Bundle
import base.shgardi.basestructure.base.BaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityNewOrderProcessBinding
import com.mnasat.nashmi.courier.presentation.orders.orderprocess.OrderProcessViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class NewOrderProcessActivity: BaseActivity<ActivityNewOrderProcessBinding>() {

    private val orderProcessViewModel by viewModel<NewOrderProcessViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {

        orderProcessViewModel.getOrderDetails("12355")
    }

    override val layoutRes: Int
        get() = R.layout.activity_new_order_process
}
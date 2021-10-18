package com.mnasat.nashmi.courier.presentation.rate

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityRateBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class RateActivity : CourierAppBaseActivity<ActivityRateBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_rate

    override fun initUI(savedInstanceState: Bundle?) {


    }

    companion object {

        fun start(context: Context?, orderModel: OrderModel? = null) {

            context?.startActivity(
                Intent(context, RateActivity::class.java).apply {

                })
        }
    }
}
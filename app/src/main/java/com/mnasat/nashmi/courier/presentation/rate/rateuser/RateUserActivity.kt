package com.mnasat.nashmi.courier.presentation.rate.rateuser

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.presentation.rate.RateOrderListener
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityRateUserBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber

@AndroidEntryPoint
class RateUserActivity : CourierAppBaseActivity<ActivityRateUserBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_rate_user

    private var order: UnratedOrderModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        order = intent.getParcelableExtra(ORDER)
        super.onCreate(savedInstanceState)
    }

    override fun initUI(savedInstanceState: Bundle?) {
        if(order == null) {
            finish()
            return
        }
        RateOrderBottomSheetFragment.show(supportFragmentManager, true, order!!, object :RateOrderListener{
            override fun onFragmentDismissed() {
                super.onFragmentDismissed()
                finish()
            }
        })
    }


    override fun onDestroy() {
        super.onDestroy()
        Timber.i("On Destroy")
    }


    companion object {
        private const val ORDER = "order"

        fun start(context: Context, order: UnratedOrderModel) {
            context.startActivity(
                Intent(context, RateUserActivity::class.java).apply {
                    putExtra(ORDER, order)
                }
            )
        }
    }
}
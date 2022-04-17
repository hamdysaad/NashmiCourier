package com.mnasat.nashmi.courier.presentation.rate.rateuser

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import base.shgardi.basestructure.app_base.AppBaseActivity
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import base.shgardi.basestructure.presentation.rate.RateOrderListener
import base.shgardi.basestructure.presentation.rate.UnratedOrderModel
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityRateUserBinding
import timber.log.Timber

class RateUserActivity : AppBaseActivity<ActivityRateUserBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_rate_user

    private var order: UnratedOrderModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        order = intent.getParcelableExtra(ORDER)
        super.onCreate(savedInstanceState)
    }

    override fun initUI(savedInstanceState: Bundle?) {
        RateOrderBottomSheetFragment.show(supportFragmentManager, true, order!!, object :RateOrderListener{
            override fun onOrderRated() {
                super.onOrderRated()
                finish()
            }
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
package com.mnasat.nashmi.courier.presentation.invoiceorder

import android.content.Context
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.app_base.AppBaseActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityHistoryOrderDetailsBinding

class HistoryOrderDetailsActivity : AppBaseActivity<ActivityHistoryOrderDetailsBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_history_order_details

    override fun initUI(savedInstanceState: Bundle?) {

    }


    companion object {

        private const val ORDER_ID_TAG = "orderId"

        fun start(context: Context,orderId: String) {
            context.startActivity(
                Intent(context, HistoryOrderDetailsActivity::class.java).apply {
                    putExtra(ORDER_ID_TAG,orderId)
                }
            )
        }

    }

}
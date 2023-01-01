package com.mnasat.nashmi.courier.clean.presentation.complaint

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.base.BaseActivity
import base.shgardi.basestructure.databinding.ActivityContainerBinding
import base.shgardi.basestructure.utils.callUs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.complainorder.ComplainRunningOrderFragment
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_NUMBER
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_TYPE
import com.mnasat.nashmi.courier.presentation.utiles.PHONE_NUMBER
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ComplaintActivity : BaseActivity<ActivityContainerBinding>() {
    override val layoutRes: Int
        get() = R.layout.activity_container

    override fun initUI(savedInstanceState: Bundle?) {
        val orderNumber = intent?.getStringExtra(ORDER_NUMBER)
        val orderType = intent?.getIntExtra(ORDER_TYPE, OrderType.FOOD)
        val orderId = intent?.getStringExtra(ORDER_ID)
        val fragment = ComplainRunningOrderFragment.newInstance(
            orderType = orderType,
            orderId = orderId,
            orderNumber = orderNumber
        )
        try {
            supportFragmentManager.beginTransaction()
                .replace(R.id.activityContainer, fragment)
                .addToBackStack(null)
                .commit()
            supportFragmentManager.executePendingTransactions()
        } catch (e: Exception) {

        }
    }


    companion object {
        fun start(
            activity: Activity,
            orderNumber: String?,
            orderId: String?,
            orderType: Int?
        ) {
            activity.startActivity(Intent(activity, ComplaintActivity::class.java).apply {
                putExtra(
                    ORDER_NUMBER, orderNumber
                )
                putExtra(
                    ORDER_ID, orderId
                )
                putExtra(
                    ORDER_TYPE, orderType
                )
            })
        }
    }

    override fun onBackPressed() {
        finish()
    }
}
package com.mnasat.nashmi.courier.presentation.assigning

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.databinding.ActivityContainerBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ActivityAssigningBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.ARG_BUYER_INFO
import com.mnasat.nashmi.courier.presentation.utiles.ORDER_ID_LIST_QUEUE
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AssigningActivity : CourierAppBaseActivity<ActivityAssigningBinding>() {

    override val layoutRes: Int
        get() = R.layout.activity_assigning


    override fun initUI(savedInstanceState: Bundle?) {
        val fragment = AssigningFragment()
        fragment.arguments = intent.extras
        replaceFragment(fragment, R.id.activityContainer, false)
    }

    companion object {
        fun start(activity: Activity, orderId: String?) {
            activity.startActivity(Intent(activity, AssigningActivity::class.java).apply {
                putExtra(ORDER_ID_LIST_QUEUE, orderId)
            })
        }
    }
}
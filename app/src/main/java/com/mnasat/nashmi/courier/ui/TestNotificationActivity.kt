package com.mnasat.nashmi.courier.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.notify_func.testNotificationsFragment.TestNotificationsFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import kotlinx.android.synthetic.main.test_notification_activity.*


class TestNotificationActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.test_notification_activity)

        ib_back.setOnClickListener {
            finish()
        }

        replaceFragment(
                TestNotificationsFragment(),
                R.id.fl_notification_activity,
                false
        )
    }


    companion object {
        fun start(context: Activity?) {
            context?.startActivity(Intent(context, TestNotificationActivity::class.java))
        }
    }

    override fun onBackPressed() {
        finish()
    }
}

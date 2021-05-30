package com.mnasat.nashmi.courier.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.notify_func.testNotificationsFragment.TestNotificationsFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import kotlinx.android.synthetic.main.test_notification_activity.*

const val NOTIFICATION_ACTIVITY_REQUEST_CODE = 9999

class TestNotificationActivity : BaseActivity() {
    val notificaitonFragment = TestNotificationsFragment()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.test_notification_activity)

        ib_back.setOnClickListener {
            setMyResult()
            finish()
        }

        replaceFragment(
                notificaitonFragment,
                R.id.fl_notification_activity,
                false
        )
    }


    companion object {
        fun start(context: Activity?) {
            context?.startActivity(Intent(context, TestNotificationActivity::class.java))
        }

        fun startForResult(context: Activity?) {
            context?.startActivityForResult(Intent(context, TestNotificationActivity::class.java), NOTIFICATION_ACTIVITY_REQUEST_CODE)
        }
    }


    override fun onBackPressed() {
        setMyResult()
        finish()
    }

    private fun setMyResult() {
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra("notification_result", notificaitonFragment.viewModel.statusPassed.value?.data
                    ?: false)
        })
    }
}

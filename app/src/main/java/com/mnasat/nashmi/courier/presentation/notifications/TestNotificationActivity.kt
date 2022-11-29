package com.mnasat.nashmi.courier.presentation.notifications

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import base.shgardi.basestructure.notify_func.testNotificationsFragment.TestNotificationsFragment
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.TestNotificationActivityBinding
import com.mnasat.nashmi.courier.presentation.utiles.NOTIFICATION_ACTIVITY_REQUEST_CODE
import com.shgardi.basecore.presentation.bases.BaseActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TestNotificationActivity : BaseActivity<TestNotificationActivityBinding>() {

    override val layoutRes: Int
        get() = R.layout.test_notification_activity

    val notificaitonFragment = TestNotificationsFragment()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.ibBack.setOnClickListener {
            setMyResult()
            finish()
        }

        replaceFragment(
            notificaitonFragment, R.id.fl_notification_activity, false
        )
    }


    companion object {
        fun start(context: Activity?) {
            context?.startActivity(Intent(context, TestNotificationActivity::class.java))
        }

        fun startForResult(context: Activity?) {
            context?.startActivityForResult(
                Intent(context, TestNotificationActivity::class.java),
                NOTIFICATION_ACTIVITY_REQUEST_CODE
            )
        }
    }


    override fun onBackPressed() {
        setMyResult()
        finish()
    }

    private fun setMyResult() {
        setResult(Activity.RESULT_OK, Intent().apply {
            putExtra(
                "notification_result",
                notificaitonFragment.viewModel.statusPassed.value?.data ?: false
            )
        })
    }
}

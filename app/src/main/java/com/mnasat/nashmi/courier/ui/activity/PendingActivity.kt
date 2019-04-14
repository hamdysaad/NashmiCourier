package com.mnasat.nashmi.courier.ui.activity

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.IS_SUSPENDED
import kotlinx.android.synthetic.main.activity_pending.*

class PendingActivity : AppCompatActivity() {

    var isSuspended: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pending)

        var intent = intent
        if (intent?.getStringExtra(IS_SUSPENDED) != null) {
            isSuspended = intent.getStringExtra(IS_SUSPENDED)
            if (isSuspended == "1") {
                tvSuspended.visibility = View.VISIBLE
                tvWaiting.text = getString(R.string.make_sure_account_is_activated)
                imageView.setImageResource(R.drawable.ic_user_suspended)
            }
        }


    }
}

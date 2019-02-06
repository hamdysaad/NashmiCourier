package com.mnasat.nashmi.courier.ui.activity.nointernetconnection

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity

class NoInternetConnection : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_no_internet_connection)
        supportActionBar!!.hide()

    }
}

package com.mnasat.nashmi.courier.newest_login

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.newest_login.fragments.CompleteProfileFragment
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity

class MainAuthActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_auth)

        supportFragmentManager.beginTransaction()
                .replace(R.id.main_container, CompleteProfileFragment())
                .addToBackStack(null)
                .commit()
    }
}
package com.mnasat.nashmi.courier.ui.activity.tutorial

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.utilis.enableFullScreen

class TutorialActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        enableFullScreen(this)
        setContentView(R.layout.activity_tutorial)

      /*  supportFragmentManager.beginTransaction()
                .replace(R.id.nav_host_fragment_tutorial, TutorialFragment())
                .addToBackStack(null)
                .commit()*/
    }

    override fun onBackPressed() {
        finish()
    }


}

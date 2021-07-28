package com.mnasat.nashmi.courier.presentation.tutorial

import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.enableFullScreen
import java.lang.Exception

class TutorialActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (supportActionBar != null) {
            supportActionBar!!.hide()
        }
        enableFullScreen(this)
        try {
            setContentView(R.layout.activity_tutorial)

            supportFragmentManager.beginTransaction()
                    .replace(R.id.nav_host_fragment_tutorial, TutorialFragment())
                    .addToBackStack(null)
                    .commit()
        }catch (e: Exception){

        }

    }

    override fun onBackPressed() {
        finish()
    }


}

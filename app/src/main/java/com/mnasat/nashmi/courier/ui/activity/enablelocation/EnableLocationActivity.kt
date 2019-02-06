package com.mnasat.nashmi.courier.ui.activity.enablelocation

import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.enableGPS
import com.mnasat.nashmi.courier.utilis.isLocationServiceEnabled
import kotlinx.android.synthetic.main.activity_enable_location.*

class EnableLocationActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enable_location)
        supportActionBar!!.hide()

        //if location is already enabled
        if (isLocationServiceEnabled(context = applicationContext)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        //open setting to enable GPS
        btn_enable_location.setOnClickListener {
            enableGPS(baseContext)
        }


    }

    override fun onResume() {
        super.onResume()
        //if user open GPS successfully
        if (isLocationServiceEnabled(context = applicationContext)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}

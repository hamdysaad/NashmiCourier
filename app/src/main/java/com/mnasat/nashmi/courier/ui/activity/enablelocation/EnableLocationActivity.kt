package com.mnasat.nashmi.courier.ui.activity.enablelocation

import android.content.Intent
import android.os.Bundle
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.PendingActivity
import com.mnasat.nashmi.courier.ui.activity.base.BaseActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.FROM_COMPLETE_PROFILE
import com.mnasat.nashmi.courier.utilis.TRUE
import com.mnasat.nashmi.courier.utilis.enableGPS
import com.mnasat.nashmi.courier.utilis.isLocationServiceEnabled
import kotlinx.android.synthetic.main.activity_enable_location.*

class EnableLocationActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enable_location)
//        supportActionBar!!.hide()

        val intent = intent
        if (intent != null) {
            var isFromCompleteProfile = intent.getStringExtra(FROM_COMPLETE_PROFILE)
            if (isFromCompleteProfile != null && isFromCompleteProfile == "true") {
                launchActivity(PendingActivity::class.java)
            } else {
                launchActivity(MainActivity::class.java)
            }
        }else{
            launchActivity(MainActivity::class.java)
        }

        //if location is already enabled
       /* if (isLocationServiceEnabled(context = applicationContext)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }*/

        //open setting to enable GPS
        btn_enable_location.setOnClickListener {
            enableGPS(baseContext)
        }


    }

    fun launchActivity(cls: Class<*>) {
        if (isLocationServiceEnabled(context = applicationContext)) {
            val intent = Intent(this,cls)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            finish()
            startActivity(intent)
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

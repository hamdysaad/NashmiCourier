package com.mnasat.nashmi.courier.ui.activity

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.constraint.ConstraintLayout
import android.support.v4.app.ActivityCompat
import android.support.v4.content.ContextCompat
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.fragment.pickuplocation.PickupLocationFragment
import com.mnasat.nashmi.courier.utilis.showErrorToast
import com.mnasat.nashmi.courier.utilis.showSuccessToast
import com.mnasat.nashmi.courier.utilis.startSettingsInstalledAppDetails
import kotlinx.android.synthetic.main.activity_location_permission.*
import kotlinx.android.synthetic.main.custom_toolbar.*

class LocationPermissionActivity : AppCompatActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_permission)
        ib_menu_main_fragment.visibility = View.GONE
        ib_notification_main.visibility = View.GONE
        btnSettings.setOnClickListener(this)
    }


    override fun onResume() {
        super.onResume()
        checkPermission()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnSettings -> {
                startSettingsInstalledAppDetails(this)
            }
        }
    }

    private fun checkPermission() {
        if (ActivityCompat.checkSelfPermission(this,
                        android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return
        } else {
//            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

}

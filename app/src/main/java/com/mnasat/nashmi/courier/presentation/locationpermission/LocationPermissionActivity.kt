package com.mnasat.nashmi.courier.presentation.locationpermission

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.utiles.startSettingsInstalledAppDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.activity_location_permission.*

@AndroidEntryPoint
class LocationPermissionActivity : BaseActivity(), View.OnClickListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_location_permission)
        // ib_menu_main_fragment.visibility = View.GONE
        // ibNotification.visibility = View.GONE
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
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        } else {
//            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

}

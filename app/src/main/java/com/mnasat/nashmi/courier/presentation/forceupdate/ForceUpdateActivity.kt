package com.mnasat.nashmi.courier.presentation.forceupdate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import base.shgardi.basestructure.app_base.auth.Auth
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentication.loginandsignup.CourierLoginAndSignupActivity
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.base.BaseActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.utiles.getVersionName
import kotlinx.android.synthetic.main.activity_force_update.*
import org.koin.android.ext.android.inject

class ForceUpdateActivity : BaseActivity() {

    val auth by inject<Auth>()

    var storeVersion: String? = null
    var minimumVersion: String? = null
    var currentVersion: String? = null

    companion object {
        val TAG: String = ForceUpdateActivity::class.java.simpleName
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_force_update)

        storeVersion = intent.getStringExtra("storeVersion")
        minimumVersion = intent.getStringExtra("minimumVersion")
        currentVersion = applicationContext.getVersionName()

        Log.e(TAG, storeVersion ?: "")
        Log.e(TAG, minimumVersion ?: "")
        Log.e(TAG, currentVersion ?: "")

        btn_skip_update?.visibility = try {
            if ((currentVersion?.toDouble() ?: 0.0) < (minimumVersion?.toDouble()
                    ?: 0.0)
            ) View.GONE else View.VISIBLE
        } catch (ex: Exception) {
            View.GONE
        }


        btnUpdate.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
        }

        btn_skip_update.setOnClickListener {
            if (auth.getAccessToken().isNullOrEmpty() || !auth.isLoggedIn()) {
                CourierLoginAndSignupActivity.start(this)
                finish()
                return@setOnClickListener
            }
            val intent = Intent(this, MainActivity::class.java)
            finish()
            startActivity(intent)
        }
    }

}

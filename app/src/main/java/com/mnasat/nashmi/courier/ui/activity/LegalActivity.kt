package com.mnasat.nashmi.courier.ui.activity

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.view.ContextMenu
import android.view.View
import android.widget.Toast
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.cacheExpiration
import com.mnasat.nashmi.courier.utilis.initFireBaseRemoteConfig
import com.mnasat.nashmi.courier.utilis.openWebViewActivity
import kotlinx.android.synthetic.main.activity_legal.*
import kotlinx.android.synthetic.main.custom_toolbar.*

class LegalActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var remoteConfig: FirebaseRemoteConfig


    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ib_menu_main_fragment ->
                finish()
            R.id.tvTermsAndConditions -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(remoteConfig.getString("DRIVER_TERMS"), getString(R.string.terms_and_conditions), this)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else {
                    Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }

            R.id.tvPrivacyPolicy -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(remoteConfig.getString("DRIVER_PRIVACY_URL"), getString(R.string.privacy_policy), this)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else {
                    Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }

            R.id.tvLocationInformation ->{
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(remoteConfig.getString("DRIVER_PRIVACY_URL"), getString(R.string.privacy_policy), this)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else {
                    Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_legal)
        remoteConfig = initFireBaseRemoteConfig()


        ib_notification_main.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_back))
        ib_menu_main_fragment.setOnClickListener(this)
        tvTermsAndConditions.setOnClickListener(this)
        tvPrivacyPolicy.setOnClickListener(this)
        tvLocationInformation.setOnClickListener(this)
    }
}

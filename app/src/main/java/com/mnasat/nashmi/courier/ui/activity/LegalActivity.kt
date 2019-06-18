package com.mnasat.nashmi.courier.ui.activity

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v4.content.ContextCompat
import android.view.View
import android.widget.Toast
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_legal.*
import kotlinx.android.synthetic.main.custom_toolbar.*
import org.json.JSONObject
import java.util.*


class LegalActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var remoteConfig: FirebaseRemoteConfig
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null
    private var driverAbout: String? = null

    override fun onClick(v: View?) {
        when (v) {
            ib_menu_main_fragment ->
                finish()


            tvTermsAndConditions -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverTerms!!, getString(R.string.terms_and_conditions), this)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else {
                    Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
            tvPrivacyPolicy -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverPrivacy!!, getString(R.string.privacy_policy), this)
                    remoteConfig.fetch(cacheExpiration!!)
                    remoteConfig.activateFetched()
                } else {
                    Toast.makeText(this, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }

            tvLocationInformation -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverAbout!!, getString(R.string.privacy_policy), this)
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
        parseRemoteConfigStaticUrls()

        ib_notification_main.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_back))
        ib_menu_main_fragment.setOnClickListener(this)
        tvTermsAndConditions.setOnClickListener(this)
        tvPrivacyPolicy.setOnClickListener(this)
        tvLocationInformation.setOnClickListener(this)
    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        when {
            Locale.getDefault().language == "ar" -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_AR).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_AR).toString()
                driverAbout = staticUrlsJsonObject.get(ABOUT_AR).toString()
            }
            else -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_EN).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
                driverAbout = staticUrlsJsonObject.get(ABOUT_EN).toString()
            }
        }
        driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
        driverAbout = staticUrlsJsonObject.get(ABOUT_EN).toString()
    }

}

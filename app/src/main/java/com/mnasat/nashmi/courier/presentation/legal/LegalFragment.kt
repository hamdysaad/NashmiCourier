package com.mnasat.nashmi.courier.presentation.legal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.utils.openWebViewActivity
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentLegalBinding
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.utiles.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.android.synthetic.main.fragment_legal.*
import org.json.JSONObject
import timber.log.Timber
import java.util.*

@AndroidEntryPoint
class LegalFragment : CourierBaseBackFragment<FragmentLegalBinding>(), View.OnClickListener {

    private var remoteConfig: FirebaseRemoteConfig? = null
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null
    private var driverAbout: String? = null


    override fun onClick(v: View?) {
        when (v) {
            tvTermsAndConditions -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(
                        driverTerms,
                        getString(R.string.terms_and_conditions),
                        requireActivity()
                    )
                    cacheExpiration?.let { remoteConfig?.fetch(it) }
                    remoteConfig?.activate()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT)
                        .show()
                }
            }
            tvPrivacyPolicy -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(
                        driverPrivacy,
                        getString(R.string.privacy_policy),
                        requireActivity()
                    )
                    cacheExpiration?.let { remoteConfig?.fetch(it) }
                    remoteConfig?.activate()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT)
                        .show()
                }
            }

            tvLocationInformation -> {
                Timber.e("driverAbout : $driverAbout")
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(
                        driverAbout,
                        getString(R.string.location_information),
                        requireActivity()
                    )
                    cacheExpiration?.let { remoteConfig?.fetch(it) }
                    remoteConfig?.activate()
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        parseRemoteConfigStaticUrls()
        tvTermsAndConditions.setOnClickListener(this)
        tvPrivacyPolicy.setOnClickListener(this)
        tvLocationInformation.setOnClickListener(this)
    }


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS) ?: return

        Timber.e("staticUrlsString : $staticUrlsString")

        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        when {
            Locale.getDefault().language == "ar" -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_AR).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_AR).toString()
                driverAbout = staticUrlsJsonObject.get(DRIVER_LOCATION_URL_AR).toString()
            }
            else -> {
                driverTerms = staticUrlsJsonObject.get(DRIVER_TERMS_EN).toString()
                driverPrivacy = staticUrlsJsonObject.get(DRIVER_PRIVACY_URL_EN).toString()
                driverAbout = staticUrlsJsonObject.get(DRIVER_LOCATION_URL_EN).toString()
            }
        }
    }

    override val title: String?
        get() = context?.getString(R.string.legal)

    override val layoutRes: Int
        get() = R.layout.fragment_legal

    override fun initUI(savedInstanceState: Bundle?) {
        remoteConfig = initFireBaseRemoteConfig()

    }

}

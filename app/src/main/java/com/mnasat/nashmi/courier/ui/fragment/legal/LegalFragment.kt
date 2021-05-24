package com.mnasat.nashmi.courier.ui.fragment.legal

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import base.shgardi.basestructure.utils.openWebViewActivity
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_legal.*
import kotlinx.android.synthetic.main.custom_toolbar.*
import org.json.JSONObject
import java.util.*


class LegalFragment : Fragment(), View.OnClickListener {

    private var mListener: OnLegalFragmentInteractionListener? = null
    private var remoteConfig: FirebaseRemoteConfig? = null
    private var driverTerms: String? = null
    private var driverPrivacy: String? = null
    private var driverAbout: String? = null


    override fun onClick(v: View?) {
        when (v) {
            ibNotification ->
                mListener?.onLegalFragmentInteraction()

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


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        remoteConfig = initFireBaseRemoteConfig()
        return inflater.inflate(R.layout.activity_legal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        parseRemoteConfigStaticUrls()
        tvCustomToolbarText?.text = getString(R.string.legal)
        ib_menu_main_fragment?.visibility = View.GONE
        ibNotification?.setImageDrawable(activity?.let {
            ContextCompat.getDrawable(
                it,
                R.drawable.ic_back
            )
        })
        ibNotification?.setOnClickListener(this)
        tvTermsAndConditions.setOnClickListener(this)
        tvPrivacyPolicy.setOnClickListener(this)
        tvLocationInformation.setOnClickListener(this)
    }


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS) ?: return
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

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbar(false)
    }

    override fun onStop() {
        super.onStop()
        (activity as MainActivity).showOrHideToolbar(true)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnLegalFragmentInteractionListener) {
            mListener = context
        } else {
            throw RuntimeException("$context must implement OnFragmentInteractionListener")
        }
    }

    override fun onDetach() {
        super.onDetach()
        mListener = null
    }


    interface OnLegalFragmentInteractionListener {
        fun onLegalFragmentInteraction()
    }

}

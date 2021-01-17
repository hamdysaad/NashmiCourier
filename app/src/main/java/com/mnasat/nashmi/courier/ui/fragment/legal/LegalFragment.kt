package com.mnasat.nashmi.courier.ui.fragment.legal

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import base.shgardi.basestructure.utils.driverAbout
import base.shgardi.basestructure.utils.driverPrivacy
import base.shgardi.basestructure.utils.driverTerms
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import com.mnasat.nashmi.courier.utilis.openWebViewActivity
import kotlinx.android.synthetic.main.activity_legal.*
import kotlinx.android.synthetic.main.custom_toolbar.*


class LegalFragment : Fragment(), View.OnClickListener {

    private var mListener: OnLegalFragmentInteractionListener? = null

    override fun onClick(v: View?) {
        when (v) {
            ib_menu_main_fragment ->
                mListener?.onLegalFragmentInteraction()

            tvTermsAndConditions -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverTerms
                            ?: "", getString(R.string.terms_and_conditions), requireActivity())
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
            tvPrivacyPolicy -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverPrivacy
                            ?: "", getString(R.string.privacy_policy), requireActivity())
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }

            tvLocationInformation -> {
                if (NetworkingUtils.isNetworkConnected) {
                    openWebViewActivity(driverAbout
                            ?: "", getString(R.string.location_information), requireActivity())

                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.activity_legal, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvCustomToolbarText.text = getString(R.string.legal)
        ibNotification.visibility = View.GONE
        ib_menu_main_fragment.setImageDrawable(ContextCompat.getDrawable(requireActivity(), R.drawable.ic_back))
        ib_menu_main_fragment.setOnClickListener(this)
        tvTermsAndConditions.setOnClickListener(this)
        tvPrivacyPolicy.setOnClickListener(this)
        tvLocationInformation.setOnClickListener(this)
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
            throw RuntimeException(context.toString() + " must implement OnFragmentInteractionListener")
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

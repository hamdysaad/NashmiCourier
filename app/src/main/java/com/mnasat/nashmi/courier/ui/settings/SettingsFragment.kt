package com.mnasat.nashmi.courier.ui.settings


import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.PRVACY_POLICY_URL
import com.mnasat.nashmi.courier.utilis.TERMS_AND_CONDITIONS_URL
import com.mnasat.nashmi.courier.utilis.openChangeLangDialog
import com.mnasat.nashmi.courier.utilis.openWebViewActivity
import kotlinx.android.synthetic.main.fragment_settings.*
import rx.Subscription
import java.util.*


class SettingsFragment : Fragment() {
    lateinit var tvSubscription: Subscription

    lateinit var rootView: View
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false)
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (Locale.getDefault().language == "en") {
            tvAppLangText.text = getString(R.string.english)
            contactUsArrow.rotationY = 180f
            questionsAndAnswersArrow.rotationY = 180f
            aboutAppArrow.rotationY = 180f
            appLangArrow.rotationY = 180f
        } else {
            tvAppLangText.text = getString(R.string.arabic)
        }
        tvSubscription = RxView.clicks(tvTermsAndConditions).subscribe {
            openWebViewActivity(TERMS_AND_CONDITIONS_URL, activity!!.getString(R.string.terms_and_conditions), activity!!)
        }


        tvSubscription = RxView.clicks(tvPrivacyPolicy).subscribe {
            openWebViewActivity(PRVACY_POLICY_URL, activity!!.getString(R.string.privacy_policy), activity!!)
        }

        tvSubscription = RxView.clicks(appLangContainer).subscribe {
            if (activity != null) {
                openChangeLangDialog(activity!!, activity!!.baseContext)
            }
        }

        tvSubscription = RxView.clicks(questionsAndAnswersContainer).subscribe {
            if (activity != null) {
//                Navigation.findNavController(rootView).navigate(R.id.action_settingsFragment_to_faqFragment)

            }
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        tvSubscription.unsubscribe()
    }
}

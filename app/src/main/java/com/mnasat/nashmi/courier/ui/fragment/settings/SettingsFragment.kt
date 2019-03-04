package com.mnasat.nashmi.courier.ui.fragment.settings


import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.Navigation
import com.appizona.yehiahd.fastsave.FastSave
import com.freshchat.consumer.sdk.Freshchat
import com.freshchat.consumer.sdk.FreshchatConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.*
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


        val freshchatConfig = FreshchatConfig(getString(R.string.fresh_chat_app_id), getString(R.string.fresh_chat_key))
        Freshchat.getInstance(context!!.applicationContext).init(freshchatConfig)


        //Update user information
        val user = Freshchat.getInstance(context!!.applicationContext).user

//        user.setFirstName("John").setEmail("john@john.doe").setPhone("001", "2542542544")
        user
                .setFirstName(FastSave.getInstance().getString(USER_NAME, ""))
                .setEmail(FastSave.getInstance().getString(USER_EMAIL, ""))
                .setPhone(FastSave.getInstance().getString(USER_COUNTRY_CODE, "")
                        , FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))


        Freshchat.getInstance(context!!.applicationContext).user = user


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
                Navigation.findNavController(rootView).navigate(R.id.action_settingsFragment_to_faqFragment)

            }
        }


        tvSubscription = RxView.clicks(contactUsContainer).subscribe {
            if (activity != null) {
                Freshchat.showConversations(activity!!)
            }
        }


    }


    override fun onDestroy() {
        super.onDestroy()
        tvSubscription.unsubscribe()
    }
}

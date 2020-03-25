/*
package com.mnasat.nashmi.courier.ui.fragment.help

import android.os.Bundle
import android.support.v4.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import android.content.Context
import androidx.navigation.Navigation
import com.appizona.yehiahd.fastsave.FastSave
import com.freshchat.consumer.sdk.Freshchat
import com.freshchat.consumer.sdk.FreshchatConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.ui.fragment.settings.SettingViewModel
import io.intercom.android.sdk.Intercom
import io.intercom.android.sdk.UserAttributes
import kotlinx.android.synthetic.main.activity_suggest_and_comlplain.*
import org.json.JSONObject
import java.util.*


class HelpFragment : Fragment() {

    interface OnHelpFragmentInteract {
        fun onHelpFragmentInteract()
    }

    private var mListener: OnHelpFragmentInteract? = null
    private lateinit var remoteConfig: FirebaseRemoteConfig
    private lateinit var model: SettingViewModel
    private lateinit var rootView: View
    private var callUs: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.activity_suggest_and_comlplain, container, false)
        remoteConfig = initFireBaseRemoteConfig()
        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView.layoutDirection = setAppViewDirection()
        parseRemoteConfigStaticUrls()
        if (Locale.getDefault().language == "en") {
            contactUsArrow.rotationY = 180f
            questionsAndAnswersArrow.rotationY = 180f
        }
        */
/*initIntercomUserData()*//*


       */
/* RxView.clicks(questionsAndAnswersContainer).subscribe {
            if (activity != null) {
                Navigation.findNavController(rootView).navigate(R.id.action_settingsFragment_to_faqFragment)
            }
        }*//*


        RxView.clicks(contactUsContainer).subscribe {
            if (activity != null) {
                Intercom.client().displayMessenger()
            }
        }

        RxView.clicks(tvSuggestAndComplain).subscribe {
            if (isAdded) {
                mListener?.onHelpFragmentInteract()
            }
        }

      */
/*  RxView.clicks(tvCallUs).subscribe {
            if (activity != null) {
                makeCall(this.activity!!, callUs!!)
                remoteConfig.fetch(cacheExpiration!!)
                remoteConfig.activateFetched()
            }
        }*//*

    }

    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        callUs = staticUrlsJsonObject.get(CALL_US).toString()
    }


    override fun onResume() {
        super.onResume()
        if (isAdded) {
            (activity as MainActivity).setToolbarTitle(getString(R.string.help))
            (activity as MainActivity).showOrHideNotificationButton(false)
            (activity as MainActivity).showOrHideToolbar(true)
        }
    }

 */
/*   private fun initIntercomUserData() {
        val userAttributes = UserAttributes.Builder()
                .withName(FastSave.getInstance().getString(USER_NAME, ""))
                .withEmail(FastSave.getInstance().getString(USER_EMAIL, ""))
                .withPhone(FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))
                .build()

        val customUserAttributes = UserAttributes.Builder()
                .withCustomAttribute(INTERCOM_ORDER_ID, FastSave.getInstance().getString(ORDER_ID, ""))
                .withCustomAttribute(INTERCOM_USER_TYPE, USER_TYPE)
                .build()
        Intercom.client().updateUser(userAttributes)
        Intercom.client().updateUser(customUserAttributes)
    }*//*


    override fun onAttach(activity: Context?) {
        super.onAttach(activity)
        try {
            mListener = activity as OnHelpFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity!!.toString() + " must implement OnHeadlineSelectedListener")
        }
    }
}
*/

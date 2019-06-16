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
import kotlinx.android.synthetic.main.activity_suggest_and_comlplain.*
import java.util.*


class HelpFragment : Fragment() {

    interface OnHelpFragmentInteract {
        fun onHelpFragmentInteract()
    }

    private var mListener: OnHelpFragmentInteract? = null
    private lateinit var remoteConfig: FirebaseRemoteConfig
    private lateinit var model: SettingViewModel
    private lateinit var rootView: View

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.activity_suggest_and_comlplain, container, false)

        remoteConfig = initFireBaseRemoteConfig()
        val freshchatConfig = FreshchatConfig(getString(R.string.fresh_chat_app_id), getString(R.string.fresh_chat_key))
        Freshchat.getInstance(context!!.applicationContext).init(freshchatConfig)

        return rootView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        rootView.layoutDirection = setAppViewDirection()

        if (Locale.getDefault().language == "en") {
            contactUsArrow.rotationY = 180f
            questionsAndAnswersArrow.rotationY = 180f
        }

        //Update user information
        val user = Freshchat.getInstance(context!!.applicationContext).user
        user
                .setFirstName(FastSave.getInstance().getString(USER_NAME, ""))
                .setEmail(FastSave.getInstance().getString(USER_EMAIL, ""))
                .setPhone(FastSave.getInstance().getString(USER_COUNTRY_CODE, "")
                        , FastSave.getInstance().getString(USER_PHONE_NUMBER, ""))

        Freshchat.getInstance(context!!.applicationContext).user = user


        RxView.clicks(questionsAndAnswersContainer).subscribe {
            if (activity != null) {
                Navigation.findNavController(rootView).navigate(R.id.action_settingsFragment_to_faqFragment)
            }
        }

        RxView.clicks(contactUsContainer).subscribe {
            if (activity != null) {
                Freshchat.showConversations(activity!!)
            }
        }

        RxView.clicks(tvSuggestAndComplain).subscribe {
            if (isAdded ) {
              mListener?.onHelpFragmentInteract()
            }
        }

        RxView.clicks(tvCallUs).subscribe {
            if (activity != null) {
                makeCall(this.activity!!, "01113587336")
            }
        }
    }


    override fun onResume() {
        super.onResume()
        if (isAdded) {
            (activity as MainActivity).setToolbarTitle(getString(R.string.help))
            (activity as MainActivity).showOrHideNotificationButton(false)
            (activity as MainActivity).showOrHideToolbar(true)

        }
    }

    override fun onAttach(activity: Context?) {
        super.onAttach(activity)
        try {
            mListener = activity as OnHelpFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity!!.toString() + " must implement OnHeadlineSelectedListener")
        }
    }

}

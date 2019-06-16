package com.mnasat.nashmi.courier.ui.fragment.settings


import android.content.Intent
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.view.ContextThemeWrapper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.Navigation
import com.appizona.yehiahd.fastsave.FastSave
import com.freshchat.consumer.sdk.Freshchat
import com.freshchat.consumer.sdk.FreshchatConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.activity_main.*
import kotlinx.android.synthetic.main.fragment_settings.*
import rx.Subscription
import java.util.*
import com.firebase.ui.auth.AuthUI.getApplicationContext
import android.view.animation.AnimationUtils.loadAnimation
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog




class SettingsFragment : Fragment() {
    private lateinit var subscription: Subscription
    private lateinit var remoteConfig: FirebaseRemoteConfig
    private lateinit var model: SettingViewModel
    private lateinit var rootView: View

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false)
        remoteConfig = initFireBaseRemoteConfig()
        val freshchatConfig = FreshchatConfig(getString(R.string.fresh_chat_app_id), getString(R.string.fresh_chat_key))
        Freshchat.getInstance(context!!.applicationContext).init(freshchatConfig)
        model = SettingViewModel()
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        root.layoutDirection = setAppViewDirection()
        //Update user information
        val user = Freshchat.getInstance(context!!.applicationContext).user

        activity?.runOnUiThread {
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
        }



        RxView.clicks(tvTermsAndConditions).subscribe {
            if (NetworkingUtils.isNetworkConnected) {
                openWebViewActivity(remoteConfig.getString("DRIVER_TERMS"), activity!!.getString(R.string.terms_and_conditions), activity!!)
                remoteConfig.fetch(cacheExpiration!!)
                remoteConfig.activateFetched()
            } else {
                Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
            }
        }

         RxView.clicks(tvPrivacyPolicy).subscribe {
            if (NetworkingUtils.isNetworkConnected) {
                openWebViewActivity(remoteConfig.getString("DRIVER_PRIVACY_URL"), activity!!.getString(R.string.privacy_policy), activity!!)
                remoteConfig.fetch(cacheExpiration!!)
                remoteConfig.activateFetched()
            } else {
                Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
            }
        }

         RxView.clicks(aboutUsContainer).subscribe {
            openWebViewActivity(remoteConfig.getString("ABOUT"), activity!!.getString(R.string.about_us), activity!!)
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activateFetched()
        }

         RxView.clicks(appLangContainer).subscribe {
            if (activity != null) {
                if (NetworkingUtils.isNetworkConnected) {
                    openChangeLangDialog(activity!!, activity!!.baseContext, this)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
        }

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

        RxView.clicks(logoutContainer).subscribe {
            if (NetworkingUtils.isNetworkConnected) {
                val logoutDialog = LogoutDialog()
                logoutDialog.showDialog(activity!!,object:LogoutDialog.LogoutDialogListener{
                    override fun onLogout() {
                        model.logout()
                    }
                })
            }
            else
                Toast.makeText(activity,getString(R.string.no_internet),Toast.LENGTH_SHORT).show()
        }
        model.isLoggedOut.observe(this, android.arch.lifecycle.Observer { isLoggedOut ->
            doLogout(isLoggedOut!!)
        })
//        runFadeAnimation()
    }

    override fun onResume() {
        super.onResume()
//        (activity as MainActivity).setMarginBetweenToolbarAndFrag()
        (activity as MainActivity).setToolbarTitle(getString(R.string.settings))
    }


    fun doLogout(isLoggedOut: Boolean) {
        if (isLoggedOut) {
            FastSave.getInstance().clearSession()
            FirebaseAuth.getInstance().signOut()
            val restartApp = Intent(activity, LoginActivity::class.java)
            restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            activity?.finish()
            activity?.startActivity(restartApp)

        } else {
            doToast(context!!, getString(R.string.failed_to_logout))
        }
    }

    /*override fun onStop() {
        super.onStop()
        (activity as MainActivity).removeMarginBetweenToolbarAndFrag()
    }*/



    fun runFadeAnimation(){
        if (isAdded) {
            val aniFade = AnimationUtils.loadAnimation(activity, R.anim.fade_in)
            tvTermsAndConditions.startAnimation(aniFade)
            contactUsContainer.startAnimation(aniFade)
            questionsAndAnswersContainer.startAnimation(aniFade)
            tvPrivacyPolicy.startAnimation(aniFade)
            tvShareApp.startAnimation(aniFade)
            aboutUsContainer.startAnimation(aniFade)
            appLangContainer.startAnimation(aniFade)
            logoutContainer.startAnimation(aniFade)
        }
    }
}

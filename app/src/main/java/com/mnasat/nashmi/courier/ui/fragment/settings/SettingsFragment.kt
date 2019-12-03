package com.mnasat.nashmi.courier.ui.fragment.settings


import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_settings.*
import java.util.*
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.ui.activity.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangeLanguageDialog
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import kotlinx.android.synthetic.main.fragment_settings.questionsAndAnswersArrow
import kotlinx.android.synthetic.main.fragment_settings.questionsAndAnswersContainer
import org.json.JSONObject

private val DRAW_OVER_OTHER_APP_PERMISSION = 123

class SettingsFragment : androidx.fragment.app.Fragment() {

    interface OnSettingsFragmentInteract {
        fun onSettingsFragmentInteract(type: String)
    }

    private lateinit var remoteConfig: FirebaseRemoteConfig
    private lateinit var model: SettingViewModel
    private lateinit var rootView: View
    private var driverAbout: String? = null
    private var mListener: OnSettingsFragmentInteract? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false)
        remoteConfig = initFireBaseRemoteConfig()
        model = SettingViewModel()
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        root.layoutDirection = setAppViewDirection()
        parseRemoteConfigStaticUrls()
        activity?.runOnUiThread {

            if (Locale.getDefault().language == "en") {
                tvAppLangText.text = getString(R.string.english)
                aboutAppArrow.rotationY = 180f
                appLangArrow.rotationY = 180f
                questionsAndAnswersArrow.rotationY = 180f
                shqardyArrow.rotationY = 180f
            } else {
                tvAppLangText.text = getString(R.string.arabic)
            }
        }

        tv_version_no_setting.text = context!!.getVersionName()


        RxView.clicks(legalContainer).subscribe {
            if (isAdded) {
                mListener?.onSettingsFragmentInteract(NAVIGATE_TO_LEGAL)
            }
        }


        RxView.clicks(tutorialContainer).subscribe {
            if (isAdded) {
                activity!!.startActivity(Intent(activity!!, TutorialActivity::class.java)
                        .putExtra(TUTORIALS_BUNDLE, ARG_SETTING_TUTORIAL))

            }
        }

        RxView.clicks(rateContainer).subscribe {
            if (isAdded) {
                goToMarket()
            }
        }

        RxView.clicks(tvSuggestAndComplain).subscribe {
            if (isAdded) {
                mListener?.onSettingsFragmentInteract("")
            }
        }

        RxView.clicks(shareContainer).subscribe {
            shareApp()
        }

        RxView.clicks(questionsAndAnswersContainer).subscribe {
            if (activity != null) {
                mListener?.onSettingsFragmentInteract(NAVIGATE_TO_FAQ)
            }
        }

        RxView.clicks(aboutUsContainer).subscribe {
            openWebViewActivity(driverAbout!!, activity!!.getString(R.string.about_us), activity!!)
            remoteConfig.fetch(cacheExpiration!!)
            remoteConfig.activateFetched()
        }

        RxView.clicks(appLangContainer).subscribe {
            if (activity != null) {
                if (NetworkingUtils.isNetworkConnected) {
                    val changeLanguageDialog = ChangeLanguageDialog()
                    changeLanguageDialog.showDialog(activity!!, this)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
        }

        RxView.clicks(shqardyServiceContainer).subscribe {
            askForSystemOverlayPermission()
        }

        RxView.clicks(logoutContainer).subscribe {
            if (NetworkingUtils.isNetworkConnected) {
                if (MainActivity.isOrderFinished) {
                    val logoutDialog = LogoutDialog()
                    logoutDialog.showDialog(activity!!, object : LogoutDialog.LogoutDialogListener {
                        override fun onLogout() {
                            model.logout()
                        }
                    })
                } else
                    Toast.makeText(activity, getString(R.string.you_must_complete_order), Toast.LENGTH_SHORT).show()
            } else
                Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
        }


        model.isLoggedOut.observe(this, androidx.lifecycle.Observer { isLoggedOut ->
            doLogout(isLoggedOut!!)
        })

    }

    private fun goToMarket() {
        try {
            val uri = Uri.parse("market://details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            startActivity(goMarket)
        } catch (e: ActivityNotFoundException) {
            val uri = Uri.parse("https://play.google.com/store/apps/details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            startActivity(goMarket)
        }
    }

    private fun shareApp() {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND)
            shareIntent.type = "text/plain"
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My application name")
            var shareMessage = "\nLet me recommend you this application\n\n"
            shareMessage = shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            startActivity(Intent.createChooser(shareIntent, "choose one"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onResume() {
        super.onResume()
        (activity as MainActivity).setToolbarTitle(getString(R.string.settings))
//        (activity as MainActivity).showOrHideNotificationButton(false)
        (activity as MainActivity).showOrHideToolbar(true)
    }

    override fun onAttach(activity: Context) {
        super.onAttach(activity)
        try {
            mListener = activity as OnSettingsFragmentInteract?
        } catch (e: ClassCastException) {
            throw ClassCastException(activity!!.toString() + " must implement OnHeadlineSelectedListener")
        }
    }

    private fun doLogout(isLoggedOut: Boolean) {
        if (isLoggedOut) {
            val fcmToken = FastSave.getInstance().getString(FIREBASE_TOKEN, "")
            FCMManager.deleteFCMToken()
//            logoutFromIntercom()
            FastSave.getInstance().clearSession()
            FirebaseAuth.getInstance().signOut()
            FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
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


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig.getString(STATIC_URLS)
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        when {
            Locale.getDefault().language == "ar" -> {
                driverAbout = staticUrlsJsonObject.get(ABOUT_AR).toString()
            }
            else -> {
                driverAbout = staticUrlsJsonObject.get(ABOUT_EN).toString()
            }
        }
    }


     private fun askForSystemOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M /*&& !Settings.canDrawOverlays(activity!!.applicationContext)*/) {
            //If the draw over permission is not available to open the settings screen
            //to grant the permission.
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:"+activity!!.packageName))
            startActivityForResult(intent, DRAW_OVER_OTHER_APP_PERMISSION)
        }
    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (requestCode == DRAW_OVER_OTHER_APP_PERMISSION) {
            restartApplication()
        }
        if (resultCode == Activity.RESULT_OK) {

        }
    }

    private fun restartApplication(){
        val restartApp = Intent(activity, MainActivity::class.java)
        restartApp.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        restartApp.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity?.finish()
        activity?.startActivity(restartApp)
    }


}

package com.mnasat.nashmi.courier.ui.fragment.settings


import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.addCallback
import androidx.core.view.isVisible
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.observe
import base.shgardi.basestructure.App
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.ToastUtils
import com.appizona.yehiahd.fastsave.FastSave
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.enhance_auth.auth.courierLogin.CourierLoginActivity
import com.mnasat.nashmi.courier.revamp.base_integration.AppBase
import com.mnasat.nashmi.courier.ui.activity.base.BaseFragment
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.main.MainActivity
import com.mnasat.nashmi.courier.ui.activity.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.ui.dialogs.ChangeLanguageDialog
import com.mnasat.nashmi.courier.ui.dialogs.LogoutDialog
import com.mnasat.nashmi.courier.ui.multiple.runningOrders.RunningOrderVM
import com.mnasat.nashmi.courier.utilis.*
import kotlinx.android.synthetic.main.fragment_settings.*
import kotlinx.android.synthetic.main.fragment_settings.view.*
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber
import java.util.*


class SettingsFragment : BaseFragment() {
    val profilePref by inject<ProfilePref>()

    val runningOrderVM: RunningOrderVM by viewModel()

    interface OnSettingsFragmentInteract {
        fun onSettingsFragmentInteract(type: String)
    }

    private var remoteConfig: FirebaseRemoteConfig? = null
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

        setFragmentResultListener("testNotification") { requestKey, bundle ->
            // We use a String here, but any type that can be put in a Bundle is supported
            val result = bundle.getBoolean("notificationStatus")

            try {
                rootView.iv_notifications_not_active?.isVisible = !result
            } catch (e: Exception) {
            }
        }

        activity?.runOnUiThread {

            if (Locale.getDefault().language == "en") {
                tvAppLangText.text = getString(R.string.english)
                aboutAppArrow.rotationY = 180f
                notificationSoundAppArrow.rotationY = 180f
                appLangArrow.rotationY = 180f
                questionsAndAnswersArrow.rotationY = 180f
                shqardyArrow.rotationY = 180f
            } else {
                tvAppLangText.text = getString(R.string.arabic)
            }
        }

        requireActivity().onBackPressedDispatcher.addCallback(this, onBackPressed = {
            (activity as MainActivity).navController?.popBackStack()
            (activity as MainActivity).navController?.navigate(R.id.mainFragment)
        })

        tv_version_no_setting.text = requireContext().getVersionName()


        RxView.clicks(legalContainer).subscribe {
            if (isAdded) {
                mListener?.onSettingsFragmentInteract(NAVIGATE_TO_LEGAL)
            }
        }


        RxView.clicks(tutorialContainer).subscribe {
            if (isAdded) {
                requireActivity().startActivity(Intent(requireActivity(), TutorialActivity::class.java)
                        .putExtra(TUTORIALS_BUNDLE, ARG_SETTING_TUTORIAL))

            }
        }
        RxView.clicks(testNotificationsContainer).subscribe {
            if (isAdded) {
                (requireActivity() as MainActivity).navController?.navigate(R.id.testNotification)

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
            driverAbout?.let { it1 -> openWebViewActivity(it1, getString(R.string.about_us), requireActivity()) }
            cacheExpiration?.let { it1 -> remoteConfig?.fetch(it1) }
            remoteConfig?.activate()
        }

        RxView.clicks(notificationSoundContainer).subscribe {
            NotificationUtils.openSetting(requireActivity())
        }

        RxView.clicks(appLangContainer).subscribe {
            if (activity != null) {
                if (NetworkingUtils.isNetworkConnected) {
                    val changeLanguageDialog = ChangeLanguageDialog()
                    changeLanguageDialog.showDialog(requireActivity(), this)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT).show()
                }
            }
        }

        RxView.clicks(shqardyServiceContainer).subscribe {
            askForSystemOverlayPermission(requireActivity())
        }


        RxView.clicks(logoutContainer).subscribe {
            ClickUtills.canClick {
                onLogoutClick()
            }
        }

    }

    private fun onLogoutClick() {

        runningOrderVM.getRunningOrdersLd().observe(viewLifecycleOwner) {

            hideDialogLoading()

            when (it.status) {


                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    if (it.data?.response?.isEmpty() == true) {
                        LogoutDialog.showDialog(requireActivity(), object : LogoutDialog.LogoutDialogListener {
                            override fun onLogout() {

                                logout()
                            }
                        })
                    } else
                        Toast.makeText(activity, getString(R.string.you_must_complete_order), Toast.LENGTH_SHORT).show()
                }

                else -> ToastUtils.showErrorToast(requireActivity(), it.message
                        ?: getString(R.string.anErrorOccured))
            }
        }
    }

    private fun logout() {
        model.logout().observe(viewLifecycleOwner) {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {

                    val isLoggedOut = it.data ?: false

                    if (isLoggedOut) {

                        FirebaseAuth.getInstance().signOut()
                        FastSave.getInstance().saveString(IS_FIRST_LOGIN, FALSE)
                        profilePref.clear()
                        CompleteProfilePrefs.clear()
                        CourierLoginActivity.start(context)
                        activity?.finish()


                    } else {
                        doToast(requireContext(), getString(R.string.failed_to_logout))
                    }
                }

                else -> activity?.let { it1 ->
                    ToastUtils.showErrorToast(it1, it.message ?: getString(R.string.anErrorOccured))
                }
            }
        }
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
            throw ClassCastException(requireActivity().toString() + " must implement OnHeadlineSelectedListener")
        }
    }


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS) ?: return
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


    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (requestCode == DRAW_OVER_OTHER_APP_PERMISSION) {
            restartApplication(requireActivity())
        }
        if (resultCode == Activity.RESULT_OK) {

        }
    }


}

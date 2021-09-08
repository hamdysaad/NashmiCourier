package com.mnasat.nashmi.courier.presentation.settings


import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.CompleteProfilePrefs
import base.shgardi.basestructure.utils.ToastUtils
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.jakewharton.rxbinding.view.RxView
import com.mnasat.nashmi.courier.AppStoreUtils
import com.mnasat.nashmi.courier.BuildConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.authentications.login.CourierLoginWithPhoneActivity
import com.mnasat.nashmi.courier.presentation.base.BaseFragment
import com.mnasat.nashmi.courier.presentation.changelanguage.ChangeLanguageDialog
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.notifications.TestNotificationActivity
import com.mnasat.nashmi.courier.presentation.suggestcomplain.SuggestAndComplainActivity
import com.mnasat.nashmi.courier.presentation.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.fragment_settings.*
import kotlinx.android.synthetic.main.fragment_settings.view.*
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*


class SettingsFragment : BaseFragment() {
    val profilePref by inject<ProfilePref>()

    private val runningOrderViewModel: RunningOrderViewModel by viewModel()
    val changeLanguageDialog = ChangeLanguageDialog()

    private var remoteConfig: FirebaseRemoteConfig? = null
    private  val settingViewModel : SettingViewModel  by viewModel()
    private lateinit var rootView: View
    private var driverAbout: String? = null

    companion object {
        var instance: SettingsFragment? = null
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        rootView = inflater.inflate(R.layout.fragment_settings, container, false)
        remoteConfig = initFireBaseRemoteConfig()
        return rootView
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        root.layoutDirection = setAppViewDirection()
        parseRemoteConfigStaticUrls()

        tv_version_no_setting.text = requireContext().getVersionName()

        RxView.clicks(legalContainer).subscribe {
            findNavController().navigate(R.id.legalFragment)
        }


        RxView.clicks(tutorialContainer).subscribe {
            if (isAdded) {
                requireActivity().startActivity(
                    Intent(requireActivity(), TutorialActivity::class.java)
                        .putExtra(TUTORIALS_BUNDLE, ARG_SETTING_TUTORIAL)
                )

            }
        }
        RxView.clicks(testNotificationsContainer).subscribe {
            if (isAdded) {
                TestNotificationActivity.startForResult(requireActivity())

            }
        }

        RxView.clicks(rateContainer).subscribe {
            if (!checkInternet(requireContext()))
                return@subscribe
            if (isAdded)
                AppStoreUtils.handleRateApp(requireActivity())

        }

        RxView.clicks(tvSuggestAndComplain).subscribe {
            requireContext().startActivity(
                Intent(
                    requireContext(),
                    SuggestAndComplainActivity::class.java
                )
            )
        }

        RxView.clicks(shareContainer).subscribe {
            if (!checkInternet(requireContext()))
                return@subscribe
            if(isAdded)
            AppStoreUtils.handleShareApp(requireActivity())
        }

        RxView.clicks(questionsAndAnswersContainer).subscribe {
            findNavController().navigate(R.id.faqFragment)
        }

        RxView.clicks(aboutUsContainer).subscribe {
            driverAbout?.let { it1 ->
                openWebViewActivity(
                    it1,
                    getString(R.string.about_us),
                    requireActivity()
                )
            }
            cacheExpiration?.let { it1 -> remoteConfig?.fetch(it1) }
            remoteConfig?.activate()
        }

        RxView.clicks(notificationSoundContainer).subscribe {
            NotificationUtils.openSetting(requireActivity())
        }

        RxView.clicks(appLangContainer).subscribe {
            if (activity != null) {
                if (NetworkingUtils.isNetworkConnected) {
                    changeLanguageDialog.showDialog(requireActivity(), settingViewModel)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT)
                        .show()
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

        settingViewModel.changeLanguageLiveData?.observe(viewLifecycleOwner, {
            when (it.status) {
                Status.SUCCESS -> {
                    changeLanguageDialog.dialog?.dismiss()
                    changeAppLang(requireActivity())
                    FCMManager.subscribeMainTopic()
                    restartApp(requireActivity())
                }
                Status.ERROR -> {
                    doToast(requireContext(),context?.getText(R.string.anErrorOccured).toString(),Toast.LENGTH_SHORT)
                }
                else->{
                    // TODO: 6/23/2021  add loading
                }
            }

        })


    }

    fun removeNotificationIcon() {
        try {
            rootView.iv_notifications_not_active?.isVisible = false
        } catch (e: Exception) {
        }
    }


    private fun onLogoutClick() {

        runningOrderViewModel.getRunningOrdersLd().observe(viewLifecycleOwner) {

            hideDialogLoading()

            when (it.status) {


                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    if (it.data?.response?.isEmpty() == true) {
                        LogoutDialog.showDialog(
                            requireActivity(),
                            object : LogoutDialog.LogoutDialogListener {
                                override fun onLogout() {
                                    logout()
                                }
                            })
                    } else
                        Toast.makeText(
                            activity,
                            getString(R.string.you_must_complete_order),
                            Toast.LENGTH_SHORT
                        ).show()
                }

                else -> ToastUtils.showErrorToast(
                    requireActivity(), it.message
                        ?: getString(R.string.anErrorOccured)
                )
            }
        }
    }

    private fun logout() {
        settingViewModel.logout()
        settingViewModel.logoutLiveData.observe(viewLifecycleOwner) {

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    val isLoggedOut = it.data ?: false

                    if (isLoggedOut) {
                        hideDialogLoading()
                        FirebaseAuth.getInstance().signOut()
                        profilePref.clear()
                        CompleteProfilePrefs.clear()
                        CourierLoginWithPhoneActivity.start(context)
                        activity?.finish()

                    } else {
                        hideDialogLoading()
                        doToast(requireContext(), getString(R.string.failed_to_logout))
                    }
                }

                else -> activity?.let { it1 ->
                    ToastUtils.showErrorToast(it1, it.message ?: getString(R.string.anErrorOccured))
                }
            }
        }
    }

  /*  private fun goToMarket() {
        try {
            val uri = Uri.parse("market://details?id=" + activity?.packageName + "")
            val goMarket = Intent(Intent.ACTION_VIEW, uri)
            startActivity(goMarket)
        } catch (e: ActivityNotFoundException) {
            val uri =
                Uri.parse("https://play.google.com/store/apps/details?id=" + activity?.packageName + "")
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
            shareMessage =
                shareMessage + "https://play.google.com/store/apps/details?id=" + BuildConfig.APPLICATION_ID + "\n\n"
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage)
            startActivity(Intent.createChooser(shareIntent, "choose one"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }*/

    @SuppressLint("MissingSuperCall")
    override fun onResume() {
        super.onResume()
        (activity as MainActivity).showOrHideToolbar(true)
    }


    private fun parseRemoteConfigStaticUrls() {
        val staticUrlsString = remoteConfig?.getString(STATIC_URLS) ?: return
        val staticUrlsJsonObject = JSONObject(staticUrlsString)
        driverAbout = when (Locale.getDefault().language) {
            "ar" -> {
                staticUrlsJsonObject.get(ABOUT_AR).toString()
            }
            else -> {
                staticUrlsJsonObject.get(ABOUT_EN).toString()
            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        super.onActivityResult(requestCode, resultCode, intent)
        if (requestCode == DRAW_OVER_OTHER_APP_PERMISSION) {
            restartApplication(requireActivity())
        }

    }


}

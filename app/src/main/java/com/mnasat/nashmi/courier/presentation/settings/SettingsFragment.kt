package com.mnasat.nashmi.courier.presentation.settings


import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.Timber
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.utils.getVersionName
import base.shgardi.basestructure.utils.setSafeClickListener
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.AppStoreUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentSettingsBinding
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.changelanguage.ChangeLanguageDialog
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.notifications.TestNotificationActivity
import com.mnasat.nashmi.courier.presentation.suggestcomplain.SuggestAndComplainActivity
import com.mnasat.nashmi.courier.presentation.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.android.synthetic.main.fragment_settings.*
import org.json.JSONObject
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.*


class SettingsFragment : CourierBaseBackFragment<FragmentSettingsBinding>() {

    private val runningOrderViewModel: RunningOrderViewModel by viewModel()
    private val changeLanguageDialog = ChangeLanguageDialog()
    private var remoteConfig: FirebaseRemoteConfig? = null
    private val logoutManger by inject<CourierLogoutManger>()
    private val settingViewModel: SettingViewModel by viewModel()
    private var driverAbout: String? = null
    lateinit var dialog: BottomSheetDialog
    val logoutDialog = LogoutDialog()

    override val layoutRes: Int
        get() = R.layout.fragment_settings


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        root.layoutDirection = setAppViewDirection()
        parseRemoteConfigStaticUrls()
        logoutDialog.initialize(requireActivity(), object : LogoutDialog.LogoutDialogListener {
            override fun onLogout() {
                logout()
            }
        })

        binding.tvVersionNoSetting.text = requireContext().getVersionName()

        binding.legalContainer.setSafeClickListener {
            findNavController().navigate(R.id.legalFragment)
        }

        binding.tutorialContainer.setSafeClickListener {
            if (isAdded) {
                requireActivity().startActivity(
                    Intent(requireActivity(), TutorialActivity::class.java)
                        .putExtra(TUTORIALS_BUNDLE, ARG_SETTING_TUTORIAL)
                )
            }
        }


        binding.testNotificationsContainer.setSafeClickListener {
            if (isAdded) {
                TestNotificationActivity.startForResult(requireActivity())
            }
        }

        binding.rateContainer.setSafeClickListener {
            if (!checkInternet(requireContext()))
                return@setSafeClickListener
            if (isAdded)
                AppStoreUtils.handleRateApp(requireActivity())

        }

        binding.tvSuggestAndComplain.setSafeClickListener {
            requireContext().startActivity(
                Intent(
                    requireContext(),
                    SuggestAndComplainActivity::class.java
                )
            )
        }

        binding.shareContainer.setSafeClickListener {
            if (!checkInternet(requireContext()))
                return@setSafeClickListener
            if (isAdded)
                AppStoreUtils.handleShareApp(requireActivity())
        }

        binding.questionsAndAnswersContainer.setSafeClickListener {
            findNavController().navigate(R.id.faqFragment)
        }


        binding.aboutUsContainer.setSafeClickListener {
            Timber.e("driverAbout url : $driverAbout")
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

        binding.notificationSoundContainer.setSafeClickListener {
            NotificationUtils.openSetting(requireActivity())
        }

        binding.appLangContainer.setSafeClickListener {
            if (activity != null) {
                if (NetworkingUtils.isNetworkConnected) {
                    changeLanguageDialog.showDialog(requireActivity(), settingViewModel)
                } else {
                    Toast.makeText(activity, getString(R.string.no_internet), Toast.LENGTH_SHORT)
                        .show()
                }
            }
        }

        binding.shqardyServiceContainer.setSafeClickListener {
            askForSystemOverlayPermission(requireActivity())
        }

        binding.logoutContainer.setSafeClickListener {
            onLogoutClick()
        }

        settingViewModel.changeLanguageLiveData.observe(viewLifecycleOwner) {
            when (it.status) {
                Status.SUCCESS -> {
                    changeLanguageDialog.dialog?.dismiss()
                    changeAppLang(requireActivity())
                    FCMManager.subscribeMainTopic()
                    restartApp(requireActivity())
                }
                Status.ERROR -> {
                    doToast(
                        requireContext(),
                        context?.getText(R.string.anErrorOccured).toString(),
                        Toast.LENGTH_SHORT
                    )
                }
                else -> {
                    // TODO: 6/23/2021  add loading
                }
            }
        }
    }


    private fun onLogoutClick() {
        showDialogLoading()
        runningOrderViewModel.getRunningOrders()
        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner) {
            hideDialogLoading()
            it ?: return@observe
            if (it.status != Status.LOADING)
                runningOrderViewModel.runningOrdersLiveData.value = null
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    if (it.data?.isEmpty() == true) {
                        logoutDialog.showDialog()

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
        logoutManger.logout(requireContext())
        requireActivity().finish()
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

    override val title: String?
        get() = context?.getString(R.string.settings)

    override fun initUI(savedInstanceState: Bundle?) {
        remoteConfig = initFireBaseRemoteConfig()
    }


}

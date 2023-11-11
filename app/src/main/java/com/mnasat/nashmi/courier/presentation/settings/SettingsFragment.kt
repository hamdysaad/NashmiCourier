package com.mnasat.nashmi.courier.presentation.settings


//import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.observe
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.utils.getVersionName
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.AppStoreUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentSettingsBinding
import com.mnasat.nashmi.courier.domain.CourierLogoutManger
import com.mnasat.nashmi.courier.presentation.base.CourierBaseBackFragment
import com.mnasat.nashmi.courier.presentation.changelanguage.ChangeLanguageDialog
import com.mnasat.nashmi.courier.presentation.home.runningorders.RunningOrderViewModel
import com.mnasat.nashmi.courier.presentation.logout.LogoutDialog
import com.mnasat.nashmi.courier.presentation.notifications.TestNotificationActivity
import com.mnasat.nashmi.courier.presentation.tutorial.TutorialActivity
import com.mnasat.nashmi.courier.presentation.utiles.ABOUT_AR
import com.mnasat.nashmi.courier.presentation.utiles.ABOUT_EN
import com.mnasat.nashmi.courier.presentation.utiles.ARG_SETTING_TUTORIAL
import com.mnasat.nashmi.courier.presentation.utiles.DRAW_OVER_OTHER_APP_PERMISSION
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.NotificationUtils
import com.mnasat.nashmi.courier.presentation.utiles.STATIC_URLS
import com.mnasat.nashmi.courier.presentation.utiles.TUTORIALS_BUNDLE
import com.mnasat.nashmi.courier.presentation.utiles.askForSystemOverlayPermission
import com.mnasat.nashmi.courier.presentation.utiles.cacheExpiration
import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
import com.mnasat.nashmi.courier.presentation.utiles.initFireBaseRemoteConfig
import com.mnasat.nashmi.courier.presentation.utiles.openWebViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.restartApplication
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import com.shgardi.basecore.presentation.utils.setSafeClickListener
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import org.json.JSONObject
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : CourierBaseBackFragment<FragmentSettingsBinding>() {

    private val runningOrderViewModel: RunningOrderViewModel by viewModels()
    private val changeLanguageDialog = ChangeLanguageDialog()
    private var remoteConfig: FirebaseRemoteConfig? = null

    @Inject
    lateinit var logoutManger: CourierLogoutManger
//    @Inject lateinit var odrdManager: OdrdManager
    private var driverAbout: String? = null
    private val logoutDialog = LogoutDialog()

    private val settingViewModel: SettingViewModel by activityViewModels()

    override val layoutRes: Int
        get() = R.layout.fragment_settings


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.root.layoutDirection = setAppViewDirection()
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
                    Intent(requireActivity(), TutorialActivity::class.java).putExtra(
                            TUTORIALS_BUNDLE,
                            ARG_SETTING_TUTORIAL
                        )
                )
            }
        }


        binding.testNotificationsContainer.setSafeClickListener {
            if (isAdded) {
                TestNotificationActivity.startForResult(requireActivity())
            }
        }

        binding.rateContainer.setSafeClickListener {
            if (!checkInternet(requireContext())) return@setSafeClickListener
            if (isAdded) AppStoreUtils.handleRateApp(requireActivity())

        }

        binding.shareContainer.setSafeClickListener {
            if (!checkInternet(requireContext())) return@setSafeClickListener
            if (isAdded) AppStoreUtils.handleShareApp(requireActivity())
        }

        binding.questionsAndAnswersContainer.setSafeClickListener {
            findNavController().navigate(R.id.faqFragment)
        }


        binding.aboutUsContainer.setSafeClickListener {
            Timber.e("driverAbout url : $driverAbout")
            driverAbout?.let { it1 ->
                openWebViewActivity(
                    it1, getString(R.string.about_us), requireActivity()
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
                    changeLanguageDialog.showDialog(requireActivity()) {
                        settingViewModel.changeServerLanguage(requireContext())
                    }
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

    }


    private fun onLogoutClick() {
        showDialogLoading()
        runningOrderViewModel.getRunningOrders()
        runningOrderViewModel.runningOrdersLiveData.observe(viewLifecycleOwner) {
            hideDialogLoading()
            it ?: return@observe
            if (it.status != Status.LOADING) runningOrderViewModel.runningOrdersLiveData.value =
                null
            when (it.status) {
                Status.LOADING -> showDialogLoading()
                Status.SUCCESS -> {
                    if (it.data?.isEmpty() == true) {
                        logoutDialog.showDialog()

                    } else Toast.makeText(
                        activity, getString(R.string.you_must_complete_order), Toast.LENGTH_SHORT
                    ).show()
                }

                else -> ToastUtils.showErrorToast(
                    requireActivity(), it.message ?: getString(R.string.anErrorOccured)
                )
            }
        }
    }

    private fun logout() {
//        odrdManager.logout()
        logoutManger.logout(requireContext(), true)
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

package com.mnasat.nashmi.courier.presentation.side_menu

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.image_url.imageIdentityURL
import base.shgardi.basestructure.intercom.logoutFromIntercom
import base.shgardi.basestructure.intercom.sendTokenToServer
import base.shgardi.basestructure.intercom.startIntercom
import base.shgardi.basestructure.presentation.reviews.UserReviewsActivity
import base.shgardi.basestructure.utils.ToastUtils
import base.shgardi.basestructure.wallet.WalletVM
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentSideMenuBinding
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersPerDayResponse
import com.mnasat.nashmi.courier.notifications.fcm.FCMManager
import com.mnasat.nashmi.courier.presentation.HomeViewModel
import com.mnasat.nashmi.courier.presentation.MainActivity
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.generalwebview.PouchActivity
import com.mnasat.nashmi.courier.presentation.models.LauncherType
import com.mnasat.nashmi.courier.presentation.nointernetconnection.NoInternetConnection
import com.mnasat.nashmi.courier.presentation.premiumProgram.activity.AllShiftsPremiumActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.activity.DayShiftDetailsActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.ShiftDetailsForDateRequest
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.side_menu.donation.DonationBarFragment
import com.mnasat.nashmi.courier.presentation.supportchat.startSupportChat
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.sharedViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import timber.log.Timber

class SideMenuFragment : CourierAppBaseAFragment<FragmentSideMenuBinding>() {


    private var isFinanceCollapsed: Boolean = true
    private var isSupportCollapsed: Boolean = true

    //shgardi pouch flag
    private var isPouchVisible: Boolean = true

    // courier data
    private val profileViewModel by sharedViewModel<ProfileViewModel>()
    val profilePref by inject<ProfilePref>()

    //change lang
    private val settingViewModel: SettingViewModel by viewModel()
    private val homeViewModel: HomeViewModel by sharedViewModel()
    val walletVM by sharedViewModel<WalletVM>()

    //premium shifts
    private val premiumProgramVM: PremiumProgramVM by viewModel()

    override val layoutRes: Int
        get() = R.layout.fragment_side_menu

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isFinanceCollapsed = savedInstanceState?.getBoolean("isFinanceCollapsed", true) ?: true
        isSupportCollapsed = savedInstanceState?.getBoolean("isSupportCollapsed", true) ?: true
    }

    override fun initUI(savedInstanceState: Bundle?) {
        changeLang()
        closeArrow()
        initMenuItems()
        initProfile()
        badgeVisibility()
        addObservers()
        setReviewsConfigurations()
        initDonationVisibility()
        observeWalletValueUpdate()
    }

    private fun observeWalletValueUpdate() {

        walletVM.onWalletValueRes.observe(requireActivity(), Observer {

            hideDialogLoading()

            when (it.status) {

                Status.LOADING -> showDialogLoading()

                Status.SUCCESS -> {
                    val walletValue = it.data?.response?.balance?.toDouble() ?: 0.0
                    binding.flFrag.tvSideWallet.text =
                        getString(R.string.wallet).plus(" ( ").plus(walletValue).plus(" ")
                            .plus(getString(R.string.sar)).plus(" )")
                }

                else -> showErrorMsgDialog(
                    it.message
                        ?: context?.getString(R.string.anErrorOccured)
                )

            }

        })
    }

    private fun updateWallet() {
        walletVM.updateWalletValue()
    }

    private fun registerBroadcastUpdateWallet(b: Boolean = true) {

        if (!b) {
            context?.let {
                LocalBroadcastManager.getInstance(it).unregisterReceiver(mFCMWalletUpdated)
            }
            return
        }

        context?.let {
            LocalBroadcastManager.getInstance(it)
                .registerReceiver(
                    mFCMWalletUpdated, IntentFilter(NotificationType.PAYMENT)
                )
        }

    }

    override fun onPause() {
        super.onPause()

        registerBroadcastUpdateWallet(true)
    }

    override fun onResume() {
        super.onResume()
        try {
            registerBroadcastUpdateWallet()
            updateWallet()
        } catch (ex: java.lang.Exception) {
            ex.printStackTrace()
        }
    }

    private val mFCMWalletUpdated = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateWallet()
        }
    }

    private fun initDonationVisibility() {
        homeViewModel.getGeneralConfigLiveData.observe(this, Observer {
            handleDonationSection(it.response?.showDonationSectionForCourier ?: false)
        })
    }

    private fun handleDonationSection(show: Boolean) {
        if (show) {
            binding.donationContainer.visibility = View.VISIBLE
            val id = binding.donationContainer.id
            replaceFragment(DonationBarFragment(), id, false)
        }
    }

    private fun setReviewsConfigurations() {
        /* viewLifecycleOwner.lifecycleScope.launchWhenResumed {
             val result = profileViewModel.getUserRateUiState()

             if (result.status == Status.SUCCESS && result.data != null) {
                 binding.flFrag.clReviews.isVisible = true
                 binding.flFrag.clReviews.setOnClickListener {
                     UserReviewsActivity.start(requireContext())
                 }
             } else {
                 //No error handling needed here
                 binding.flFrag.clReviews.isVisible = false
             }
         }*/

        binding.flFrag.clReviews.setOnClickListener {
            UserReviewsActivity.start(requireContext(), UserType.DRIVER)
        }
    }

    private fun badgeVisibility() {
        if (profilePref.getUserInfo().isActivated == true) {
            binding.ivBadge.visibility = View.VISIBLE
        } else {
            binding.ivBadge.visibility = View.GONE
        }
    }


    private fun initIntercom(user: User?) {
        user ?: return
        logoutFromIntercom()
        base.shgardi.basestructure.intercom.registerIntercomUser("${USER_TYPE}_${user?.phoneNumber}_2")
        base.shgardi.basestructure.intercom.initIntercomUserData(
            userId = user.id.orEmpty(),
            name = user.name,
            email = user.email,
            phoneNumber = user.phoneNumber,
            orderId = "",
            userType = USER_TYPE
        )

        context?.let {
            FCMManager.prepareFCMToken(it) {
                activity?.application?.let { it1 ->
                    sendTokenToServer(
                        it1, if (it.contains("fcmTokenProvider"))
                            it.removeSuffix("/fcmTokenProvider_2")
                        else it
                    )
                }
            }
        }

    }

    private fun initProfile() {
        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    initIntercom(it.data)
                    courierInfo(it.data)
                }
                else -> {
                }
            }
        }
    }

    private fun openEditProfile() {

        val activity = activity

        if (activity is MainActivity)
            activity.navigateToEitherUpdateOrProfileFragment()

    }


    private fun changeLang() {
        binding.clChangeLang.setOnClickListener {
            changeAppLang(requireContext())
            if (!isInternetConnected(requireContext())) {
                restartApp(requireActivity())
                return@setOnClickListener
            }

            settingViewModel.changeServerLanguage(LanguageRequest(getAppLanguage()))
            settingViewModel.changeLanguageLiveData.observe(this, Observer {
                when (it.status) {
                    Status.SUCCESS -> {
                        FCMManager.subscribeMainTopic()
                        restartApp(requireActivity())
                    }

                    Status.ERROR -> {
                        doToast(
                            requireContext(),
                            getText(R.string.server_error).toString(),
                            Toast.LENGTH_SHORT
                        )
                    }

                    else -> {
                    }
                }
            })
        }
    }

    private fun courierInfo(data: User?) {


        binding.sideMenuProfile = SideMenuProfile(data)
        binding.ciCourierBorder.setOnClickListener {
            ClickUtills.canClick { openEditProfile() }
        }

        //courier data
        binding.tvCourierName.text = profilePref.getUserInfo().name

        setImage(
            imageIdentityURL + profilePref.getUserInfo().profilePictureUrl,
            binding.ciCourierBorder,
            requireContext()
        )

        //edit courier profile
        binding.ivEdit.setOnClickListener {
            ClickUtills.canClick { openEditProfile() }
//            findNavController().navigate(R.id.newPersonalProfileFragment)
        }

        binding.tvCourierName.setOnClickListener {
            ClickUtills.canClick { openEditProfile() }
//            findNavController().navigate(R.id.newPersonalProfileFragment)
        }
    }

    private fun closeArrow() {
        binding.ivClose.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        Timber.e("onSaveInstanceState , isSupportCollapsed $isSupportCollapsed")
        Timber.e("onSaveInstanceState , isFinanceCollapsed $isFinanceCollapsed")
        outState.putBoolean("isFinanceCollapsed", isFinanceCollapsed)
        outState.putBoolean("isSupportCollapsed", isSupportCollapsed)

    }

    fun addObservers() {
        premiumProgramVM.errorMsgLD.observe(this) { dataLayerError ->
            hideDialogLoading()

            dataLayerError?.getMessage(requireActivity())?.let { message ->
                ToastUtils.showErrorToast(requireActivity(), message)
            }
        }
    }

    private fun initMenuItems() {

        GeneralConfig.instance?.let { config ->
            with(binding.flFrag) {

                sideRequest.isVisible = config.compensationFeature
                tvSideRequest.isVisible = config.compensationFeature

                sideContact.isVisible = config.hotlineAppearance
                tvContact.isVisible = config.hotlineAppearance
                clPremiumProgram.isVisible = config.isPremiumProgramAvailable

                // shgardi pouch visibility
                clPouch.isVisible = config.isPouchEnabled ?: false
            }
        }



        if (isFinanceCollapsed.not()) {
            expandFinance()
        } else {
            collapseFinance()
        }


        if (isSupportCollapsed.not())
            expandSupport()
        else
            collapseSupport()


        // home fragment
        binding.flFrag.clHome.setOnClickListener {
            activity?.onBackPressed()
        }

        // my orders fragment
        binding.flFrag.clOrders.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                findNavController().navigate(R.id.myOrdersFragment)
            } else {
                startActivity(Intent(activity, NoInternetConnection::class.java))
            }
        }
        // Premium Program
        binding.flFrag.clPremiumProgram.setOnClickListener {
            AllShiftsPremiumActivity.start(requireContext())
        }
        // finance fragments
        binding.flFrag.clFinance.setOnClickListener {
            if (isFinanceCollapsed) {
                expandFinance()
            } else {
                collapseFinance()
            }
        }
        // support fragments
        binding.flFrag.clSupport.setOnClickListener {
            if (isSupportCollapsed)
                expandSupport()
            else
                collapseSupport()
        }

        binding.flFrag.tvSideWallet.setOnClickListener {
            findNavController().navigate(R.id.walletFragment)
        }
        binding.flFrag.tvSideBankAcc.setOnClickListener {
            findNavController().navigate(R.id.bankAccountsFragment)
//                    val bankAccountsFragment = BankAccountsFragment()
//                    val sideMenuFragment = SideMenuFragment()
//                    val fragmentManager: FragmentManager = requireActivity().supportFragmentManager
//                    fragmentManager.beginTransaction().replace(R.id.cl_close,bankAccountsFragment).addToBackStack(null).commit()
        }
        binding.flFrag.tvBankTutorial.setOnClickListener {

            ClickUtills.canClick {
                openWebViewActivity(
                    VIDEO_OPEN_AHLY_BANK_ACCOUNT_TUTORIAL,
                    getString(R.string.how_open_bank_account),
                    requireActivity()
                )
            }
        }
        binding.flFrag.tvOpenBank.setOnClickListener {

            ClickUtills.canClick {
                openWebViewActivity(
                    CREATE_AHLY_BANK_ACCOUNT_ONLINE,
                    getString(R.string.open_bank_account),
                    requireActivity()
                )
            }

        }

        // shgardi pouch
        binding.flFrag.clPouch.setOnClickListener {
            ClickUtills.canClick {
                //openWebViewPouchActivity(VIDEO_SHGARDI_POUCH, getString(R.string.pouch), requireActivity())
                startActivity(Intent(activity, PouchActivity::class.java))
            }
        }


        binding.flFrag.tvSideSupportt.setOnClickListener {
            if (GeneralConfig.instance?.useIntercomeChat == true) {
                startIntercom()
            } else {
                startSupportChat(requireActivity(), LauncherType.HOME_MENU)
            }
        }

        binding.flFrag.tvSideRequest.setOnClickListener {
            if (!NetworkingUtils.isNetworkConnected) {
                return@setOnClickListener
            } else {
                startActivity(Intent(activity, CompensationActivity::class.java))
            }
        }

        //settings fragment
        binding.flFrag.clSettings.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                findNavController().navigate(R.id.settings_graph)
            } else {
                startActivity(Intent(activity, NoInternetConnection::class.java))
            }
        }

        //video Tutorial
        binding.flFrag.clVideo.setOnClickListener {
            when {
                NetworkingUtils.isNetworkConnected ->
                    openWebViewActivity(
                        VIDEO_TUTORIAL_URL,
                        getString(R.string.video_tutorial),
                        requireActivity()
                    )
                else -> doToast(
                    requireContext(),
                    getString(R.string.no_internet),
                    Toast.LENGTH_SHORT
                )
            }
        }

        binding.flFrag.tvContact.setOnClickListener {
            callUs()
        }
    }

    private fun callUs() {
        val activity = activity
        if (activity is MainActivity)
            activity.callUs()
    }

    private fun collapseFinance() {
        binding.flFrag.financeBody.apply {
            visibility = View.GONE
            ShgardiAnimationUtils.rotateUp(binding.flFrag.ivDownArrow, 90f, 0f)
            isFinanceCollapsed = true
        }
    }

    private fun expandFinance() {
        binding.flFrag.financeBody.apply {
            visibility = View.VISIBLE
            ShgardiAnimationUtils.rotateDown(binding.flFrag.ivDownArrow, 180f)
            isFinanceCollapsed = false
        }
    }

    private fun collapseSupport() {
        binding.flFrag.supportBody.apply {
            visibility = View.GONE
            ShgardiAnimationUtils.rotateUp(binding.flFrag.ivDownArrow2, 90f, 0f)
            isSupportCollapsed = true
        }
    }

    private fun expandSupport() {
        binding.flFrag.supportBody.apply {
            visibility = View.VISIBLE
            ShgardiAnimationUtils.rotateDown(binding.flFrag.ivDownArrow2, 180f)
            isSupportCollapsed = false
        }
    }


}
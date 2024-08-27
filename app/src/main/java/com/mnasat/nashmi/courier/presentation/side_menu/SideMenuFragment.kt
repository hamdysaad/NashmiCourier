package com.mnasat.nashmi.courier.presentation.side_menu

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.utils.ToastUtils
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentSideMenuBinding
import com.mnasat.nashmi.courier.presentation.base.CourierAppBaseAFragment
import com.mnasat.nashmi.courier.presentation.compensation.CompensationActivity
import com.mnasat.nashmi.courier.presentation.courierprofile.ProfileViewModel
import com.mnasat.nashmi.courier.presentation.finance.loyalty.LoyaltyActivity
import com.mnasat.nashmi.courier.presentation.generalwebview.PouchActivity
import com.mnasat.nashmi.courier.presentation.home.main.HomeViewModel
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.activity.AllShiftsPremiumActivity
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.settings.SettingViewModel
import com.mnasat.nashmi.courier.presentation.side_menu.donation.DonationBarFragment
import com.mnasat.nashmi.courier.presentation.side_menu.listeners.SideMenuListeners
import com.mnasat.nashmi.courier.presentation.utiles.CREATE_AHLY_BANK_ACCOUNT_ONLINE
import com.mnasat.nashmi.courier.presentation.utiles.ClickUtills
import com.mnasat.nashmi.courier.presentation.utiles.NetworkingUtils
import com.mnasat.nashmi.courier.presentation.utiles.PERMIT_SHGARDI_APP
import com.mnasat.nashmi.courier.presentation.utiles.ShgardiAnimationUtils
import com.mnasat.nashmi.courier.presentation.utiles.VIDEO_OPEN_AHLY_BANK_ACCOUNT_TUTORIAL
import com.mnasat.nashmi.courier.presentation.utiles.doToast
import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
import com.mnasat.nashmi.courier.presentation.utiles.openWebViewActivity
import com.mnasat.nashmi.courier.presentation.utiles.setImage
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.data.utils.images.imageIdentityURL
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.User
import com.shgardi.basecore.utils.setSafeOnClickListener
import com.shgardi.basenavigation.ChatNavigator
import com.shgardi.complaint.complaintandsuggestions.ComplaintSuggestionBottomSheetFragment
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.courier.talqa.presentation.TalqaProgramActivity
import com.shgardi.network.Status
import com.shgardi.rating.presentation.review.UserReviewsActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import shgardi.finance.wallet.presentation.WalletCourierActivity
import shgardi.finance.wallet.presentation.bankaccounts.BankAccountsActivity
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class SideMenuFragment : CourierAppBaseAFragment<FragmentSideMenuBinding>(), SideMenuListeners {


    private var isFinanceCollapsed: Boolean = true
    private var isSupportCollapsed: Boolean = true

    // courier data
    private val profileViewModel by activityViewModels<ProfileViewModel>()

    @Inject
    lateinit var profilePref: ProfilePref
    @Inject
    lateinit var stackHolderUseCase : StackHolderUseCase
    @Inject
    lateinit var chatNavigator: ChatNavigator


    //change lang
    private val settingViewModel: SettingViewModel by activityViewModels()
    private val homeViewModel: HomeViewModel by activityViewModels()

    //premium shifts
    private val premiumProgramVM: PremiumProgramVM by viewModels()

    //citc
    private val sideMenuViewModel by activityViewModels<SideMenuViewModel>()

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
        getCitcStatus()
    }

    private fun getCitcStatus() {

        binding.flFrag.clCitc.setOnClickListener {
            openWebViewActivity(
                PERMIT_SHGARDI_APP, getString(R.string.citc), requireActivity()
            )
        }

        lifecycleScope.launchWhenStarted {
            sideMenuViewModel.citcRegistration.collect {
                if (it?.isShownRegisterLink == true) {
                    binding.flFrag.clCitc.visibility = View.VISIBLE

                } else {
                    binding.flFrag.clCitc.visibility = View.GONE
                }
            }
        }
    }

    private fun initDonationVisibility() {
        lifecycleScope.launchWhenResumed {
            homeViewModel.getGeneralConfigLiveData.collectLatest {
                if(it.status == Status.LOADING ) return@collectLatest
                handleDonationSection(it.data?.isShowDonationSectionForCourier() ?: false)
            }
        }

    }

    private fun handleDonationSection(show: Boolean) {
        if (show) {
            binding.donationContainer.visibility = View.VISIBLE
            val id = binding.donationContainer.id
            replaceFragment(DonationBarFragment(), id, false)
        }
    }

    private fun setReviewsConfigurations() {
        binding.flFrag.clReviews.setOnClickListener {
            UserReviewsActivity.start(requireContext(), UserType.DRIVER.typeId)
        }
    }

    private fun badgeVisibility() {
        if (profilePref.getUserInfo().isActivated == true) {
            binding.ivBadge.visibility = View.VISIBLE
        } else {
            binding.ivBadge.visibility = View.GONE
        }
    }

    private fun initProfile() {
        profileViewModel.getUserPref()
        profileViewModel.profileDataLiveData.observe(viewLifecycleOwner) {
            when (it.status) {
                Status.LOADING -> {
                }
                Status.SUCCESS -> {
                    courierInfo(it.data)
                }
                else -> {
                }
            }
        }
    }

    private fun openEditProfile() {

        val activity = activity

        if (activity is MainActivity) activity.navigateToEitherUpdateOrProfileFragment()

    }


    private fun changeLang() {
        binding.clChangeLang.setOnClickListener {
            if (!isInternetConnected(requireContext())) {
                toast(getString(R.string.no_internet))
                return@setOnClickListener
            }
            settingViewModel.changeServerLanguage(requireContext())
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

    private fun addObservers() {
        premiumProgramVM.errorMsgLD.observe(this) { dataLayerError ->
            hideDialogLoading()

            dataLayerError?.getMessage(requireActivity())?.let { message ->
                ToastUtils.showErrorToast(requireActivity(), message)
            }
        }
    }

    private fun initMenuItems() {
        binding.event = this
        homeViewModel.getGeneralConfigModel().let { config ->
            with(binding.flFrag) {
                sideRequest.isVisible = config.isCompensationFeature()
                tvSideRequest.isVisible = config.isCompensationFeature()
                sideContact.isVisible = config.isHotlineAppearance()
                tvContact.isVisible = config.isHotlineAppearance()
                clVideo.isVisible = config.videoTutorial() && !config.getVideoTutorialUrl().isEmpty()
                // shgardi pouch visibility
                clPouch.isVisible = config.isPouchEnabled()
                clPoints.isVisible = config.courierLoyaltyPoints?: false

                //Init premium programs
                viewLifecycleOwner.lifecycleScope.launch {
                    stackHolderUseCase.stackHolderObservable.collectLatest {
                        if (it == StackHolderFeature.TALQA){
                            clPremiumProgram.isVisible = false
                            clTalqaProgram.isVisible = true
                        }
                        else {
                            clPremiumProgram.isVisible = config.isPremiumProgramAvailable()
                            clTalqaProgram.isVisible = false
                        }
                    }
                }

            }
        }
        if (isFinanceCollapsed.not()) {
            expandFinance()
        } else {
            collapseFinance()
        }


        if (isSupportCollapsed.not()) expandSupport()
        else collapseSupport()


        // home fragment
        binding.flFrag.clHome.setOnClickListener {
            activity?.onBackPressed()
        }

        // my orders fragment
        binding.flFrag.clOrders.setOnClickListener {
            if (NetworkingUtils.isNetworkConnected) {
                findNavController().navigate(R.id.myOrdersFragment)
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
            if (isSupportCollapsed) expandSupport()
            else collapseSupport()
        }

        binding.flFrag.walletContainer.setOnClickListener {
//            WalletActivity.startActivity(requireContext())
            requireActivity().startActivity(Intent(requireActivity(), WalletCourierActivity::class.java))
            //findNavController().navigate(R.id.walletFragment)
        }

        binding.flFrag.tvSideBankAcc.setOnClickListener {
            requireActivity().startActivity(Intent(requireActivity(), BankAccountsActivity::class.java))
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
        // complaints and suggestion
        binding.flFrag.clComplaints.setOnClickListener {
            ClickUtills.canClick {
                showCompalintsDialog()
            }
        }

        binding.flFrag.tvSideSupportt.setOnClickListener {
            openChatSupport()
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
            }
        }

        //video Tutorial
        binding.flFrag.clVideo.setOnClickListener {
            when {
                NetworkingUtils.isNetworkConnected -> openWebViewActivity(
                   getVideoTutorialLink(),
                    getString(R.string.video_tutorial),
                    requireActivity()
                )
                else -> doToast(
                    requireContext(), getString(R.string.no_internet), Toast.LENGTH_SHORT
                )
            }
        }

        binding.flFrag.tvContact.setOnClickListener {
            callUs()
        }

        binding.flFrag.clTalqaProgram.setSafeOnClickListener {
            navigateToTalqaProgram()
        }
    }

    private fun openChatSupport() {
        val context = context ?: return
        chatNavigator.openChatSessions(context)
    }

    private fun navigateToTalqaProgram() {
        TalqaProgramActivity.start(requireContext())
    }

    private fun getGeneralConfigModel() = homeViewModel.getGeneralConfigModel()

    private fun getVideoTutorialLink() = homeViewModel.getGeneralConfigModel().getVideoTutorialUrl()

    private fun showCompalintsDialog() {
        ComplaintSuggestionBottomSheetFragment.show(
            fm = childFragmentManager,
            userTypeId = UserType.DRIVER.typeId,
            toEmail = homeViewModel.getGeneralConfigModel().getComplaintSuggestionEmail()
        )
    }

    private fun callUs() {
        val activity = activity
        if (activity is MainActivity) activity.callUs()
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

    override fun openMyPoints() {
        startActivity(Intent(requireActivity(), LoyaltyActivity::class.java))
    }


}
package base.shgardi.basestructure.presentation.authentication.verifyaccount

import android.os.Bundle
import android.view.View
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.App
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.authentication.config.ChangeConfigActivity
import base.shgardi.basestructure.base.authentication.config.DebugEnvPrefs
import base.shgardi.basestructure.base.authentication.login.dialog.SelectCountryCodeDialog
import base.shgardi.basestructure.databinding.FragmentVerifyAccountBinding
import base.shgardi.basestructure.databinding.LayoutCancelBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.AuthenticationInteraction
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity.Companion.IS_BOTTOM_SHEET_VIEW
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity.Companion.OPEN_ON_SCREEN
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType
import base.shgardi.basestructure.utils.*
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class VerifyAccountFragment :
    BaseAuthenticationFragment<FragmentVerifyAccountBinding>(), VerifyAccountInterface {

    override val layoutRes: Int
        get() = R.layout.fragment_verify_account

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.VerifyAccount

    val viewModel: VerifyAccountViewModel by viewModels()

    @Inject
    lateinit var debugEnvPrefs: DebugEnvPrefs

    private val selectedCountry = MutableStateFlow(CountryUiState.createKSAObject())

    private fun showContinueWithoutLogin(): Boolean =
        doWhenUserType(user = {
            activity is LoginAndSignupActivity
        }, courier = {
            false
        })

    var phoneNumber: String? = ""


    override fun initUI(savedInstanceState: Bundle?) {
        checkOpenOnScreen()

        binding.viewInterface = this

        setupObservers()
        observeEvents()
        observeUiState()

        handleUI()
    }

    private fun checkOpenOnScreen() {
        requireActivity().intent?.let { intent ->
            if (intent.hasExtra(OPEN_ON_SCREEN)) {
                when (intent.getSerializableExtra(OPEN_ON_SCREEN) as AuthScreenName) {
                    AuthScreenName.LoginWithPassword -> {
                        intent.getStringExtra(LoginAndSignupActivity.PHONE_NUMBER)?.let { phone ->
                            goToLoginWithPasswordScreen(phone)
                        }
                    }

                    AuthScreenName.CreatePassword -> {
                        goToCreatePassword()
                    }
                    AuthScreenName.CreateProfile -> {
                        goToCompleteProfile()
                    }
                    AuthScreenName.ResetPassword -> {
                        goToResetPassword()
                    }
                    else -> {}
                }
            }

        }
    }

    private fun goToResetPassword() {
        findNavController().navigate(VerifyAccountFragmentDirections.actionVerifyAccountToResetPasswordFragment())
    }

    private fun goToCompleteProfile() {
        doWhenUserType(user = {
            findNavController().navigate(VerifyAccountFragmentDirections.actionVerifyAccountToUserCompleteProfile())
        }, courier = {
            findNavController().navigate(VerifyAccountFragmentDirections.actionVerifyAccountToCourierCompleteProfileFragment())
        })
    }

    private fun goToCreatePassword() {
        findNavController().navigate(VerifyAccountFragmentDirections.actionVerifyAccountToCreateNewPassword())
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                selectedCountry.collectLatest {
                    binding.countryUiState = it
                    viewModel.selectedCountryCode = it.countryCode
                }
            }
        }
    }

    private fun observeUiState() {

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.action }.filterNotNull().collectLatest { event ->
                    event.getContentIfNotHandled()?.let { action ->
                        when (action) {
                            is VerifyAccountAction.GoToLoginWithPasswordScreen ->
                                goToLoginWithPasswordScreen(action.phoneNumber)

                            is VerifyAccountAction.GoToUserSuspendedScreed ->
                                (requireActivity() as AuthenticationInteraction).goToUserSuspendedScreen(
                                    action.reason,
                                    false,
                                    action.time,
                                    false
                                )


                            is VerifyAccountAction.GoToVerifyPhoneNumberScreen -> {
                                findNavController().navigate(
                                    VerifyAccountFragmentDirections.actionVerifyAccountToVerifyPhoneNumber(
                                        action.phoneNumber,
                                        action.isUsingFirebase,
                                        SmsType.UserSMSVerificationAuthCode,
                                        authScreenName
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun goToLoginWithPasswordScreen(phoneNumber: String) {
        findNavController().navigate(
            VerifyAccountFragmentDirections.actionVerifyAccountToLoginWithPassword(
                phoneNumber
            )
        )
    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is VerifyAccountEvents.Error.InvalidPhoneNumber -> {
                        toast(getString(event.errorMsg))
                        YoYo.with(Techniques.Shake).duration(500).playOn(binding.llPhoneNumber)
                    }
                }
            }
        }
    }

    override fun onChooseCountryCodeIconClicked() {
        SelectCountryCodeDialog().showDialogFragment(
            this.requireContext(),
            object : SelectCountryCodeDialog.CountryCodeListener {
                override fun onChooseKSA() {
                    selectedCountry.value = CountryUiState.createKSAObject()
                }

                override fun onChooseEG() {
                    selectedCountry.value = CountryUiState.createEGObject()
                }
            },
            viewModel.selectedCountryCode
        )
    }

    override fun onChangeConfigurationClicked() {
        ChangeConfigActivity.start(this.requireActivity())
    }

    override fun onContinueWithoutLoginClicked() {
        (requireActivity() as AuthenticationInteraction).goToMainScreen(true)
    }

    private fun handleUI() {
        binding.tvChangeConfig.isVisible = (App.appInstance?.getIsDebugBuild() == true)

        binding.tvChangeConfig.text = getString(R.string.env).plus(debugEnvPrefs.getFlavorName())

        binding.etCurrentNumber.addTextChangedListener {
            binding.btnContinue.isEnabled = !it.isNullOrEmpty()
        }

        binding.continueNoLogin.isVisible = showContinueWithoutLogin()
        binding.tvOr.isVisible = showContinueWithoutLogin()

        if (requireActivity().intent.getBooleanExtra(IS_BOTTOM_SHEET_VIEW, false))
            setupBottomSheetView()
    }

    private fun setupBottomSheetView() {
        binding.headerLayout.visibility = View.INVISIBLE
        binding.continueNoLogin.isVisible = false
        binding.tvOr.isVisible = false
        binding.container.addView(LayoutCancelBinding.inflate(layoutInflater).let {
            it.cancel.setOnClickListener {
                requireActivity().finish()
            }
            it.root
        })
    }

    override fun onChangeAppLanguageClicked() {
        changeLanguage()
        restartOnSameScreen()
    }

    override fun onTermsAndConditionsClicked() {
        if (!isInternetConnected(this.requireContext()))
            return
        openWebViewActivity(
            driverTerms,
            getString(R.string.terms_and_conditions),
            this.requireActivity()
        )
    }

    override fun onPrivacyAndPolicyClicked() {
        if (!isInternetConnected(this.requireContext()))
            return
        openWebViewActivity(
            driverPrivacy,
            getString(R.string.policy_of_privacy),
            this.requireActivity()
        )
    }

    override fun onContinueClicked() {
        if (!isInternetConnected(this.requireContext())) {
            doToast(this.requireContext(), getString(R.string.no_internet_connection))
            return
        }

        ClickUtils.canClick {
            val phoneNumber = binding.etCurrentNumber.text.trim().toString()
            viewModel.verifyPhoneNumber(phoneNumber, userType())
        }
    }

    fun hideLanguage() {
        binding.layoutChangeAppLang.root.isGone = true
    }

    fun hideEnvironment() {
        binding.tvChangeConfig.isGone = true
    }
}
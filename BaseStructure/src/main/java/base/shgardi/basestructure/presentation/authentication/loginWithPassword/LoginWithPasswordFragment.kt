package base.shgardi.basestructure.presentation.authentication.loginWithPassword

import android.os.Bundle
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentLoginWithPasswordBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.AuthenticationInteraction
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.presentation.authentication.LoginAndSignupActivity
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.doToast
import base.shgardi.basestructure.utils.isInternetConnected
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginWithPasswordFragment : BaseAuthenticationFragment<FragmentLoginWithPasswordBinding>(),
    LoginWithPasswordInterface {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.LoginWithPassword

    override val layoutRes: Int
        get() = R.layout.fragment_login_with_password

    private val args: LoginWithPasswordFragmentArgs by navArgs()

    private val viewModel by viewModels<LoginWithPasswordViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {
        binding.viewInterface = this

        doIfCourier {
            binding.btnLogin.background =
                ContextCompat.getDrawable(
                    requireContext(),
                    R.drawable.button_selector_confirm_yellow
                )!!
            binding.btnLogin.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.black)
            )
        }

        setPhoneNumberAndCountryCode(args.mobile)
        setTitleAndSlogan()

        observeEvents()
        observeUiState()

        if (requireActivity().intent.getBooleanExtra(LoginAndSignupActivity.IS_BOTTOM_SHEET_VIEW,false))
            setupBottomSheetView()
    }

    private fun setupBottomSheetView() {
        binding.changeLangContainer.container.isVisible = false
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }
                }
            }
        }

    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is LoginWithPasswordEvent.ShakePasswordView -> {
                        shakePasswordView(event.stringId)
                    }
                    is LoginWithPasswordEvent.GoToMainScreen ->{
                        (requireActivity() as AuthenticationInteraction).goToMainScreen()
                        (requireActivity() as AuthenticationInteraction).whenUserLoggedIn()
                    }

                    is LoginWithPasswordEvent.GoToVerifyPhoneNumberScreen -> goToVerifyPhoneNumberScreen(
                        event.isSMSSent
                    )
                }
            }
        }
    }

    private fun shakePasswordView(@StringRes stringRes: Int) {
        YoYo.with(Techniques.Shake).duration(500).playOn(binding.clNewPassword)
        binding.etNewPassword.error = getString(stringRes)
    }

    private fun setPhoneNumberAndCountryCode(phoneNumber: String) {
        try {
            val countryCode = if (phoneNumber.startsWith("+2")) "EG" else "SA"
            val phone =
                if (phoneNumber.startsWith("+2")) phoneNumber.substring(2) else phoneNumber.substring(
                    4
                )
            binding.etCurrentNumber.setText(phone)
            binding.tvCountryCodeNumber.setCountryForNameCode(countryCode)
        } catch (e: Exception) {
            e.printStackTrace()
            toast(e.message ?: getString(R.string.anErrorOccured))
            findNavController().popBackStack()
        }
    }

    override fun onChangeAppLanguageClicked() {
        changeLanguage()
        restartOnSameScreen(requireActivity().intent.apply {
            putExtra(LoginAndSignupActivity.PHONE_NUMBER, args.mobile)
        })
    }

    private fun setTitleAndSlogan() {
        doIfUser {
            binding.include2.tvTitle.text = getString(R.string.shgardi)
            binding.include2.tvSlogan.text = getString(R.string.order_anything_now)
        }
    }

    override fun onBtnConfirmClicked() {
        if (!isInternetConnected(this.requireContext())) {
            doToast(this.requireContext(), getString(R.string.no_internet_connection))
            return
        }

        ClickUtils.canClick {
            val password = binding.etNewPassword.text.toString()
            viewModel.login(args.mobile, password, userType())
        }
    }


    override fun onResetPasswordClicked() {
        if (!isInternetConnected(this.requireContext())) {
            doToast(this.requireContext(), getString(R.string.no_internet_connection))
            return
        }

        ClickUtils.canClick {
            viewModel.resetPassword(args.mobile, userType())
        }
    }

    private fun goToVerifyPhoneNumberScreen(isSMSSent: Boolean) {
        findNavController().navigate(
            LoginWithPasswordFragmentDirections.actionLoginWithPasswordToVerifyPhoneNumber(
                args.mobile,
                !isSMSSent,
                SmsType.ForgetPasswordCode,
                authScreenName
            )
        )
    }

}
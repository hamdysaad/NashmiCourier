package base.shgardi.basestructure.presentation.authentication.changepassword.changepassword

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentChangePasswordBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType
import base.shgardi.basestructure.utils.ClickUtils
import base.shgardi.basestructure.utils.isInternetConnected
import com.daimajia.androidanimations.library.Techniques
import com.daimajia.androidanimations.library.YoYo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ChangePasswordFragment
    : BaseAuthenticationFragment<FragmentChangePasswordBinding>(),
    ChangePasswordInterface {


    private val viewModel by viewModels<ChangePasswordViewModel>()
    override val layoutRes: Int
        get() = R.layout.fragment_change_password

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.ChangePassword


    override fun initUI(savedInstanceState: Bundle?) {
        binding.changePasswordInterface = this
        doIfUser {
            binding.resetPasswordContainer.isVisible = false
        }
        observeEvents()
        observeUIState()
        addTextWatcher()
    }

    private fun observeUIState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }.distinctUntilChanged().collectLatest {
                    if (it) showDialogLoading()
                    else hideDialogLoading()
                }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.collectLatest {
                    if (it.isError) {
                        it.errorMessage?.let { msg -> toast(msg) }
                            ?: toast(getString(it.errorResId))
                    }

                    if (it.isSuccess) {
                        toast(getString(R.string.message_password_has_changed_successfully))
                        requireActivity().finish()
                    }
                }
            }
        }
    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is ChangePasswordEvent.InvalidNewPass -> focusWithShake(binding.etNewPassword)
                    is ChangePasswordEvent.InvalidCurrentPassword -> focusWithShake(binding.etCurrentPassword)
                    is ChangePasswordEvent.GoToVerifyPhoneNumberScreen -> goToVerificationScreen(
                        event.mobileNumber,
                        event.isSMSSent
                    )
                }
            }
        }
    }

    private fun focusWithShake(view: View) {
        view.requestFocus()
        YoYo.with(Techniques.Shake).duration(500).playOn(view)
    }

    private fun goToVerificationScreen(mobileNumber: String, smsSent: Boolean) {
        findNavController().navigate(
            ChangePasswordFragmentDirections.actionChangePasswordFragmentToVerifyPhoneNumberForChangePassword(
                mobileNumber,
                !smsSent,
                SmsType.ForgetPasswordCode,
                authScreenName
            )
        )
    }

    override fun forgetPassword() {
        ClickUtils.canClick {
            viewModel.forgetPassword(userType())
        }
    }

    override fun confirmPress() {
        ClickUtils.canClick {

            if (!isInternetConnected(requireContext())) {
                toast(getString(R.string.no_internet_connection))
                return@canClick
            }

            val currentPassword = binding.etCurrentPassword.text.toString().trim()
            val newPassword = binding.etNewPassword.text.toString().trim()
            val confirmNewPassword = binding.etConfirmNewPassword.text.toString().trim()

            if (newPassword == confirmNewPassword) {
                viewModel.changePassword(currentPassword, newPassword)
            } else {
                toast(getString(R.string.new_password_not_matched))
            }
        }
    }

    override fun onBackBtnPressed() {
        ClickUtils.canClick {
            requireActivity().finish()
        }
    }

    private fun addTextWatcher() {
        binding.etCurrentPassword.addTextChangedListener {
            enableOrDisableConfirm(areAllFieldsSatisfied())
        }
        binding.etNewPassword.addTextChangedListener {
            enableOrDisableConfirm(areAllFieldsSatisfied())
        }
        binding.etConfirmNewPassword.addTextChangedListener {
            enableOrDisableConfirm(areAllFieldsSatisfied())
        }
    }

    private fun enableOrDisableConfirm(enable: Boolean) {
        if (enable) {
            binding.btnConfirmCreatePassword.isEnabled = true
            binding.btnConfirmCreatePassword.setBackgroundResource(R.drawable.rounded_bg_outrageo_orange)
        } else {
            binding.btnConfirmCreatePassword.isEnabled = false
            binding.btnConfirmCreatePassword.setBackgroundResource(R.drawable.button_disabled_rounded_corner_30)
        }
    }

    private fun areAllFieldsSatisfied(): Boolean {
        return !binding.etCurrentPassword.text.trim()
            .isEmpty() && !binding.etNewPassword.text.trim()
            .isEmpty() && !binding.etConfirmNewPassword.text.trim().isEmpty()
    }

}
package base.shgardi.basestructure.presentation.authentication.createPassword

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentCreateNewPasswordBinding
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.AuthenticationInteraction
import base.shgardi.basestructure.presentation.authentication.BaseAuthenticationFragment
import base.shgardi.basestructure.utils.ClickUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
open class CreateNewPasswordFragment
    : BaseAuthenticationFragment<FragmentCreateNewPasswordBinding>(), CreatePasswordInterface {


    override val authScreenName: AuthScreenName
        get() = AuthScreenName.CreatePassword

    protected val viewModel by viewModels<CreateNewPasswordViewModel>()

    override val layoutRes: Int
        get() = R.layout.fragment_create_new_password

    override fun initUI(savedInstanceState: Bundle?) {
        binding.createPasswordInterface = this
        bindings()
        observeEvents()
        addTextListener()
        observeUiState()
        doIfCourier {
            binding.btnSignOut.isVisible = false
        }
    }

    private fun bindings() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    toast(getString(R.string.please_create_a_password))
                }
            })

        viewModel.getUserPhoneNumber {
            it?.let { number -> binding.textViewPhone.text = number }
        }

        binding.btnConfirmChanges.background = ContextCompat.getDrawable(
            this.requireContext(),
            R.drawable.button_selector_confirm_yellow
        )
        binding.btnConfirmChanges.setTextColor(
            ContextCompat.getColor(this.requireContext(), R.color.black)
        )
    }

    private fun observeEvents() {
        viewModel.event.observe(viewLifecycleOwner) {
            it.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is CreateNewPasswordEvent.InvalidPass -> binding.etEnterPassword.requestFocus()
                    is CreateNewPasswordEvent.InvalidConfirmPass -> binding.etConfPass.requestFocus()
                }
            }
        }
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

                    if (it.isSuccess) {
                        onPasswordCreated()
                    }
                }
            }
        }
    }

    open fun onPasswordCreated() {
        (requireActivity() as AuthenticationInteraction).goToMainScreen()
        (requireActivity() as AuthenticationInteraction).whenUserRegistered()
    }

    override fun onBtnConfirmClicked() {
        ClickUtils.canClick {
            val password = binding.etEnterPassword.text.toString().trim()
            val confirmPass = binding.etConfPass.text.toString().trim()
            viewModel.createPassword(password, confirmPass)
        }
    }

    override fun onSignOutClicked() {
        if (requireActivity() is AuthenticationInteraction) {
            (requireActivity() as AuthenticationInteraction).logout(true)
        }
    }

    override fun onBackBtnPressed() {
        ClickUtils.canClick {
            toast(getString(R.string.please_create_a_password))
        }
    }

    private fun addTextListener() {
        binding.etEnterPassword.addTextChangedListener {
            binding.btnConfirmChanges.isEnabled =
                it?.isEmpty() == false && binding.etConfPass.text.isNullOrEmpty() == false
        }
        binding.etConfPass.addTextChangedListener {
            binding.btnConfirmChanges.isEnabled =
                it?.isEmpty() == false && binding.etEnterPassword.text.isNullOrEmpty() == false

        }
    }

}
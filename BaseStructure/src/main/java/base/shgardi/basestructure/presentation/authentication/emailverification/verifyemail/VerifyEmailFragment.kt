package base.shgardi.basestructure.presentation.authentication.emailverification.verifyemail

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentVerifyEmailBinding
import base.shgardi.basestructure.presentation.authentication.emailverification.BaseVerifyEmailFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class VerifyEmailFragment :
    BaseVerifyEmailFragment<FragmentVerifyEmailBinding>(), VerifyEmailListener {

    override val layoutRes: Int
        get() = R.layout.fragment_verify_email

    val viewModel by viewModels<VerifyEmailViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {

        if (requireVerifyEmailActivity().openOnEnterConfirmEmailScreen)
            navigateToEnterEmail()

        binding.listener = this

        observeUi()
        observeEvent()
    }

    private fun observeUi() {
        // observe loading state
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.state.map { it.isLoading }
                    .distinctUntilChanged().collect {
                        if (it) showDialogLoading()
                        else hideDialogLoading()
                    }
            }
        }
    }

    private fun observeEvent() {
        viewModel.event.observe(this) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is VerifyEmailEvent.CloseVerificationActivity -> {
                        requireVerifyEmailActivity().closeVerifyEmailActivity()
                    }
                }
            }
        }
    }

    private fun navigateToEnterEmail() {
        findNavController().navigate(VerifyEmailFragmentDirections.actionVerifyEmailFragmentToEnterEmailFragment())
    }

    override fun onBtnVerifyClicked() {
        navigateToEnterEmail()
    }

    override fun onBtnVerifyLaterClicked() {
        viewModel.verifyLater()
    }


}

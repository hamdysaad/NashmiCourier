package base.shgardi.basestructure.presentation.authentication.emailverification.enteremail

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.FragmentEnterEmailBinding
import base.shgardi.basestructure.presentation.authentication.emailverification.BaseVerifyEmailFragment
import base.shgardi.basestructure.utils.ClickUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class EnterEmailFragment : BaseVerifyEmailFragment<FragmentEnterEmailBinding>(), EnterEmailListener{
    override val layoutRes: Int
        get() = R.layout.fragment_enter_email

    val viewModel by viewModels<EnterEmailViewModel>()

    override fun initUI(savedInstanceState: Bundle?) {

        viewModel.getUserEmailAddress {
            it?.let { email -> binding.etEmaill.setText(email) }
        }

        binding.listener = this

        handleBackPressed()
        observeUi()
        observeEvent()
    }

    private fun observeEvent() {
        viewModel.event.observe(this) {
            it?.getContentIfNotHandled()?.let { event ->
                when (event) {
                    is EnterEmailEvent.GoToVerificationCode -> {
                        val e = binding.etEmaill.text.toString().trim()
                        findNavController().navigate(
                            EnterEmailFragmentDirections.actionEnterEmailFragmentToVerifyCodeEmailFragment(
                                e
                            )
                        )
                    }
                }
            }
        }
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

    private fun handleBackPressed() {
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true
            ) {
                override fun handleOnBackPressed() {
                    back()
                }
            }

        requireActivity().onBackPressedDispatcher.addCallback(this, callback)
    }

    private fun back() {
        if (requireVerifyEmailActivity().openOnEnterConfirmEmailScreen) {
            requireVerifyEmailActivity().closeVerifyEmailActivity()
        } else
            findNavController().popBackStack()
    }

    override fun onBackClicked() {
        back()
    }

    override fun onBtnConfirmClicked() {
        ClickUtils.canClick {
            val email = binding.etEmaill.text.toString().trim()
            viewModel.sendEmail(email) }
    }

}


package base.shgardi.basestructure.presentation.authentication.changephonenumber.verifynewphonenumber

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.shgardi.basestructure.presentation.authentication.AuthScreenName
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerifyPhoneNumberFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@AndroidEntryPoint
class VerifyNewPhoneNumberFragment : VerifyPhoneNumberFragment() {

    override val authScreenName: AuthScreenName
        get() = AuthScreenName.VerifyNewPhoneNumber

    private val viewModel by viewModels<VerifyNewPhoneNumberViewModel>()


    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)

        observeSubUiState()
    }

    private fun observeSubUiState() {
        //Observe loading state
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
                    } else if (it.isPhoneChanged) {
                        requireActivity().finish()
                    }
                }
            }
        }

    }

    override fun onVerificationSuccess() {
        viewModel.changePhoneNumber(args.mobileNumber, userType())
    }

}
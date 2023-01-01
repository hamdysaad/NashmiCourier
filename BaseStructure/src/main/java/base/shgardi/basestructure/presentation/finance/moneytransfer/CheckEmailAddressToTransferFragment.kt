package base.shgardi.basestructure.presentation.finance.moneytransfer

import android.os.Bundle
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.FragmentCheckMailForTransferBinding
import base.shgardi.basestructure.presentation.authentication.emailverification.enteremail.EnterEmailViewModel
import base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state.CheckEmailVerifyToTransferUiState
import base.shgardi.basestructure.utils.backToPreviousScreen
import base.shgardi.basestructure.utils.navigateSafe
import base.shgardi.basestructure.wallet.AbstractWalletActivity
import base.shgardi.basestructure.wallet.MoneyTransferViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CheckEmailAddressToTransferFragment :
        BackToolbarFragment<FragmentCheckMailForTransferBinding>() {

    override val layoutRes: Int
        get() = R.layout.fragment_check_mail_for_transfer

    private lateinit var checkEmailUiState: CheckEmailVerifyToTransferUiState
    val viewModel by viewModels<EnterEmailViewModel>()
    private val moneyTransferViewModel by viewModels<MoneyTransferViewModel>()
    val args: CheckEmailAddressToTransferFragmentArgs by navArgs()
    override fun initUI(savedInstanceState: Bundle?) {
        checkEmailUiState = CheckEmailVerifyToTransferUiState(requireContext())
        moneyTransferViewModel.request = args.walletTransferRequest
        observeUi()
        binding.checkEmail = checkEmailUiState
        binding.btnConfirm.setOnClickListener {
            if (checkEmailUiState.emailValidation == false)
                (activity as AbstractWalletActivity).openVerifyEmail()
            else
                makeRequest()
        }
    }

    private fun makeRequest() {
        moneyTransferViewModel.addTransferRequest()
    }

    override fun onResume() {
        super.onResume()

        viewModel.getUserEmailAddress {
            checkEmailUiState.updateUserEmail(it)
            checkEmailUiState.updateEmailValidation(!it.isNullOrEmpty())

            viewModel.isCurrentEmailVerify {
                checkEmailUiState.updateEmailValidation(it)

            }
        }


    }

    private fun observeUi() {

        lifecycleScope.launch {
            moneyTransferViewModel.addMoneyTransferFlowState.collect {
                when (it.status) {
                    Status.LOADING -> showDialogLoading()
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        navigateToVerificationScreen(it.data?.id)
                        moneyTransferViewModel.addMoneyTransferFlowState.emit(Resource.empty())
                    }
                    else -> {}
                }
            }
        }
    }

    private fun navigateToVerificationScreen(id: String?) {
        // add id to request
        if (id != null) {
            moneyTransferViewModel.request.userId = id.toString()
            navigateSafe(
                    CheckEmailAddressToTransferFragmentDirections.actionCheckEmailVerifyToVerifyCodeEmailTransferMoneyFragment(
                            moneyTransferViewModel.request
                    )
            )
        }
    }

    override val title: String
        get() = getString(R.string.email_address)

    override fun onStartIconClick() {
        backToPreviousScreen()
    }
}


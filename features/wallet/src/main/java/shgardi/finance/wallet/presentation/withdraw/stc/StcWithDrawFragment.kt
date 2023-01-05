package shgardi.finance.wallet.presentation.withdraw.stc

import android.os.Bundle
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.shgardi.auth.presentation.CountryUiState
import com.shgardi.basecore.presentation.bases.NavigationBaseFragment
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.FragmentStcWithdrawBinding
import shgardi.finance.withdraw.presentation.stc.ui_state.WithDrawStcUiState
import shgardi.finance.wallet.presentation.withdraw.stc.view_model.StcViewModel

@AndroidEntryPoint
class StcWithDrawFragment : NavigationBaseFragment<FragmentStcWithdrawBinding>(),
    StcWithDrawListener {

    private val stcViewModel by viewModels<StcViewModel>()

    override fun setUpBindings() {
        binding.event = this
        binding.countryUiState = CountryUiState.createKSAObject()
        stcViewModel.withDrawStcUiState = WithDrawStcUiState(requireActivity())
    }

    override fun getFragmentArguments() {
        val intent = requireActivity().intent
        stcViewModel.withDrawStcUiState.setupUiState(
            commission = intent?.getDoubleExtra("finalCommission", 0.0) ?: 0.0,
            walletValue = intent?.getDoubleExtra("walletValue", 0.0) ?: 0.0,
            minTransaction = intent?.getDoubleExtra("minTransaction", 0.0) ?: 0.0,
            maxTransaction = intent?.getDoubleExtra("maxTransaction", 0.0) ?: 0.0,
        )
        binding.uiState = stcViewModel.withDrawStcUiState

    }

    override val layoutRes: Int
        get() = R.layout.fragment_stc_withdraw

    override fun claimMoney() {
        navigateSafe(
            StcWithDrawFragmentDirections.actionStcWithDrawFragmentToStcConfirmationDialog(
                stcViewModel.withDrawStcUiState.walletValue.toFloat(),
                stcViewModel.withDrawStcUiState.phoneNumber ?: "",
                stcViewModel.withDrawStcUiState.transactionValue.toFloat(),
                stcViewModel.withDrawStcUiState.commissionValue.toFloat(),
                stcViewModel.withDrawStcUiState.commission.toFloat()
            )
        )
    }

    override fun apiCalling() {
        setFragmentResultListener("action") { _: String, bundle: Bundle ->
            val action: String? = bundle.getString("action")
            if (action != null && action == "start_with_draw")
                stcViewModel.claimMoney()
            if (action != null && action == "wallet")
                requireActivity().finish()
        }
    }

    override fun observeAPICall() {
        lifecycleScope.launchWhenResumed {
            stcViewModel.claimMoneyResponse.collectLatest {
                when (it.status) {
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showClaimDialogStatus(
                            Status.ERROR.ordinal,
                            it.message ?: getString(R.string.check_account_number)
                        )
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showClaimDialogStatus(Status.SUCCESS.ordinal, "")
                    }
                    else -> {}
                }
            }
        }
    }

    private fun showClaimDialogStatus(type: Int, errorString: String) {
        navigateSafe(
            StcWithDrawFragmentDirections.actionStcWithDrawFragmentToClaimSuccessDialog(
                type,
                stcViewModel.withDrawStcUiState.walletValue.toString(),
                stcViewModel.withDrawStcUiState.transactionValue.toFloat(),
                errorString
            )
        )
    }
}
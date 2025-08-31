package shgardi.finance.wallet.presentation.withdraw.stc

import android.os.Bundle
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.shgardi.basecore.custom_views.country_code.CountryUiState
import com.shgardi.basecore.presentation.bases.NavigationBaseFragment
import com.shgardi.basecore.presentation.extensions.navigateSafe
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.FragmentStcWithdrawBinding
import shgardi.finance.wallet.domain.models.ClaimMoneyResult
import shgardi.finance.wallet.presentation.withdraw.stc.ui_state.WithDrawStcUiState
import shgardi.finance.wallet.presentation.withdraw.stc.view_model.WithDrawViewModel

@AndroidEntryPoint
class StcWithDrawFragment : NavigationBaseFragment<FragmentStcWithdrawBinding>(),
    StcWithDrawListener {

    private val withDrawViewModel by viewModels<WithDrawViewModel>()

    override fun setUpBindings() {
        binding.event = this
        binding.countryUiState = CountryUiState.createKSAObject()
        withDrawViewModel.withDrawStcUiState = WithDrawStcUiState(requireActivity())
    }

    override fun getFragmentArguments() {
        val intent = requireActivity().intent
        val claimRequest = intent?.getParcelableExtra<ClaimResponse>("ClaimResponse")
        withDrawViewModel.withDrawStcUiState.setupUiState(
            commission = claimRequest?.commission ?: 0.0,
            walletValue = intent?.getDoubleExtra("walletValue", 0.0) ?: 0.0,
            minTransaction = claimRequest?.minAmountAllowed ?: 0.0,
            maxTransaction = claimRequest?.maxAmountAllowed ?: 0.0,
            isPercentage = claimRequest?.isPrecentage ?: false,
            commissionVat = claimRequest?.commissionVat ?: 0.0
        )
        binding.uiState = withDrawViewModel.withDrawStcUiState

    }

    override val layoutRes: Int
        get() = R.layout.fragment_stc_withdraw

    override fun claimMoney() {
        navigateSafe(
            StcWithDrawFragmentDirections.actionStcWithDrawFragmentToStcConfirmationDialog(
                withDrawViewModel.withDrawStcUiState.walletValue.toFloat(),
                withDrawViewModel.withDrawStcUiState.phoneNumber ?: "",
                withDrawViewModel.withDrawStcUiState.transactionValue.toFloat(),
                withDrawViewModel.withDrawStcUiState.commissionValue.toFloat(),
                withDrawViewModel.withDrawStcUiState.commission.toFloat()
            )
        )
    }

    override fun apiCalling() {
        setFragmentResultListener("action") { _: String, bundle: Bundle ->
            val action: String? = bundle.getString("action")
            if (action != null && action == "start_with_draw")
                withDrawViewModel.claimMoneyWithStc()
            if (action != null && action == "wallet")
                requireActivity().finish()
        }
    }

    override fun observeAPICall() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED){
                withDrawViewModel.claimMoneyResponse.collectLatest {
                    when (it) {
                        is ClaimMoneyResult.Loading ->  showDialogLoading()
                        is ClaimMoneyResult.Error -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.ERROR.ordinal, it.resource.message ?: getString(R.string.check_account_number))
                        }
                        is ClaimMoneyResult.Success -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.SUCCESS.ordinal, "")
                        }
                        is ClaimMoneyResult.CantWithdraw -> {
                            hideDialogLoading()
                            showClaimDialogStatus(Status.ERROR.ordinal, getString(R.string.cant_withdraw_you_have_running_orders))
                        }
                        else -> {}
                    }
                }
            }
        }
    }

    private fun showClaimDialogStatus(type: Int, errorString: String) {
        navigateSafe(
            StcWithDrawFragmentDirections.actionStcWithDrawFragmentToClaimSuccessDialog(
                type,
                withDrawViewModel.withDrawStcUiState.walletValue.toString(),
                withDrawViewModel.withDrawStcUiState.transactionValue.toFloat(),
                errorString
            )
        )
    }
}
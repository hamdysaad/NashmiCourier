package base.shgardi.basestructure.wallet

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.databinding.ObservableField
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.utils.navigateSafe
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletActivity
import dagger.hilt.android.AndroidEntryPoint

open class WalletFragment<T : ViewDataBinding> : BackToolbarFragment<T>() {

    protected val walletViewModel: WalletViewModel by viewModels()
    protected val moneyTransferViewModel: MoneyTransferViewModel by viewModels()
    var walletAmountObservable = ObservableField<String?>()
    private var chargeWalletResult: ActivityResultLauncher<Intent>? = null
    var walletAmount: Float? = 0f

    override val title: String
        get() = getString(R.string.wallet)

    override val layoutRes: Int
        get() = R.layout.user_fragment_wallet


    override fun initUI(savedInstanceState: Bundle?) {

        walletViewModel.updateWalletValue()
        moneyTransferViewModel.getMoneyTransferConfig()
        chargeWalletResult =
            registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { walletViewModel.updateWalletValue() }

        lifecycleScope.launchWhenResumed {
            walletViewModel.amountFlowState.collect {
                when (it.status) {
                    Status.ERROR -> {
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                    }
                    Status.SUCCESS -> {
                        walletAmount = it.data?.toFloat()
                        walletAmountObservable.set(it.data)
                    }
                    else -> {}
                }
            }
        }
    }

    fun openChargeWalletActivity() {
        ChargeWalletActivity.startActivityForResult(requireContext(), chargeWalletResult)
    }

    open fun openTransactionsFragment() {
        findNavController().navigate(R.id.wallet_transactions_navigation)
    }

    fun openMoneyTransferFragment() {
        val moneyTransferConfig =
            moneyTransferViewModel.getTransferMoneyConfigFlowState.value.data?.userToUserConfig
        moneyTransferConfig?.walletAmount = walletAmount ?: 0F
        val action = UserWalletFragmentDirections.actionUserWalletFragmentToMoneyTransferFragment(
            moneyTransferConfig
        )
        navigateSafe(action)
    }

}
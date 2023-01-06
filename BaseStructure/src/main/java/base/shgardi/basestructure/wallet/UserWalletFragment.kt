package base.shgardi.basestructure.wallet

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.databinding.Observable
import androidx.lifecycle.lifecycleScope
import base.shgardi.basestructure.R
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.databinding.UserFragmentWalletBinding
import base.shgardi.basestructure.utils.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserWalletFragment : WalletFragment<UserFragmentWalletBinding>() {

    override val title: String
        get() = getString(R.string.wallet)


    override val layoutRes: Int
        get() = R.layout.user_fragment_wallet

    override fun initUI(savedInstanceState: Bundle?) {
        super.initUI(savedInstanceState)
        walletViewModel.getWalletFirstState()

        walletAmountObservable.addOnPropertyChangedCallback(object :
            Observable.OnPropertyChangedCallback() {
            override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
                binding.walletAmountProgress.visibility = View.GONE
                binding.tvWalletAmount.text =
                    walletAmountObservable.get().plus(" ").plus(getText(R.string.sar))
            }
        })

        setUpActions()
        observeOnData()
    }

    private fun setUpActions() {
        binding.userChargeWalletContainer.setOnClickListener {
            openChargeWalletActivity()
        }

        binding.tvTransactions.setOnClickListener {
            openTransactionsFragment()
        }

        binding.chargeWalletCodeContainer.setOnClickListener {
            navigateSafe(UserWalletFragmentDirections.actionUserWalletFragmentToWalletChargeWithCodeFragment())
        }

        binding.swichWalletFirst.setOnClickListener {
            walletViewModel.changeWalletFistState(binding.swichWalletFirst.isChecked)
        }

        binding.userMoneyTransferContainer.setOnClickListener {
            if (walletAmount ?: 0f > 0)
                openMoneyTransferFragment()
            else
                showWarningMsgDialog(getString(R.string.balance_not_enough))
        }

    }

    private fun observeOnData() {

        lifecycleScope.launchWhenResumed {
            walletViewModel.getWalletFirstStateFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        binding.swichWalletFirst.isChecked = it.data ?: false
                        binding.swichWalletFirst.visibility = View.VISIBLE
                    }
                    else -> {}
                }
            }
        }

        lifecycleScope.launchWhenResumed {
            moneyTransferViewModel.getTransferMoneyConfigFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        //  hideDialogLoading()
                        binding.userMoneyTransferContainer.isVisible =
                                it.data?.userToUserConfig?.transferToUser ?: false
                    }
                    Status.ERROR -> {
                        //  hideDialogLoading()
                    }
                    else -> {}
                }
            }
        }
    }

}
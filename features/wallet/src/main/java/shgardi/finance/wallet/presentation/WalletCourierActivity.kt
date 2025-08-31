package shgardi.finance.wallet.presentation

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import base.coreresource.BaseColors
import base.coreresource.BaseDrawables
import base.coreresource.BaseStrings
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.presentation.utils.setupStatusBar
import com.shgardi.basecore.utils.to2DigitString
import com.shgardi.chargewallet.presentation.ChargeWalletActivity
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import shgardi.finance.savedcards.presentation.SavedCardActivity
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.ActivityWalletModuleBinding
import shgardi.finance.wallet.presentation.dialogs.ChargeWalletSuccessDialog
import shgardi.finance.wallet.presentation.dialogs.WithDrawAvailableServicesDialog
import shgardi.finance.wallet.presentation.dialogs.WithDrawServiceNotAvailableDialog
import shgardi.finance.wallet.presentation.view_model.WalletViewModel
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType
import shgardi.finance.wallet.presentation.withdraw.bankaccount.WithDrawActivity
import shgardi.finance.wallet_transactions.presentation.WalletTransactionActivity
import shgardi.lib.wallet.WalletLibraryViewModel

@AndroidEntryPoint
class WalletCourierActivity : BaseActivity<ActivityWalletModuleBinding>(), WalletListeners {
    private val walletViewModel: WalletLibraryViewModel by viewModels()
    private val withDrawViewModel: WalletViewModel by viewModels()
    private var chargeWalletResult: ActivityResultLauncher<Intent>? = null

    override val layoutRes: Int
        get() = R.layout.activity_wallet_module

    override fun initUI(savedInstanceState: Bundle?) {
        binding.event = this
        walletViewModel.fetchWalletValue()
        chargeWalletResult =
                registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
                    if (it.resultCode == RESULT_OK) {
                        val chargedAmount = it.data?.getFloatExtra("wallet_value", 0f)
                        val walletValue =
                                chargedAmount?.plus(binding.tvWalletAmount.text.toString().toFloat())
                        binding.tvWalletAmount.text =
                                walletValue?.toDouble()?.to2DigitString().toString()
                    }
                }

        observeApiCall()
        observeUiState()
        setupToolbar()

    }

    private fun showBottomDialogWithdraw() {
        withDrawViewModel.getAvailableClaims()
    }

    override fun onStart() {
        super.onStart()
        setupStatusBar(BaseColors.shgardi_status_bar_color, this)
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            navigationIcon =
                    ResourcesCompat.getDrawable(resources, BaseDrawables.arrow_donate_back, null)
            setNavigationIconTint(
                    ResourcesCompat.getColor(
                            resources,
                        BaseColors.black,
                            null
                    )
            )
            setNavigationOnClickListener {
                finish()
            }
        }
    }

    private fun observeApiCall() {
        lifecycleScope.launchWhenResumed {
            walletViewModel.amountFlowState.collect {
                when (it.status) {
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(it.message ?: getString(BaseStrings.anErrorOccured))
                        binding.walletAmountProgress.visibility = View.GONE
                    }

                    Status.SUCCESS -> {
                        hideDialogLoading()
                        binding.walletAmountProgress.visibility = View.GONE
                        binding.tvWalletAmount.text =
                                it.data?.toDouble()?.to2DigitString().toString()
                    }

                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                withDrawViewModel.errorUiState().collectLatest {
                    showErrorMsgDialog(it.errorMessage ?: getString(BaseStrings.anErrorOccured))
                    hideDialogLoading()
                }
            }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                withDrawViewModel.loadingState().collectLatest {
                    if (it)
                        showDialogLoading()
                    else
                        hideDialogLoading()
                }
            }
        }

        lifecycleScope.launch {
            withDrawViewModel.state().collect {
                hideDialogLoading()
                if (it.openConfirmTransaction) {
                    openWithdrawActivity(it.list!![0])
                } else {
                    openWithDrawAvailableServicesDialog(it.list!!)
                }
            }
        }
    }

    private fun openWithdrawActivity(userSelectedClaimType: ClaimResponse) {
        val intent = Intent(this, WithDrawActivity::class.java).apply {
            putExtra("walletValue", binding.tvWalletAmount.text.toString().toDouble())
            putExtra("ClaimResponse", userSelectedClaimType)
            val destination = if (userSelectedClaimType.claimType == ClaimType.STCPay.value) {
                "StcFragment"
            } else {
                "accounts"
            }
            putExtra("destination", destination)
        }
        startActivity(intent)
    }

    private fun openWithDrawAvailableServicesDialog(list: List<ClaimResponse>) {
        WithDrawAvailableServicesDialog.showDialog(
                supportFragmentManager,
                list, binding.tvWalletAmount.text.toString().toDouble()
        )
    }

    private fun showNotAvailableDialog() {
        WithDrawServiceNotAvailableDialog().showDialog(this)
    }

    override fun openWithDraw() {
        if (binding.tvWalletAmount.text.isNotEmpty() && binding.tvWalletAmount.text.toString().toFloat() > 0f)
            showBottomDialogWithdraw()
        else
            showErrorMsgDialog(getString(R.string.cant_withdraw))
    }

    override fun openWalletTransactions() {
        startActivity(Intent(this, WalletTransactionActivity::class.java))
    }

    override fun openSavedCards() {
        startActivity(Intent(this, SavedCardActivity::class.java))
    }


    override fun chargeWalletWithOnLinePayment() {
        ChargeWalletActivity.startActivityForResult(
                this,
                chargeWalletResult,
                UserType.DRIVER.typeId,
        )
    }
}
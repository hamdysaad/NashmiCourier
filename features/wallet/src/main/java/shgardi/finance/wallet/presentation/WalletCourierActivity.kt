package shgardi.finance.wallet.presentation

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import com.shgardi.basecore.data.UserType
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.presentation.utils.setupStatusBar
import com.shgardi.basecore.utils.to2DigitString
import com.shgardi.chargewallet.presentation.ChargeWalletActivity
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import shgardi.finance.savedcards.presentation.SavedCardActivity
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.ActivityWalletModuleBinding
import shgardi.finance.wallet.presentation.dialogs.ChargeWalletSuccessDialog
import shgardi.finance.wallet.presentation.dialogs.WithDrawAvailableServicesDialog
import shgardi.finance.wallet.presentation.dialogs.WithDrawServiceNotAvailableDialog
import shgardi.finance.wallet.presentation.view_model.WalletViewModel
import shgardi.finance.wallet.presentation.withdraw.bankaccount.ClaimType
import shgardi.finance.wallet_transactions.presentation.WalletTransactionActivity
import shgardi.lib.wallet.WalletLibraryViewModel

@AndroidEntryPoint
class WalletCourierActivity : BaseActivity<ActivityWalletModuleBinding>(), WalletListeners {
    private val walletViewModel: WalletLibraryViewModel by viewModels()
    private val withDrawViewModel: WalletViewModel by viewModels()
    private var chargeWalletResult: ActivityResultLauncher<Intent>? = null

    private var availableServicesDialog: WithDrawAvailableServicesDialog? = null
    private var ncb: ClaimResponse? = null
    private var stc: ClaimResponse? = null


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
//                    ChargeWalletSuccessDialog().showDialog(this, chargedAmount) {
//                        binding.tvWalletAmount.text =
//                            walletValue?.toDouble()?.to2DigitString().toString()
//                    }
                }
            }

        observeApiCall()
        setupToolbar()

    }

    private fun showBottomDialogWithdraw() {
//        availableServicesDialog = WithDrawAvailableServicesDialog(this)
//        if (availableServicesDialog?.dialog?.isShowing == true) return
        withDrawViewModel.getAvailableClaims()
    }

    override fun onStart() {
        super.onStart()
        setupStatusBar(R.color.shgardi_status_bar_color, this)
    }

    private fun setupToolbar() {
        binding.toolbar.apply {
            navigationIcon =
                ResourcesCompat.getDrawable(resources, R.drawable.arrow_donate_back, null)
            setNavigationIconTint(
                ResourcesCompat.getColor(
                    resources,
                    R.color.black,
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
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                        binding.walletAmountProgress.visibility = View.GONE
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        binding.walletAmountProgress.visibility = View.GONE
                        binding.tvWalletAmount.text = it.data?.toDouble()?.to2DigitString().toString()
                    }
                    Status.LOADING-> showDialogLoading()
                    else -> {}
                }
            }
        }
        lifecycleScope.launchWhenResumed {
            withDrawViewModel.availableClaimsResponse.collect {
                when (it.status) {
                    Status.LOADING -> {
                        showDialogLoading()
                    }
                    Status.ERROR -> {
                        showErrorMsgDialog(it.message ?: getString(R.string.anErrorOccured))
                        hideDialogLoading()
                    }
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        if (it.data?.response == null) {
                            showNotAvailableDialog()
                            return@collect
                        }
                        ncb = it.data?.response?.firstOrNull { it.claimType == ClaimType.NCBBank.value }
                        stc = it.data?.response?.firstOrNull {  it.claimType == ClaimType. STCPay.value }
                        if (stc?.isAvailable == false && ncb?.isAvailable == false) {
                            showNotAvailableDialog()
                            return@collect
                        }
                      //  availableServicesDialog?.showDialog(ncb, stc,binding.tvWalletAmount.text.toString().toDouble())
                        WithDrawAvailableServicesDialog.showDialog(supportFragmentManager,
                            it.data?.response!!, binding.tvWalletAmount.text.toString().toDouble()
                        )

                    }
                    else -> {}
                }
            }
        }
    }

    private fun showNotAvailableDialog() {
        WithDrawServiceNotAvailableDialog().showDialog(this)
    }

    override fun openWithDraw() {
        if (binding.tvWalletAmount.text.toString().toFloat() > 0f)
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
        ChargeWalletActivity.startActivityForResult(this,chargeWalletResult, UserType.DRIVER.typeId,)
    }
}
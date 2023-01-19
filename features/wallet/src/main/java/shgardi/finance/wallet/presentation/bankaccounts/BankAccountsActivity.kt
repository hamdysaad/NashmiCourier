package shgardi.finance.wallet.presentation.bankaccounts

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import androidx.paging.PagingData
import com.shgardi.basecore.presentation.bases.BaseActivity
import com.shgardi.basecore.presentation.bases.toolbar.BackToolbarActivity
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import shgardi.finance.BANK_ACCOUNTS
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.ActivityBankAccountsBinding
import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.presentation.listeners.BankAccountsListeners
import shgardi.finance.wallet.presentation.withdraw.bankaccount.BankingAccountsPagedAdapter

@AndroidEntryPoint
class BankAccountsActivity : BackToolbarActivity<ActivityBankAccountsBinding>(),
    BankAccountsListeners {
    private val bankAccountViewModel by viewModels<BankAccountViewModel>()
    private lateinit var bankAccountsAdapter: BankingAccountsPagedAdapter


    override val titleBold: Boolean
        get() = true

    override fun onStartIconClick() {
        finish()
    }

    private fun observeGetBankAccounts() {
        bankAccountsAdapter.addLoadStateListener { loadState ->
            if (loadState.refresh is LoadState.Loading) {
                binding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
            } else {
                binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
            }
            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && bankAccountsAdapter.itemCount < 1
            ) {
                // getting the error
                val error = when {
                    loadState.prepend is LoadState.Error -> loadState.prepend as LoadState.Error
                    loadState.append is LoadState.Error -> loadState.append as LoadState.Error
                    loadState.refresh is LoadState.Error -> loadState.refresh as LoadState.Error
                    else -> null
                }

                error?.let {
                    if (it.error.message != null)
                        if (it.error.message?.isNotEmpty() == true)
                            Toast.makeText(this, it.error.message, Toast.LENGTH_LONG)
                                .show()
                }
            }
        }
        lifecycleScope.launchWhenStarted {
            bankAccountViewModel.bankAccountsFlowState.collect {
                bankAccountsAdapter.submitData(it)
                binding.rvBankAccounts.adapter = bankAccountsAdapter
            }
        }

    }

    private fun observeActionBankAccount() {
        lifecycleScope.launchWhenResumed {
            bankAccountViewModel.actionBankAccountsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showSuccessMsgDialog(it.message)
                        bankAccountsAdapter.submitData(PagingData.empty()) // reset values to load new data
                        bankAccountsAdapter.refresh()
                        bankAccountViewModel.getBankAccountsList(BANK_ACCOUNTS, lifecycleScope)
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorMsgDialog(
                            it.message ?: getString(R.string.anErrorOccured)
                        )
                    }

                    Status.LOADING -> showDialogLoading()
                    else -> {}
                }
            }
        }

    }

    override val layoutRes: Int
        get() = R.layout.activity_bank_accounts

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListeners = this
        bankAccountsAdapter = BankingAccountsPagedAdapter(this)
        bankAccountViewModel.getBankAccountsList(BANK_ACCOUNTS, lifecycleScope)
        observeGetBankAccounts()
        observeActionBankAccount()
        toolBarTitle = getString(R.string.bank_account)

    }


    override fun addNewBankAccount() {
        CreateBankAccountActivity.startActivityForResult(
            this,
            resultLauncher
        )
    }

    override fun setBankAccountPrimary(
        primaryBankItem: BankAccountModel
    ) {
        bankAccountViewModel.setPrimaryBankAccount(primaryBankItem.id)
    }

    override fun deleteBankAccount(bankId: String) {
        DeleteBankAccountDialog().showDialog(
            this,
            object : DeleteBankAccountDialog.DeleteBankAccountDialogListener {
                override fun onDialogConfirmed() {
                    bankAccountViewModel.deleteBankAccount(bankId)
                }
            })
    }

    private val resultLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                bankAccountViewModel.viewModelScope.launch {
                    bankAccountsAdapter.refresh() // reset values to load new data
                    bankAccountsAdapter.submitData(PagingData.empty()) // reset values to load new data
                    bankAccountViewModel.getBankAccountsList(
                        BANK_ACCOUNTS,
                        lifecycleScope
                    )
                }
            }
        }

}

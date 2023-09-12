package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.paging.PagingData
import com.shgardi.basecore.presentation.bases.NavigationBaseFragment
import com.shgardi.basecore.presentation.extensions.showErrorMsgDialog
import com.shgardi.basecore.presentation.extensions.showSuccessMsgDialog
import com.shgardi.network.Status
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import shgardi.finance.wallet.SELECT_BANK_ACCOUNT_WITH_DRAW
import shgardi.finance.wallet.R
import shgardi.finance.wallet.data.dto.ClaimResponse
import shgardi.finance.wallet.databinding.WithdrawFragmentSelectAccountBinding
import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.presentation.bankaccounts.BankAccountViewModel
import shgardi.finance.wallet.presentation.bankaccounts.CreateBankAccountActivity

@AndroidEntryPoint
class WithDrawSelectAccountsFragment :
    NavigationBaseFragment<WithdrawFragmentSelectAccountBinding>(),
    SelectBankAccountListeners {

    private lateinit var bankAccountsAdapter: BankingAccountsPagedAdapter
    private val bankAccountViewModel by viewModels<BankAccountViewModel>()
    private lateinit var primaryBankItem: BankAccountModel

    private fun observeGetBankAccounts() {

        bankAccountsAdapter.addLoadStateListener { loadState ->
            if (loadState.refresh is LoadState.Loading && !isDetached) {
                binding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
            } else {
                binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
                if (bankAccountsAdapter.itemCount == 1 && bankAccountsAdapter.snapshot().items[0].getId()
                        .isEmpty()
                ) {
                    binding.btnAddAccount.visibility = View.VISIBLE
                    binding.btnNext.visibility = View.GONE
                } else {
                    binding.btnAddAccount.visibility = View.GONE
                    binding.btnNext.visibility = View.VISIBLE
                }
            }
            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && (bankAccountsAdapter.itemCount
                    ?: 0) < 1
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
                            Toast.makeText(requireContext(), it.error.message, Toast.LENGTH_LONG)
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
        viewLifecycleOwner.lifecycleScope.launchWhenResumed {
            bankAccountViewModel.actionBankAccountsFlowState.collect {
                when (it.status) {
                    Status.SUCCESS -> {
                        hideDialogLoading()
                        showSuccessMsgDialog(it.message)
                        bankAccountsAdapter.submitData(PagingData.empty()) // reset values to load new data
                        bankAccountsAdapter.refresh() // reset values to load new data
                        bankAccountViewModel.getBankAccountsList(
                            SELECT_BANK_ACCOUNT_WITH_DRAW,
                            viewLifecycleOwner.lifecycleScope
                        )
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
        get() = R.layout.withdraw_fragment_select_account

    override fun setUpBindings() {
        binding.eventListeners = this
        bankAccountsAdapter = BankingAccountsPagedAdapter(this)
        bankAccountViewModel.getBankAccountsList(
            SELECT_BANK_ACCOUNT_WITH_DRAW,
            viewLifecycleOwner.lifecycleScope
        )
        observeGetBankAccounts()
        observeActionBankAccount()
    }


    override fun observePrimary(
        primaryBankItem: BankAccountModel,
        selectedPosition: Int
    ) {
        this.primaryBankItem = primaryBankItem
        bankAccountsAdapter.lastPosition = selectedPosition
    }

    override fun openWithDraw() {
        val intent = requireActivity().intent
        val walletValue = intent?.getDoubleExtra("walletValue", 0.0) ?: 0.0

        val claimResponse : ClaimResponse? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra("ClaimResponse",ClaimResponse::class.java)
        } else {
            intent?.getParcelableExtra("ClaimResponse") as ClaimResponse?
        }

        if (this::primaryBankItem.isInitialized && primaryBankItem.isPrimary) {
            findNavController().navigate(
                WithDrawSelectAccountsFragmentDirections.actionSelectedAccountFragmentToConfirmTransactionFragment(
                    walletValue.toString(), claimResponse , primaryBankItem
                )
            )
        }
    }


    override fun getFragmentArguments() {
        val intent = (requireActivity() as WithDrawActivity).intent
        val walletValue = intent?.getDoubleExtra("walletValue", 0.0) ?: 0.0
        val minTransaction = intent?.getDoubleExtra("minTransaction", 0.0) ?: 0.0


//        stcViewModel.withDrawStcUiState.setupUiState(
//            commission = intent?.getDoubleExtra("finalCommission", 0.0) ?: 0.0,
//            walletValue = intent?.getDoubleExtra("walletValue", 0.0) ?: 0.0,
//            minTransaction = intent?.getDoubleExtra("minTransaction", 0.0) ?: 0.0,
//            maxTransaction = intent?.getDoubleExtra("maxTransaction", 0.0) ?: 0.0,
//        )
//        binding.uiState = stcViewModel.withDrawStcUiState

    }


    override fun setBankAccountPrimary(
        primaryBankItem: SelectBankAccountUiState,
        selectedPosition: Int
    ) {
        lifecycleScope.launchWhenResumed {
            val data = bankAccountsAdapter.snapshot().items as MutableList
            // update last selected item
            if (bankAccountsAdapter.lastPosition != -1) {
                val lastSelectedItem =
                    bankAccountsAdapter.snapshot()[bankAccountsAdapter.lastPosition]
                lastSelectedItem?.state()?.isPrimary = false
                data[bankAccountsAdapter.lastPosition] = lastSelectedItem!!
            }
            data[selectedPosition] = primaryBankItem
            bankAccountsAdapter.submitData(PagingData.empty())
            bankAccountsAdapter.refresh()
            bankAccountsAdapter.submitData(PagingData.from(data))
        }
    }

    override fun addNewBankAccount() {
        CreateBankAccountActivity.startActivityForResult(
            this.requireActivity(),
            resultLauncher
        )
    }

    private val resultLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                // There are no request codes
                bankAccountViewModel.viewModelScope.launch {
                    bankAccountsAdapter.refresh() // reset values to load new data
                    bankAccountsAdapter.submitData(PagingData.empty()) // reset values to load new data
                    bankAccountViewModel.getBankAccountsList(
                        SELECT_BANK_ACCOUNT_WITH_DRAW,
                        viewLifecycleOwner.lifecycleScope
                    )
                }
            }
        }

}

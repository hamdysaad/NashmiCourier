package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.paging.PagingData
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentBankAccountsBinding
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.adapters.BankingAccountsPagedAdapter
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankAccountsListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.SelectBankAccountUiState
import com.mnasat.nashmi.courier.presentation.utiles.BANK_ACCOUNTS
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import com.mnasat.nashmi.courier.presentation.utiles.showErrorToast
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class BankAccountsFragment : BackToolbarFragment<FragmentBankAccountsBinding>(),
    BankAccountsListeners {
    private val bankAccountViewModel by viewModel<BankAccountViewModel>()
    private lateinit var bankAccountsAdapter: BankingAccountsPagedAdapter


    private fun observeGetBankAccounts() {
        bankAccountsAdapter.addLoadStateListener { loadState ->
            if (loadState.refresh is LoadState.Loading && !isDetached) {
                binding.contentLoading.shimmerFrameLayout.visibility = View.VISIBLE
            } else {
                binding.contentLoading.shimmerFrameLayout.visibility = View.GONE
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
                            BANK_ACCOUNTS,
                            viewLifecycleOwner.lifecycleScope
                        )
                    }
                    Status.ERROR -> {
                        hideDialogLoading()
                        showErrorToast(
                            requireActivity(),
                            it.message ?: getString(R.string.anErrorOccured),
                            Toast.LENGTH_LONG
                        )
                    }

                    Status.LOADING -> showDialogLoading()
                }
            }
        }

    }

    override val layoutRes: Int
        get() = R.layout.fragment_bank_accounts

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListeners = this
        binding.root.layoutDirection = setAppViewDirection()
        bankAccountsAdapter = BankingAccountsPagedAdapter(this)
        bankAccountViewModel.getBankAccountsList(BANK_ACCOUNTS, viewLifecycleOwner.lifecycleScope)
        observeGetBankAccounts()
        observeActionBankAccount()
    }

    override fun addNewBankAccount() {
        CreateBankAccountActivity.startActivityForResult(
            this.requireActivity(),
            resultLauncher
        )
    }

    override fun setBankAccountPrimary(
        primaryBankItem: BankAccountModel
    ) {
        bankAccountViewModel.setPrimaryBankAccount(primaryBankItem.id)
    }

    override fun deleteBankAccount(bankId: String) {
        activity?.let {
            DeleteBankAccountDialog().showDialog(
                it,
                object : DeleteBankAccountDialog.DeleteBankAccountDialogListener {
                    override fun onDialogConfirmed() {
                        bankAccountViewModel.deleteBankAccount(bankId)
                    }
                })
        }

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
                        viewLifecycleOwner.lifecycleScope
                    )
                }
            }
        }
    override val title: String
        get() = getString(R.string.bank_account)
//    override val startIcon: Int
//        get() = R.drawable.arrow_donate_back

    override fun onStartIconClick() {
        findNavController().popBackStack()
    }

}

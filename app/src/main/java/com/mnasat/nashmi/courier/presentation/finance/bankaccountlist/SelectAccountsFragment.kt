package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.paging.PagingData
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.wallet.CourierWalletFragmentDirections
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.FragmentSelectAccountBinding
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.BankAccountViewModel
import com.mnasat.nashmi.courier.presentation.addbankaccount.CreateBankAccountActivity
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.adapters.BankingAccountsPagedAdapter
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.SelectBankAccountListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.SelectBankAccountUiState
import com.mnasat.nashmi.courier.presentation.utiles.SELECT_BANK_ACCOUNT_WITH_DRAW
import com.mnasat.nashmi.courier.presentation.utiles.setAppViewDirection
import com.mnasat.nashmi.courier.presentation.utiles.showErrorToast
import com.mnasat.nashmi.courier.presentation.wallet.WalletActivity
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel


class SelectAccountsFragment : BackToolbarFragment<FragmentSelectAccountBinding>(),
    SelectBankAccountListeners {

    private lateinit var bankAccountsAdapter: BankingAccountsPagedAdapter
    private val bankAccountViewModel by viewModel<BankAccountViewModel>()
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
        get() = R.layout.fragment_select_account

    override fun initUI(savedInstanceState: Bundle?) {
        binding.eventListeners = this
        binding.root.layoutDirection = setAppViewDirection()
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
        if (this::primaryBankItem.isInitialized && primaryBankItem.isPrimary) {
            (activity as WalletActivity)
                .navController.navigate(
                    SelectAccountsFragmentDirections.actionSelectedAccountFragmentToConfirmTransactionFragment(primaryBankItem)
                )
        }
    }

    override fun setBankAccountPrimary(
        primaryBankItem: SelectBankAccountUiState,
        selectedPosition: Int
    ) {
        lifecycleScope.launchWhenResumed {
            val data = bankAccountsAdapter.snapshot().items as MutableList
            // update last selected item
            val lastSelectedItem =
                bankAccountsAdapter.snapshot()[bankAccountsAdapter.lastPosition]
            lastSelectedItem?.state()?.isPrimary = false
            data[bankAccountsAdapter.lastPosition] = lastSelectedItem!!

            data[selectedPosition] = primaryBankItem
            bankAccountsAdapter.submitData(PagingData.empty())
            bankAccountsAdapter.submitData(PagingData.from(data))
            bankAccountsAdapter.refresh()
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

    override val title: String
        get() = getString(R.string.balance_transfer)


    override fun onStartIconClick() {
        findNavController().popBackStack()
    }
}

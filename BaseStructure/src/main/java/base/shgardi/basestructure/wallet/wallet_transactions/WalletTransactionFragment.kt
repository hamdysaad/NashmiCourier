package base.shgardi.basestructure.wallet.wallet_transactions

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.toolbar.BackToolbarFragment
import base.shgardi.basestructure.databinding.FragmentWalletTransactionsBinding
import base.shgardi.basestructure.wallet.wallet_transactions.adapters.WalletTransactionAdapter
import base.shgardi.basestructure.wallet.wallet_transactions.listeners.WalletTransactionsListeners
import base.shgardi.basestructure.wallet.wallet_transactions.ui_state.TransactionUiState
import base.shgardi.basestructure.wallet.wallet_transactions.viewModel.WalletTransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WalletTransactionFragment : BackToolbarFragment<FragmentWalletTransactionsBinding>(),
    WalletTransactionsListeners {
    private val userWalletViewModel by viewModels<WalletTransactionViewModel>()
    private val allTransactionAdapter = WalletTransactionAdapter(this)

    private val TAG = "WalletTransactionFragme"
    override fun initUI(savedInstanceState: Bundle?) {
        userWalletViewModel.getTransactionHistory(viewLifecycleOwner.lifecycleScope)
        observables()
    }

    private fun observables() {
        allTransactionAdapter.addLoadStateListener { loadState ->
            if (loadState.refresh is LoadState.Loading && !isDetached) {
                binding.tvEmptyTransaction.visibility = View.GONE
                binding.transactionHistoryLoadingLayout.shimmerFrameLayout.visibility = View.VISIBLE
            } else {
                if (allTransactionAdapter.itemCount == 0)
                    binding.tvEmptyTransaction.visibility = View.VISIBLE
                binding.transactionHistoryLoadingLayout.shimmerFrameLayout.visibility =
                    View.GONE
            }
            if (loadState.source.refresh is LoadState.NotLoading &&
                loadState.append.endOfPaginationReached && (allTransactionAdapter.itemCount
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
                            Toast.makeText(
                                requireContext(),
                                it.error.message,
                                Toast.LENGTH_LONG
                            )
                                .show()
                }
            }
        }

        lifecycleScope.launchWhenResumed {
            userWalletViewModel.transactionsFlowState.collect {
                // displayAllTransactionHistory
                allTransactionAdapter.submitData(it)
                binding.rcTransactions.adapter = allTransactionAdapter
            }
        }
    }

    override val title: String
        get() = getString(R.string.transactions)


    override val layoutRes: Int
        get() = R.layout.fragment_wallet_transactions

    override fun openWalletTransactionDetails(transactionUiState: TransactionUiState) {
        findNavController().navigate(
            WalletTransactionFragmentDirections.actionWalletTransactionFragmentToWalletTransactionDetailsFragment(
                transactionUiState
            )
        )
    }

}
package base.shgardi.basestructure.wallet.wallet_transactions.viewModel

import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.map
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem
import base.shgardi.basestructure.domain.finance.wallet.use_case.GetWalletTransactionsUseCase
import base.shgardi.basestructure.wallet.wallet_transactions.ui_state.TransactionUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
open class WalletTransactionViewModel @Inject constructor(
    private val getWalletTransactionsUseCase: GetWalletTransactionsUseCase
) : ViewModel() {
    val transactionsFlowState = MutableStateFlow<PagingData<TransactionUiState>>(
        PagingData.empty()
    )
    private val TAG = "WalletTransactionViewMo"


     fun getTransactionHistory(scope: LifecycleCoroutineScope) {
        getWalletTransactionsUseCase.invoke(Dispatchers.IO,scope).onEach {
            transactionsFlowState.emit(mapTransactionsToUiState(it))
        }.launchIn(viewModelScope)
    }

    private fun mapTransactionsToUiState(pagingData: PagingData<TransactionItem>) =
        pagingData.map {
            TransactionUiState(it)
        }
}
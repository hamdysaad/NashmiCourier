package base.shgardi.basestructure.wallet.wallet_transactions.listeners

import base.shgardi.basestructure.wallet.wallet_transactions.ui_state.TransactionUiState

interface WalletTransactionsListeners {
    fun openWalletTransactionDetails(transactionUiState: TransactionUiState)
}
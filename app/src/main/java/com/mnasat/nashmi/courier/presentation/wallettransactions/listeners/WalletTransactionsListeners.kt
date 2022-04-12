package com.mnasat.nashmi.courier.presentation.wallettransactions.listeners

import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.ItemTransactionHistory


interface WalletTransactionsListeners {
    fun openTransactionDetails(itemTransactionHistory: ItemTransactionHistory)
}
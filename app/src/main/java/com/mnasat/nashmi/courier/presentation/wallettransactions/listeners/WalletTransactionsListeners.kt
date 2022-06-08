package com.mnasat.nashmi.courier.presentation.wallettransactions.listeners

import com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state.CourierItemTransactionHistory


interface WalletTransactionsListeners {
    fun openTransactionDetails(courierItemTransactionHistory: CourierItemTransactionHistory)
}
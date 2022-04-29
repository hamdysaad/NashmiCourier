package com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners

interface WalletTransactionsUiStateItem {
    fun getLayoutRes(): Int
    fun bind(item: View?, position: Int, context: Context, walletTransactionsListeners: WalletTransactionsListeners)
    fun getId(): String
}
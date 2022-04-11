package com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemTransactionHistoryDayBinding
import com.mnasat.nashmi.courier.presentation.models.TransactionDayItem
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners

class ItemTransactionHistoryDay(private val transactionDayItem: TransactionDayItem) : WalletTransactionsUiStateItem {
    override fun getLayoutRes(): Int {
        return R.layout.item_transaction_history_day
    }

    override fun bind(item: View?, position: Int, context: Context, walletTransactionsListeners: WalletTransactionsListeners) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemTransactionHistoryDayBinding>(item)
        binding?.itemUiState = this
    }

    override fun getId(): String = transactionDayItem.dayName
    fun getDayDate(): String = transactionDayItem.dayDate
}
package com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemTransactionHistoryMonthBinding
import com.mnasat.nashmi.courier.presentation.models.TransactionMonthItem
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners

class ItemTransactionHistoryMonth(private val transactionMonthItem: TransactionMonthItem) : WalletTransactionsUiStateItem {
    override fun getLayoutRes(): Int {
        return R.layout.item_transaction_history_month
    }

    override fun bind(item: View?, position: Int, context: Context, walletTransactionsListeners: WalletTransactionsListeners) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemTransactionHistoryMonthBinding>(item)
        binding?.itemUiState = this
    }

    override fun getId(): String = transactionMonthItem.monthName
    fun getYearName(): String = transactionMonthItem.yearName
}
package com.mnasat.nashmi.courier.presentation.wallettransactions.ui_state

import android.content.Context
import android.os.Parcelable
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.CourierItemTransactionHistoryBinding
import com.mnasat.nashmi.courier.presentation.models.TransactionItem
import com.mnasat.nashmi.courier.presentation.models.TransactionType
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils.toLocalTime
import com.mnasat.nashmi.courier.presentation.wallettransactions.listeners.WalletTransactionsListeners

import kotlinx.android.parcel.Parcelize

@Parcelize
class CourierItemTransactionHistory(val transactionItem: TransactionItem) : WalletTransactionsUiStateItem, Parcelable {
    override fun getLayoutRes(): Int {
        return R.layout.courier_item_transaction_history
    }

    override fun bind(item: View?, position: Int, context: Context, walletTransactionsListeners: WalletTransactionsListeners) {
        item ?: return
        val binding = DataBindingUtil.bind<CourierItemTransactionHistoryBinding>(item)
        binding?.itemUiState = this
        binding?.eventListener = walletTransactionsListeners
        binding?.ivIconTransactionHistoryItem?.setImageResource(getTransactionTypeIcon())
    }

    override fun getId(): String = transactionItem.paymentId
     fun getTransactionTypeIcon(): Int =
            when (transactionItem.transactionTypeId) {
                TransactionType.CREATE_ACCOUNT ->
                    R.drawable.icon_ionic_wallet
                TransactionType.DEPOSIT ->
                    R.drawable.icon_awesome_sign_out_alt_1
                TransactionType.WITHDRAW ->
                    R.drawable.icon_awesome_sign_out_alt
                else -> R.drawable.icon_ionic_wallet
            }

    fun getTransactionDesc(): String = transactionItem.description
    fun getTransactionTime(): String = transactionItem.createdAt.toLocalTime()
    fun getTransactionType(): String = transactionItem.transactionType
    fun getTransactionAmount(context: Context): String = transactionItem.amount.toString().plus(" ").plus(context.getString(R.string.currency_unit))
    fun getTransactionNumberId(context: Context): String = context.getString(R.string.transaction_id).plus(" ").plus(transactionItem.transactionNumber.toString())

}
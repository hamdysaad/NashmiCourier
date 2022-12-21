package base.shgardi.basestructure.wallet.wallet_transactions.ui_state

import android.content.Context
import android.os.Parcelable
import base.shgardi.basestructure.R
import base.shgardi.basestructure.base.utiles.DateUtils.convertDateWithDayName
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionItem
import base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory.TransactionType
import kotlinx.parcelize.Parcelize

@Parcelize
class TransactionUiState(val transactionItem: TransactionItem) : Parcelable {

    fun getId(): String = transactionItem.paymentId

    fun getTransactionTypeIcon(): Int =
        when (transactionItem.transactionTypeId) {
            TransactionType.CREATE_ACCOUNT ->
                R.drawable.icon_ionic_wallet
            TransactionType.DEPOSIT ->
                R.drawable.icon_awesome_sign_out_alt
            TransactionType.WITHDRAW ->
                R.drawable.icon_awesome_sign_out_alt_1
            else -> R.drawable.icon_ionic_wallet
        }

    fun getTransactionTime(): String =
        convertDateWithDayName(transactionItem.createdAt)

    fun getTransactionAmount(context: Context): String {
        return if (transactionItem.amount > 0)
            "+".plus(
                transactionItem.amount.toString()
            ).plus(" ").plus(context.getString(R.string.currency_unit))
        else
            transactionItem.amount.toString().plus(" ")
                .plus(context.getString(R.string.currency_unit))
    }

    fun transactionAmountColor() =
        if (transactionItem.amount > 0) R.color.green else R.color.red

    fun getTransactionDesc(): String = transactionItem.description
    fun getTransactionType(): String = transactionItem.transactionType
    fun getTransactionNumberId(context: Context): String = context.getString(R.string.transaction_id).plus(" ").plus(transactionItem.transactionNumber.toString())

}
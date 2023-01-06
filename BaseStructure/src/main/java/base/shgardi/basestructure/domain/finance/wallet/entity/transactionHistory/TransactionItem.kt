package base.shgardi.basestructure.domain.finance.wallet.entity.transactionHistory

import java.io.Serializable

data class TransactionItem(
        var amount: Double = 0.0,
        var createdAt: String = "",
        var description: String = "",
        var orderId: String = "",
        var paymentId: String = "",
        var transactionType: String = "",
        var transactionTypeId: Int = 0,
        var transactionNumber: String = ""
) : Serializable

data class TransactionDayItem(
        var dayName: String = "Monday",
        var dayDate: String = "25,July"
) : Serializable

data class TransactionMonthItem(
        var monthName: String = "July,",
        var yearName: String = "2019"
) : Serializable

object TransactionItemType {
    const val MONTH = 1
    const val DAY = 2
    const val ITEM = 3
}

object TransactionType {
    const val CREATE_ACCOUNT = 1
    const val DEPOSIT = 2
    const val WITHDRAW = 3
}
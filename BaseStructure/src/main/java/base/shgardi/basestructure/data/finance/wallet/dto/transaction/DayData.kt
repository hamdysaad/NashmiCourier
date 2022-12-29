package base.shgardi.basestructure.data.finance.wallet.dto.transaction

data class DayData(
    val amount: Double,
    val createdAt: String,
    val description: String,
    val orderId: String?,
    val paymentId: String?,
    val transactionNumber: String,
    val transactionType: String,
    val transactionTypeId: Int
)
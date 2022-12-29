package base.shgardi.basestructure.data.finance.wallet.dto.transaction

data class TransactionHistoryData(
    val monthData: List<MonthData>,
    val year: Int
)
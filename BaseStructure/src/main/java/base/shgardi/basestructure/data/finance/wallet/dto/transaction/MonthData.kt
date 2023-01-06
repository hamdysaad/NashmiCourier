package base.shgardi.basestructure.data.finance.wallet.dto.transaction

data class MonthData(
    val dayData: List<DayData> = emptyList(),
    val month: Int = 0
)
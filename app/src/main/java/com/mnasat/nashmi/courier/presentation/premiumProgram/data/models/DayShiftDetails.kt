package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

data class DayShiftDetails(
    val acceptOrder: Int? = 0,
    val actualAmount: Double? = 0.0,
    val cancelOrder: Int? = 0,
    val declinedOrder: Int? = 0,
    val endDate: String? = "",
    val shiftHours: Int? = 0,
    val startDate: String? = "",
    val timeFrom: String? = "",
    val timeOutOrder: Int? = 0,
    val timeTo: String? = "",
    val totalAmount: Double? = 0.0,
    val totalOrder: Int? = 0
) {
    fun amountStr() = totalAmount.toString()
    fun rejectedStr() = declinedOrder.toString()
    fun canceledStr() = cancelOrder.toString()
    fun timeOutStr() = timeOutOrder.toString()
    fun completedStr() = "${acceptOrder}/${totalOrder}"
    fun dateStr() = "$startDate"
    fun getPercentage(): String {
        val percentage = acceptOrder?.div(totalOrder ?: 1)
        return percentage.toString().plus(" ").plus("%")
    }

}
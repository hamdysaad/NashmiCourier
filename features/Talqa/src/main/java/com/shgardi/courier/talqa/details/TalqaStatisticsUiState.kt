package com.shgardi.courier.talqa.details

data class TalqaStatisticsUiState(
    val date: String,
    val earnToday : Int,
    val hours : String,
    val numberOfAcceptedOrder : Int,
    val TotalOrders :Int,
    val DeliveredOrders: Int,
    val NumberOfPenalties:Int,
    val ShiftCap:String,
    val DeliveryFee :String,
    val Bonuses: String,
    val TotalDetuctions :String,
    val RejectedOrders : String,
    val OpeningDeduction :String,
    val Penalties : String
) {
}
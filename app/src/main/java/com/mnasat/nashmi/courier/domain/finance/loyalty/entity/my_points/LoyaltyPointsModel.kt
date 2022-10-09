package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points

data class LoyaltyPointsModel(
    var totalBalance: Int = 0,
    var categoryName: String? = null,
    var deliveryRate: Int = 0,
) {

    fun updateDeliveryRate(): String {
        return (deliveryRate).toString().plus("%")
    }

    fun getMyPoints(): String = totalBalance.toString()
}

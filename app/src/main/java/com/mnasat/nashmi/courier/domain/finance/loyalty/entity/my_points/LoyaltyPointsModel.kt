package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points

data class LoyaltyPointsModel(
    var totalBalance: Int,
    var categoryName: String? = null,
    var deliveryRate: Float = 0f,
)

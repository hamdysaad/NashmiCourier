package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint

data class RedeemOptionsModel(
    val courierRedeemOptionSegments: LoyaltySegmentsModel = LoyaltySegmentsModel(),
    val description: String? = "",
    val id: String = "",
    val name: String = "",
    val redeemType: Int = 0
)
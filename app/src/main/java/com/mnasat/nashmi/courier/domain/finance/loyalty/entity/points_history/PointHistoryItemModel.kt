package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history


data class PointHistoryItemModel(
    val createdAt: String? = "",
    val orderId: String? = "",
    val orderFinalTotal: Double? = 0.0,
    val pointsCount: Int = 0,
    val totalPoints: Int = 0,
    val redeemType: Int = 1,
)
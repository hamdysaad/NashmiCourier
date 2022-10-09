package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint

import kotlinx.android.parcel.Parcelize

data class LoyaltySegmentsModel(
    val activeSegments: List<LoyaltySegmentModel>? = listOf(),
    val notActiveSegments: List<LoyaltySegmentModel>? = listOf()
)

data class LoyaltySegmentModel(val id: String, val shgardiPoints: String, val value: Int)
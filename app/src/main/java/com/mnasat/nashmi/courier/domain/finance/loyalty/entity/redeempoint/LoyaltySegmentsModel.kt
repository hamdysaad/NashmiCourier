package com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint

class LoyaltySegmentsModel (
    val activeSegments : List<LoyaltySegmentModel>?,
    val notActiveSegments : List<LoyaltySegmentModel>?
    )
data class LoyaltySegmentModel(val id: String, val shgardiPoints: String, val value: Int)
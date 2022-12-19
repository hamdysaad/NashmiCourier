package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners

import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel

interface RedeemOptionsListeners {
    fun openRedeemSegments(loyaltySegmentsModel: LoyaltySegmentsModel, redeemType: Int)
}
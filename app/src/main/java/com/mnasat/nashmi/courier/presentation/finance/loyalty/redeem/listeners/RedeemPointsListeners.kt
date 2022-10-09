package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.listeners

interface RedeemPointsListeners {
    fun onSelectSegment(segmentId: String)
    fun redeemNow()
    fun openRedeemSuccessDialog()
    fun openRedeemFailureDialog()
}
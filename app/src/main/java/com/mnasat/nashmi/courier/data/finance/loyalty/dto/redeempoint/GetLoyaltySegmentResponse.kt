package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class GetLoyaltySegmentResponse(val response: List<LoyaltySegment>) : AppBaseResponse()
data class LoyaltySegment(val id: String, val shgardiPoints: String, val value: Int)

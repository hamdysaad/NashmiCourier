package com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history

import androidx.annotation.Keep
import com.shgardi.network.AppBaseResponse
@Keep
class LoyaltyFaqResponse(
    val response: List<LoyaltyFaqDto>
) : AppBaseResponse()
@Keep
data class LoyaltyFaqDto(
    val id: String,
    val question: String,
    val answer: String
)


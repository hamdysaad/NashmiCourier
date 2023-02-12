package com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges

import com.google.gson.annotations.SerializedName
import com.shgardi.network.AppBaseResponse

data class BadgesResponse(
    @SerializedName("response")
    val response: List<BadgeItemDto> = listOf()
) : AppBaseResponse()

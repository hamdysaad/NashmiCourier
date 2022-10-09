package com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges

import com.google.gson.annotations.SerializedName
import base.shgardi.basestructure.app_base.data.AppBaseResponse

data class BadgesResponse(
    @SerializedName("response")
    val response: List<BadgeItemDto> = listOf()
) : AppBaseResponse()

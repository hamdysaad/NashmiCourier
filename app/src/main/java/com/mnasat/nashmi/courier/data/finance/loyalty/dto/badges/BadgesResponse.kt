package com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class BadgesResponse(
    val response: List<BadgeItemDto> = listOf()
) : AppBaseResponse()

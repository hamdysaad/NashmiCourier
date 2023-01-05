package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.ZoneDetail
import com.shgardi.network.AppBaseResponse


class GetZoneDetailsResponse(
    val response: List<ZoneDetail>
) : AppBaseResponse()




package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Zone
import com.shgardi.network.AppBaseResponse


class GetZonesResponse(
    val response: List<Zone>
) : AppBaseResponse()



package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetZonesResponse(
    val response: List<Zone>
) : AppBaseResponse()

class Zone : BaseRegion()


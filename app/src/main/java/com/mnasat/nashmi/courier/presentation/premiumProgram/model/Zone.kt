package com.mnasat.nashmi.courier.presentation.premiumProgram.model

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetZonesResponse(
    val response: List<Zone>
) : AppBaseResponse()

class Zone : BaseRegion() {
    override val titleRes: Int
        get() = R.string.zone

    val maxHours: Int = 0
    val minHours: Int = 0

}


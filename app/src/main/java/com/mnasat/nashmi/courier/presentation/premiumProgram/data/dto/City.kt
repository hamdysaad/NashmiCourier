package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetCityResponse(
    val response: List<City>
) : AppBaseResponse()

class City : BaseRegion() {
    override val titleRes: Int
        get() = R.string.city
}


package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.City
import com.shgardi.network.AppBaseResponse


class GetCityResponse(
    val response: List<City>
) : AppBaseResponse()


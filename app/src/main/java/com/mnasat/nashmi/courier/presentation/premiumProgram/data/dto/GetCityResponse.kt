package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.City


class GetCityResponse(
    val response: List<City>
) : AppBaseResponse()


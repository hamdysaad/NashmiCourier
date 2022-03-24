package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Zone


class GetZonesResponse(
    val response: List<Zone>
) : AppBaseResponse()



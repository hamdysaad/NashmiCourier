package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.BaseRegion
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government


class GetGovernmentResponse(
    val response: List<Government>
) : AppBaseResponse()



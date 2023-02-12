package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government
import com.shgardi.network.AppBaseResponse


class GetGovernmentResponse(
    val response: List<Government>
) : AppBaseResponse()



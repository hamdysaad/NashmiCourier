package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse


class GetGovernmentResponse(
    val response: List<Government>
) : AppBaseResponse()

class Government : BaseRegion(){
    override val titleRes: Int
        get() = R.string.government
}


package com.mnasat.nashmi.courier.data.reassign.models

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class CheckReassignResponse(
    val response: CheckReassignDto
) : AppBaseResponse() {
}

data class CheckReassignDto(
    val requestStatus: Int
)
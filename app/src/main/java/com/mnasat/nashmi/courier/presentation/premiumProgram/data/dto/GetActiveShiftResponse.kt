package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.shgardi.network.AppBaseResponse

data class GetActiveShiftResponse(
    @SerializedName("response")
    var response: List<RunningShift>? = emptyList()
) : AppBaseResponse()
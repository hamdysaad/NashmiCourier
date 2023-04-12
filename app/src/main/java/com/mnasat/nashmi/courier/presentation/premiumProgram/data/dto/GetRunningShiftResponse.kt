package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.shgardi.network.AppBaseResponse

data class GetRunningShiftResponse(
    @SerializedName("response")
    var response: RunningShift?
) : AppBaseResponse()
package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.DayShiftDetails
import com.shgardi.network.AppBaseResponse

data class GetShiftDetailsForDateResponse(
    @SerializedName("response")
    var response: DayShiftDetails? = null
) : AppBaseResponse()
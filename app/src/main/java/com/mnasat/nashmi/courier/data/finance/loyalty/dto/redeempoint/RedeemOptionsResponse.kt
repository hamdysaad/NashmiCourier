package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint


import base.shgardi.basestructure.app_base.data.AppBaseResponse
import com.google.gson.annotations.SerializedName

data class RedeemOptionsResponse(
    @SerializedName("response")
    val redeemOptionsData: List<RedeemOptionsData> = listOf(),
) : AppBaseResponse()
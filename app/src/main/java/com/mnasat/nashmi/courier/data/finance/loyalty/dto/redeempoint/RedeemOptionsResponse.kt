package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint


import com.shgardi.network.AppBaseResponse
import com.google.gson.annotations.SerializedName

data class RedeemOptionsResponse(
    @SerializedName("response")
    val redeemOptionsData: List<RedeemOptionsData> = listOf(),
) : AppBaseResponse()
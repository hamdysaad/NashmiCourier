package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint


import com.google.gson.annotations.SerializedName

data class CourierRedeemOptionSegment(
    @SerializedName("exchangeRate")
    val exchangeRate: String = "0",
    @SerializedName("id")
    val id: String = "",
    @SerializedName("value")
    val value: String = "0"
)
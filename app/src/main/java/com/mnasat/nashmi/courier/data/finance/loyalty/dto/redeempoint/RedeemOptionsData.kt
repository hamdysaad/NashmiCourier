package com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint


import com.google.gson.annotations.SerializedName

data class RedeemOptionsData(
    @SerializedName("courierRedeemOptionSegments")
    val courierRedeemOptionSegments: List<CourierRedeemOptionSegment> = listOf(),
    @SerializedName("description")
    val description: String? = "",
    @SerializedName("id")
    val id: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("redeemType")
    val redeemType: Int = 0
)
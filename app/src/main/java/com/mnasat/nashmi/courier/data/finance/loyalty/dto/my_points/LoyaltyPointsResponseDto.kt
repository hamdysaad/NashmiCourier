package com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points

import com.shgardi.network.AppBaseResponse
import com.google.gson.annotations.SerializedName


data class LoyaltyPointsResponseDto(
    val response: LoyaltyPointsApiModel
) : AppBaseResponse()

data class LoyaltyPointsApiModel(
    @SerializedName("deliveryRate")
    val deliveryRate: Float = 0f,
    @SerializedName("totalBalance")
    val totalBalance: Int? = null,
    @SerializedName("categoryName")
    var categoryName: String? = null,
    @SerializedName("imageUrl")
    var imageUrl: String? = null,

    )
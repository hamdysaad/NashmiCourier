package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetRewardsListDto(
    val response: List<CourierRewardItemDto>? = null
) : AppBaseResponse()


class GetRewardProgressDto(
    val response: CourierRewardItemDto? = null
) : AppBaseResponse()


data class CourierRewardItemDto(

    @SerializedName("id") var id: String? = null,
    @SerializedName("rewardsDate") var rewardsDate: String? = null,
    @SerializedName("amount") var amount: Float? = 0f,
    @SerializedName("orderCountPerDay") var orderCountPerDay: Int? = null,
    @SerializedName("achievedOrderCount") var achievedOrderCount: Int? = null,
    @SerializedName("policyTypeId") var policyTypeId: Int? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("validPeriod") var validPeriod: Int? = null,
    @SerializedName("welcomedRewardStatus") var welcomedRewardStatus: Int? = null,
    @SerializedName("welcomedRewardId") var welcomedRewardId: String? = null,
    @SerializedName("driverRewardSegments") var driverRewardSegments: List<RewardSegmentItem>? = null,
)

data class RewardSegmentItem(
    @SerializedName("amount") var amount: String? = null,
    @SerializedName("orderCount") var orderCount: Int? = 1,
    @SerializedName("achievedOrderCount") var achievedOrderCount: Int? = 0,
    @SerializedName("status") var status: Int? = null,
)
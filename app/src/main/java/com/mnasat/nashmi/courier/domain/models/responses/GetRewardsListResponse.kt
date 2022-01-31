package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetRewardsListResponse(
    val response: List<CourierRewardItem>
) : AppBaseResponse()


class GetRewardProgressResponse(
    val response: CourierRewardItem
): AppBaseResponse()

data class CourierRewardItem(

    @SerializedName("id") var id: String? = null,
    @SerializedName("rewardsDate") var rewardsDate: String? = null,
    @SerializedName("rewardsTime") var rewardsTime: String? = null,
    @SerializedName("amount") var amount: Float? = null,
    @SerializedName("orderCountPerDay") var orderCountPerDay: Int? = null,
    @SerializedName("achievedOrderCount") var achievedOrderCount: Int? = null,
    @SerializedName("policyTypeId") var policyTypeId: Int? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("validPeriod") var validPeriod: Int? = null,
    @SerializedName("backGroundColor") var backGroundColor: Int? = null,
    @SerializedName("rewardProgressValue") var rewardProgressValue: Int? = null

)
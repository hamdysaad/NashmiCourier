package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetRewardsListResponse(
    val response: List<CourierRewardItem>
) : AppBaseResponse()


class GetRewardProgressResponse(
    val response: CourierRewardItem
) : AppBaseResponse()

data class CourierRewardItem(

    @SerializedName("id") var id: String? = null,
    @SerializedName("rewardsDate") var rewardsDate: String? = null,
    @SerializedName("amount") var amount: Float? = null,
    @SerializedName("orderCountPerDay") var orderCountPerDay: Int? = null,
    @SerializedName("achievedOrderCount") var achievedOrderCount: Int? = null,
    @SerializedName("policyTypeId") var policyTypeId: Int? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("validPeriod") var validPeriod: Int? = null,

    var backGroundColor: Int? = null,
    var rewardTitleText: Int? = null,
    var rewardFormattedDate: String? = null,
    var rewardProgressValue: Int? = null,
    var rewardReminderTime: String? = null,
    var progressPercentage: Int? = null,
    var showAchievedRewardPopup: Boolean? = false,
    var showTranslatedRewardPopup: Boolean? = false,
    var showNewRewardPopup: Boolean? = false,
    var statuesText: Int? = null,
    var statuesTextColor: Int? = null


)
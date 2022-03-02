package com.mnasat.nashmi.courier.presentation.models.rewards

import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItemDto
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

class RewardItemsUiState() {
    val rewardsList : ArrayList<CourierRewardItemUiState> = ArrayList()
}


data class CourierRewardItemUiState(
    var id: String? = null,
    var rewardsDate: String? = null,
    var amount: Float? = null,
    var orderCountPerDay: Int? = null,
    var achievedOrderCount: Int? = null,
    var policyTypeId: Int? = null,
    var status: Int? = null,
    var validPeriod: Int? = null,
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

 fun RewardItemsUiState.fromRewardDto(dtoList : List<CourierRewardItemDto>?): RewardItemsUiState {
     dtoList?.map { rewardDto->
        rewardsList.add(
            CourierRewardItemUiState(
                id = rewardDto.id,
                status =  rewardDto.status,
                backGroundColor = getRewardProgressValue(rewardDto),
               rewardTitleText =
                if (rewardDto.policyTypeId == RewardTypes.WELCOME.value) R.string.welcome_reward else R.string.daily_reward,
                rewardProgressValue = getRewardProgressValue(rewardDto),
                rewardFormattedDate = DateUtils.extractDateToNewFormatWithoutMilliSecond(rewardDto.rewardsDate?:"") ,
                achievedOrderCount = rewardDto.achievedOrderCount,
                orderCountPerDay = rewardDto.achievedOrderCount,
                amount = rewardDto.amount,
                policyTypeId = rewardDto.policyTypeId,
                rewardsDate = rewardDto.rewardsDate,
                statuesText = getRewardStatuesText(rewardDto),
                statuesTextColor = checkRewardStatuesColor(rewardDto)
            )
        )

     }
     return this

 }

 fun getRewardProgressValue(courierRewardItem: CourierRewardItemDto): Int {
    return ((courierRewardItem.achievedOrderCount!!.toDouble() / courierRewardItem.orderCountPerDay!!.toDouble()) * 100).toInt()
}


 fun getRewardStatuesText(courierRewardItem: CourierRewardItemDto): Int {
    return when (courierRewardItem.status) {
        RewardStatues.EXPIRED.value -> R.string.expired
        RewardStatues.ACHIEVED.value -> R.string.achieved
        RewardStatues.TRANSFERRED.value -> R.string.transferred
        else -> R.string.active
    }
}

 fun checkRewardStatuesColor(courierRewardItem: CourierRewardItemDto): Int {
    return when (courierRewardItem.status) {
        RewardStatues.EXPIRED.value -> R.color.red_new
        RewardStatues.ACHIEVED.value -> R.color.green
        else -> R.color.outrageouse_orange
    }
}

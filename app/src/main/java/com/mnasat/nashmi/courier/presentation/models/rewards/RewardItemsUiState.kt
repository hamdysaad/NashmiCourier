package com.mnasat.nashmi.courier.presentation.models.rewards

import android.util.Log
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItemDto
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import kotlin.math.roundToInt

class RewardItemsUiState() {
    val rewardsList: ArrayList<CourierRewardItemUiState> = ArrayList()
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
    var rewardReminderTime: String? = null,
    var showAchievedRewardPopup: Boolean? = false,
    var showTranslatedRewardPopup: Boolean? = false,
    var showNewRewardPopup: Boolean? = false,
    var statuesText: Int? = null,
    var statuesTextColor: Int? = null,
    var driverRewardSegments: List<RewardSegmentUiState>? = null
)


data class RewardSegmentUiState(
    var amount: String? = null,
    var orderCount: Int = 0,
    var achievedOrderCount: Int = 0,
    var segmentProgress : Int = 0,
    var status: Int? = null,
)


fun RewardItemsUiState.fromRewardDto(dtoList: List<CourierRewardItemDto>?): RewardItemsUiState {
    dtoList?.map { rewardDto ->
        rewardsList.add(
            rewardDto.mapToRewardUiState()
        )
    }
    return this
}

fun CourierRewardItemDto.mapToRewardUiState(): CourierRewardItemUiState {
    return CourierRewardItemUiState(
        id = this.id,
        status = this.status,
        backGroundColor = getRewardBackground(this),
        rewardTitleText =
        if (this.policyTypeId == RewardTypes.WELCOME.value) R.string.welcome_reward else R.string.daily_reward,
        rewardFormattedDate = DateUtils.extractDateToNewFormatWithoutMilliSecond(
            this.rewardsDate ?: ""
        ),
        policyTypeId = this.policyTypeId,
        rewardsDate = this.rewardsDate,
        statuesText = getRewardStatuesText(this),
        statuesTextColor = checkRewardStatuesColor(this),
        driverRewardSegments = this.driverRewardSegments?.map { segment->
            amount  = amount!! +  (segment.amount?.toFloat() ?: 0f )
            Log.d("amount is",amount.toString())
            RewardSegmentUiState(
                amount = segment.amount,
                orderCount = segment.orderCount?:0,
                achievedOrderCount = segment.achievedOrderCount?:0,
                status = segment.status,
                segmentProgress = ((achievedOrderCount?:0.toDouble() / (segment.orderCount?:1).toDouble()).toDouble()*100).roundToInt()
            )
        },
        amount = driverRewardSegments?.map { it.amount?.toFloat() }?.sumByDouble { (it?:0.0).toDouble() }?.toFloat()
    )
}

private fun getRewardBackground(courierRewardItem: CourierRewardItemDto): Int {
    return if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value) {
        if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.color.reward_blue
        else R.color.deimed_orange
    } else R.color.deimed_gray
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

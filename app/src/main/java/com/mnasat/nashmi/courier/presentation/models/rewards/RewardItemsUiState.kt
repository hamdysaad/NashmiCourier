package com.mnasat.nashmi.courier.presentation.models.rewards

import android.content.Context
import android.util.Log
import android.view.View
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItemDto
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import java.util.*
import kotlin.collections.ArrayList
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
    var rewardTitleDrawable: Int = R.drawable.ic_welcome_reward_title,
    var rewardFormattedDate: String? = null,
    var rewardReminderTime: String? = null,
    var showAchievedRewardPopup: Boolean? = false,
    var showTranslatedRewardPopup: Boolean? = false,
    var showNewRewardPopup: Boolean? = false,
    var statuesText: Int? = null,
    var statuesTextColor: Int? = null,
    var statuesTransferVisible: Int = View.GONE,
    var driverRewardSegments: List<RewardSegmentUiState>? = null
) {

    fun getRewardStatuesText(context: Context): String {
        return when (status) {
            RewardStatues.EXPIRED.value -> context.getString(R.string.expired)
            (RewardStatues.ACHIEVED.value) -> {
                return if (policyTypeId == RewardTypes.WELCOME.value)
                    context.getString(R.string.achieved_money).plus(" ").plus(amount)
                        .plus(" ").plus(context.getString(R.string.SAR))
                else
                    context.getString(R.string.achieved_money)
            }
            RewardStatues.IN_PROGRESS.value -> {
                return if (policyTypeId == RewardTypes.WELCOME.value)
                    context.getString(R.string.achieved_money).plus(" ").plus(amount)
                        .plus(" ").plus(context.getString(R.string.SAR))
                else
                    context.getString(R.string.achieved_money)
            }
            RewardStatues.TRANSFERRED.value -> context.getString(R.string.transferred)
            else -> context.getString(R.string.rejected)
        }
    }

    fun getRewardStatusVisible(): Int {
        return when (status) {
            RewardStatues.IN_PROGRESS.value -> {
                if (policyTypeId == RewardTypes.WELCOME.value)
                    return View.GONE
                else
                    View.VISIBLE
            }
            RewardStatues.ACHIEVED.value -> View.VISIBLE
            else -> View.VISIBLE
        }
    }

    fun getRemainTimeVisible(): Int {
        return when (status) {
            RewardStatues.EXPIRED.value -> View.GONE
            else -> View.VISIBLE
        }
    }

    fun getRemainTime(context: Context): String =
        DateUtils.getReminderTime(
            rewardsDate,
            context,
            policyTypeId
        )

}


data class RewardSegmentUiState(
    var amount: String? = null,
    var orderCount: Int = 0,
    var achievedOrderCount: Int = 0,
    var segmentProgress: Int = 0,
    var status: Int? = null,
) {
    fun getAchieved(context: Context): String {
        return if (Locale.getDefault().language == "en")
            achievedOrderCount.toString()
                .plus(context.getString(R.string.slash).plus(orderCount))
        else
            orderCount.toString()
                .plus(context.getString(R.string.slash).plus(achievedOrderCount))
    }
}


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
        rewardTitleDrawable =
        if (this.policyTypeId == RewardTypes.WELCOME.value) R.drawable.ic_welcome_reward_title else R.drawable.ic_daily_reward_title,
        rewardFormattedDate = DateUtils.convertDateWithDayMonth(
            this.rewardsDate ?: ""
        ),
        policyTypeId = this.policyTypeId,
        rewardsDate = this.rewardsDate,
        statuesTextColor = checkRewardStatuesColor(this),
        driverRewardSegments = this.driverRewardSegments?.map { segment ->
            amount = amount!! + (segment.amount?.toFloat() ?: 0f)
            RewardSegmentUiState(
                amount = segment.amount,
                orderCount = segment.orderCount ?: 0,
                achievedOrderCount = segment.achievedOrderCount ?: 0,
                status = segment.status,
                segmentProgress = ((achievedOrderCount ?: 0.toDouble() / (segment.orderCount
                    ?: 1).toDouble()).toDouble() * 100).roundToInt()
            )
        },
        amount = driverRewardSegments?.map { it.amount?.toFloat() }
            ?.sumByDouble { (it ?: 0.0).toDouble() }?.toFloat()
    )
}

private fun getRewardBackground(courierRewardItem: CourierRewardItemDto): Int {
    return if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value) {
        if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.color.reward_blue
        else R.color.ruddy_pink
    } else R.color.white
}


fun getRewardStatusTransferVisible(status: Int?): Int {
    return when (status) {
        RewardStatues.EXPIRED.value -> View.GONE
        RewardStatues.ACHIEVED.value -> View.VISIBLE
        RewardStatues.TRANSFERRED.value -> View.VISIBLE
        else -> View.GONE
    }
}

fun checkRewardStatuesColor(courierRewardItem: CourierRewardItemDto): Int {
    return when (courierRewardItem.status) {
        RewardStatues.EXPIRED.value -> R.color.red_new
        RewardStatues.ACHIEVED.value -> R.color.green
        else -> R.color.outrageouse_orange
    }
}

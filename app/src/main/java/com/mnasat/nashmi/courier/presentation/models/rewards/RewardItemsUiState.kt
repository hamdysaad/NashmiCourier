package com.mnasat.nashmi.courier.presentation.models.rewards

import android.content.Context
import android.view.View
import base.coreresource.BaseColors
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItemDto
import com.mnasat.nashmi.courier.domain.models.responses.RewardSegmentItem
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import java.util.*
import kotlin.collections.ArrayList

class RewardItemsUiState() {
    val rewardsList: ArrayList<CourierRewardItemUiState> = ArrayList()
}

data class CourierRewardItemUiState(
    var id: String? = null,
    var rewardsDate: String? = null,
    var amount: Double? = 0.0,
    var achievedamount: Double? = 0.0,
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
    var statuesTransferVisible: Int = getRewardStatusTransferVisible(status, achievedamount),
    var driverRewardSegments: List<RewardSegmentUiState>? = null
) {

    fun getRewardStatuesText(context: Context): String {
        return when (status) {
            RewardStatues.EXPIRED.value -> context.getString(R.string.expired)
            (RewardStatues.ACHIEVED.value) -> {
                return if (policyTypeId == RewardTypes.DAILY.value && achievedamount != amount)
                    context.getString(R.string.achieved_money).plus(" ").plus(achievedamount)
                        .plus(" ").plus(context.getString(R.string.SAR))
                else
                    context.getString(R.string.achieved_money)
            }
            RewardStatues.IN_PROGRESS.value -> {
                context.getString(R.string.achieved_money).plus(" ").plus(achievedamount)
                    .plus(" ").plus(context.getString(R.string.SAR))
            }
            RewardStatues.TRANSFERRED.value -> {
                return if (policyTypeId == RewardTypes.DAILY.value)
                    context.getString(R.string.transferred).plus(" ").plus(achievedamount)
                        .plus(" ").plus(context.getString(R.string.SAR))
                else
                    context.getString(R.string.transferred)
            }
            else -> context.getString(R.string.rejected)
        }
    }

    fun getRewardButtonStatuesText(context: Context): String {
        return when (status) {
            RewardStatues.TRANSFERRED.value -> context.getString(R.string.transferred)
            RewardStatues.EXPIRED.value -> context.getString(R.string.expired)
            RewardStatues.ACHIEVED.value -> context.getString(R.string.achieved_money)
            RewardStatues.IN_PROGRESS.value -> {
                amount.toString()
                    .plus(" ${context.getString(R.string.SAR)}")
            }
            else -> context.getString(R.string.rejected)
        }
    }

    fun getRewardStatuesBackground(): Int {
        return when (status) {
            RewardStatues.EXPIRED.value -> BaseColors.dark_gray
            RewardStatues.ACHIEVED.value -> R.color.honey_dew
            RewardStatues.TRANSFERRED.value -> R.color.honey_dew
            RewardStatues.IN_PROGRESS.value -> R.color.grain_yellow
            else -> R.color.pastel_red
        }
    }

    fun getRewardStatuesIcon(): Int {
        return when (status) {
            RewardStatues.EXPIRED.value -> R.drawable.ticket_expired
            (RewardStatues.ACHIEVED.value) -> R.drawable.ic_achieved
            (RewardStatues.TRANSFERRED.value) -> R.drawable.ic_achieved
            RewardStatues.IN_PROGRESS.value -> R.drawable.ic_gift_vector
            else -> R.drawable.ic_failed
        }
    }

    fun getRewardStatuesIconTint(): Int {
        return when (status) {
            RewardStatues.ACHIEVED.value -> BaseColors.medium_sea_green
            RewardStatues.TRANSFERRED.value -> BaseColors.medium_sea_green
            RewardStatues.IN_PROGRESS.value -> R.color.taupe
            else -> R.color.white
        }
    }

    fun getRewardStatusTransferText(context: Context): String {
        return when (status) {
            RewardStatues.ACHIEVED.value -> context.getString(R.string.achieved)
            RewardStatues.EXPIRED.value -> {
                context.getString(R.string.achieved)
            }
            RewardStatues.REJECTED.value -> {
                context.getString(R.string.rejected)
            }
            else -> context.getString(R.string.failed_word)
        }
    }

    fun getRewardStatusVisible(): Int {
        return when (status) {
            RewardStatues.IN_PROGRESS.value -> {
                if (policyTypeId == RewardTypes.WELCOME.value && achievedamount == amount)
                    return View.VISIBLE
                else if (policyTypeId == RewardTypes.DAILY.value && achievedamount != null && achievedamount != 0.0)
                    View.VISIBLE
                else
                    View.GONE
            }
            RewardStatues.ACHIEVED.value -> View.VISIBLE
            else -> View.VISIBLE
        }
    }

    fun getRemainTimeVisible(): Int {
        return when (status) {
            RewardStatues.IN_PROGRESS.value -> View.VISIBLE
            else -> View.GONE
        }
    }

    fun getRemainTime(context: Context): String =
        try {
            DateUtils.getReminderTime(
                rewardsDate,
                context,
                policyTypeId
            )
        } catch (e: Exception) {
            ""
        }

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
        amount = this.driverRewardSegments?.last()?.amount?.toDouble() ?: 0.0,
        achievedamount = this.driverRewardSegments?.filter { it.status == RewardStatues.ACHIEVED.value || it.status == RewardStatues.TRANSFERRED.value }
            .takeIf { !it.isNullOrEmpty() }
            ?.last()?.amount?.toDouble(),
        policyTypeId = this.policyTypeId,
        rewardsDate = this.rewardsDate,
        statuesTextColor = checkRewardStatuesColor(this),
        driverRewardSegments = getSegmentsUiState(this.driverRewardSegments),
        validPeriod = this.validPeriod
    )
}

fun getSegmentsUiState(driverRewardSegments: List<RewardSegmentItem>?): List<RewardSegmentUiState>? {
    return driverRewardSegments?.mapIndexed { index, segment ->
        var progress = 0
        progress =
            ((segment.achievedOrderCount!!.toDouble() / segment.orderCount!!.toDouble()) * 100).toInt()
        RewardSegmentUiState(
            amount = segment.amount,
            orderCount = segment.orderCount ?: 0,
            achievedOrderCount = segment.achievedOrderCount ?: 0,
            status = segment.status,
            segmentProgress = if (index == 0) progress
            else {
                when (driverRewardSegments[index - 1].orderCount) {
                    driverRewardSegments[index].achievedOrderCount -> 0
                    driverRewardSegments[index - 1].achievedOrderCount -> (((segment.achievedOrderCount!! - driverRewardSegments[index - 1].achievedOrderCount!!).toFloat()
                            / (segment.orderCount!! - driverRewardSegments[index - 1].orderCount!!).toFloat()) * 100).toInt()  /// get progress
                    else -> 0
                }
            }
        )
    }
}

private fun getRewardBackground(courierRewardItem: CourierRewardItemDto): Int {
    return if (courierRewardItem.status == RewardStatues.IN_PROGRESS.value) {
        if (courierRewardItem.policyTypeId == RewardTypes.WELCOME.value) R.color.reward_blue
        else BaseColors.cornsilk
    } else R.color.Platinum_e6
}


fun getRewardStatusTransferVisible(status: Int?, achievedAmount: Double?): Int {
    return if (status == RewardStatues.EXPIRED.value || status == RewardStatues.TRANSFERRED.value || status == RewardStatues.REJECTED.value)
        View.GONE
    else {
        if (achievedAmount != null && achievedAmount != 0.0)
            View.VISIBLE
        else
            View.GONE
    }
}

//fun getRewardStatusTransferVisible(status: Int?, achievedAmount: Double?): Int {
//    return if (status == RewardStatues.IN_PROGRESS.value)
//        View.GONE
//    else {
//        View.VISIBLE
//    }
//}


fun checkRewardStatuesColor(courierRewardItem: CourierRewardItemDto): Int {
    return when (courierRewardItem.status) {
        RewardStatues.EXPIRED.value -> R.color.red_new
        RewardStatues.ACHIEVED.value -> R.color.green
        else -> BaseColors.outrageouse_orange
    }
}

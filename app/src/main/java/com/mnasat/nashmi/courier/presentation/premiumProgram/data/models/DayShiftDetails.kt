package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.View
import androidx.core.content.ContextCompat
import androidx.vectordrawable.graphics.drawable.VectorDrawableCompat
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.enums.DayStatus
import com.mnasat.nashmi.courier.toPercentageStr

data class DayShiftDetails(
    val acceptOrder: Int = 5,
    val actualAmount: Double? = 50.0,
    val totalAmount: Double? = 100.0,
    val ordersAmount: Double? = 50.0,
    val cancelOrder: Int = 4,
    val declinedOrder: Int = 2,
    val endDate: String? = "",
    val shiftHours: Int = 0,
    val status: Int = DayStatus.Achieved.type,
    val startDate: String? = "",
    val timeFrom: String? = "",
    val timeOutOrder: Int = 1,
    val timeTo: String? = "",
    val totalOrder: Int = 12,
    val isAchievedStayingInTime: Boolean = true,
    val isAchievedStainingInZone: Boolean = true,
    val isAchievedOrders: Boolean = true,
    val percentageOffStainingTime: Float = 90f,
    val percentageOffStainingInZone: Float = 40f,
) {

    private fun hasTransfer() = (status in listOf(DayStatus.Achieved.type, DayStatus.Pending.type))

    private fun getAcceptRatio(): Float {
        if (totalOrder == 0)
            return 1f
        return (acceptOrder.toFloat() / totalOrder.toFloat())
    }

    fun getShiftStateBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                when (status) {
                    DayStatus.Pending.type -> R.drawable.premuim_shift_pending
                    DayStatus.Achieved.type -> R.drawable.ic_premium_shift_achieved
                    DayStatus.NotAchieved.type -> R.drawable.ic_premuim_shift_not_achieved
                    else -> R.drawable.ic_premuim_shift_not_achieved
                },
                null
            )
        }
    }


    fun getTransferStateIcon(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                when (status) {
                    DayStatus.Pending.type -> R.drawable.group_24986
                    else -> R.drawable.vuesax_bold_tick_circle_2
                },
                null
            )
        }
    }

    fun getTransferVisibility(): Int {
        return if (hasTransfer()) View.VISIBLE else View.GONE
    }


    fun getTransferStateBG(context: Context): Drawable? {
        return context.resources?.let {
            VectorDrawableCompat.create(
                it,
                when (status) {
                    DayStatus.Pending.type -> R.drawable.corened_orange_yellow_bg_20
                    else -> R.drawable.corened_ufo_green_bg_20
                },
                null
            )
        }
    }

    fun getTransferTxt(context: Context): String {
        return context.getString(
            when (status) {
                DayStatus.Pending.type -> R.string.pending_transfer
                else -> R.string.accepted_transfer
            }
        )
    }


    private fun getOfflineRatio() = (100f - percentageOffStainingTime).toPercentageStr()

    private fun getOnlineRatio() = percentageOffStainingTime.toPercentageStr()

    private fun getInZoneRatio() = percentageOffStainingInZone.toPercentageStr()

    private fun getOutOfZoneRatio() = (100f - percentageOffStainingInZone).toPercentageStr()

    private fun getAchievementColor(isAchieved: Boolean) =
        if (isAchieved) R.color.shamrock else R.color.red_orange

    fun inZoneModel() = PieChartItem()
        .itemColor(getAchievementColor(isAchievedStainingInZone))
        .percentage(getInZoneRatio())
        .title(R.string.in_zone).textColor(R.color.taupe)

    fun outOfZoneModel() = PieChartItem().percentage(getOutOfZoneRatio())
        .title(R.string.out_of_zone)

    fun onlineModel() = PieChartItem()
        .itemColor(getAchievementColor(isAchievedStayingInTime))
        .percentage(getOnlineRatio())
        .title(R.string.online).textColor(R.color.taupe)

    fun offlineModel() = PieChartItem().percentage(getOfflineRatio())
        .title(R.string.offline)

    fun completedModel() =
        PieChartItem().itemColor(getAchievementColor(isAchievedOrders))
            .percentage("${acceptOrder}/${totalOrder}")
            .title(R.string.complete_shift).textColor(R.color.taupe).textSize(14f)

    fun rejectedModel() = PieChartItem().percentage("$declinedOrder")
        .title(R.string.reject_shift)

    fun canceledModel() = PieChartItem().percentage("$cancelOrder")
        .title(R.string.cancel_shift)

    fun timeoutModel() = PieChartItem().percentage("$timeOutOrder")
        .title(R.string.timeout_shift)

    fun getIsGuaranteeColor(context: Context) =
        ContextCompat.getColor(
            context, when (status) {
                DayStatus.Achieved.type, DayStatus.Pending.type -> R.color.shamrock
                else -> R.color.red_orange

            }
        )


    fun getOrdersPieChartModel() =
        PieChartModel().isAchieved(isAchievedOrders)
            .percentageRatio(getAcceptRatio()).textSize(13f)

    fun getInZonePieChartModel() =
        PieChartModel().isAchieved(isAchievedStainingInZone)
            .percentageRatio(percentageOffStainingInZone/100f)

    fun getOnlinePieChartModel() =
        PieChartModel().isAchieved(isAchievedStayingInTime)
            .percentageRatio(percentageOffStainingTime/100f)
}
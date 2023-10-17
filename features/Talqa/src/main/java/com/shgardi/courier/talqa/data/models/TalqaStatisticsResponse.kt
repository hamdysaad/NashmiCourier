package com.shgardi.courier.talqa.data.models

import android.os.Parcelable
import com.shgardi.network.AppBaseResponse
import kotlinx.parcelize.Parcelize


@Parcelize
class TalqaStatisticsResponse(
    val response: Statistics?
) : AppBaseResponse(), Parcelable {

    @Parcelize
    data class Statistics(
        val acceptedOrders: Int,
        val actualAchievementInDay: Double,
        val actualStayInTimeHours: Double,
        val rewards: Double,
        val dayPrice: Double,
        val deliveryFees: Double,
        val percentageOfStainingTime: Double,
        val stayInTimeDeduction: Double,
        val timeFrom: Long,
        val totalOrder: Int,
        val penaltiesCount: Int,
        val penaltiesAmount: Double,
        val penaltiesPercentage: Double,
        val remainingAmountToTransfer : Double
    ) : Parcelable
}


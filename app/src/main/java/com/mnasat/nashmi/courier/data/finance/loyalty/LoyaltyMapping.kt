package com.mnasat.nashmi.courier.data.finance.loyalty

import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgeItemDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.AvailablePointHistoryItemModelApi
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.CourierRedeemOptionSegment
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsData
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsResponse
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.data.finance.loyalty.dto.points_history.ExpiredPointHistoryItemModelApi
import com.mnasat.nashmi.data.finance.loyalty.dto.points_history.ExpiredPointsHistoryResponse
import com.mnasat.nashmi.data.finance.loyalty.dto.points_history.UsedPointHistoryItemModelApi
import com.mnasat.nashmi.data.finance.loyalty.dto.points_history.UsedPointsHistoryResponse


fun mapUserAvailablePointsHistoryResult(result: List<AvailablePointHistoryItemModelApi>?): List<PointHistoryItemModel> {
    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
    result?.map { point ->
        userPointsHistoryModel.add(point.mapToPointsModel())
    }
    return userPointsHistoryModel
}

fun AvailablePointHistoryItemModelApi.mapToPointsModel() = PointHistoryItemModel(
    orderId = this.orderId,
    createdAt = this.createdAt,
    orderFinalTotal = this.orderFinalTotal,
    pointsCount = this.pointsCount
)


fun mapUserUsedPointsHistoryResult(result: UsedPointsHistoryResponse?): List<PointHistoryItemModel> {
    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
    result?.response?.pagedPoints?.items?.map { point ->
        userPointsHistoryModel.add(point.mapToPointsModel(result.response.totalUsedPoints))
    }
    return userPointsHistoryModel
}


fun UsedPointHistoryItemModelApi.mapToPointsModel(totalExpiredPoints: Int = 0) =
    PointHistoryItemModel(
        createdAt = this.usageDate,
        orderFinalTotal = this.value,
        pointsCount = this.shgardiPoints,
        totalPoints = totalExpiredPoints
    )


fun mapUserExpiredPointsHistoryResult(result: ExpiredPointsHistoryResponse?): List<PointHistoryItemModel> {
    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
    result?.response?.pagedPoints?.items?.map { point ->
        userPointsHistoryModel.add(point.mapToPointsModel(result.response.totalExpiredPoints))
    }
    return userPointsHistoryModel
}

fun ExpiredPointHistoryItemModelApi.mapToPointsModel(totalExpiredPoints: Int = 0) =
    PointHistoryItemModel(
        createdAt = this.expiredDate,
        pointsCount = this.pointsCount,
        totalPoints = totalExpiredPoints
    )

fun mapToSegmentsModel(
    redeemOptionsResponse: RedeemOptionsResponse?,
    balance: String
): List<RedeemOptionsModel> {
    val redeemOptionsModel: MutableList<RedeemOptionsModel> = mutableListOf()
    redeemOptionsResponse?.redeemOptionsData?.forEach { redeemOptionsData ->
        redeemOptionsModel.add(
            RedeemOptionsModel(
                courierRedeemOptionSegments = redeemOptionsData.courierRedeemOptionSegments.mapTopSegmentModel(
                    balance
                ),
                id = redeemOptionsData.id,
                name = redeemOptionsData.name,
                description = redeemOptionsData.description,
                redeemType = redeemOptionsData.redeemType
            )
        )
    }
    return redeemOptionsModel
}

fun List<CourierRedeemOptionSegment>.mapTopSegmentModel(balance: String): LoyaltySegmentsModel =
    LoyaltySegmentsModel(
        activeSegments = this.filter { it.exchangeRate.toInt() <= balance.toInt() }
            .takeIf { it.isNotEmpty() }?.map {
                LoyaltySegmentModel(
                    value = it.value.toInt(),
                    id = it.id,
                    shgardiPoints = it.exchangeRate
                )
            },
        notActiveSegments = this.filter { it.exchangeRate.toInt() > balance.toInt() }
            .takeIf { it.isNotEmpty() }?.map {
                LoyaltySegmentModel(
                    value = it.value.toInt(),
                    id = it.id,
                    shgardiPoints = it.exchangeRate
                )
            }
    )

fun mapBadgesItemModel(badgesList: List<BadgeItemDto>?): List<BadgeItemModel> {
    val badges: MutableList<BadgeItemModel> = mutableListOf()
    badgesList?.map { badge ->
        badges.add(
            BadgeItemModel(
                id = badge.id,
                selected = badge.selected,
                name = badge.name,
                description = badge.description ?: "",
                badgeImage = badge.imageUrl ?: ""
            )
        )
    }
    return badges
}

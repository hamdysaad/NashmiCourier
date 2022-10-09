package com.mnasat.nashmi.courier.data.finance.loyalty

import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgeItemDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.GetLoyaltySegmentResponse
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel


//fun mapUserAvailablePointsHistoryResult(result: List<AvailablePointHistoryItemModelApi>?): List<PointHistoryItemModel> {
//    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
//    result?.map { point ->
//        userPointsHistoryModel.add(point.mapToPointsModel())
//    }
//    return userPointsHistoryModel
//}
//
//fun AvailablePointHistoryItemModelApi.mapToPointsModel() = PointHistoryItemModel(
//    orderId = this.orderId,
//    createdAt = this.createdAt,
//    orderFinalTotal = this.orderFinalTotal,
//    pointsCount = this.pointsCount
//)
//
//fun mapLoyaltyFaq(response: List<LoyaltyFaqDto>?): List<FAQModel>? {
//    return response?.map {
//        FAQModel(
//            title = it.question,
//            items = listOf(LoyaltyQuestion(title = it.question, answers = listOf(it.answer)))
//        )
//    }
//
//}
//
//
//fun mapUserUsedPointsHistoryResult(result: UsedPointsHistoryResponse?): List<PointHistoryItemModel> {
//    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
//    result?.response?.pagedPoints?.items?.map { point ->
//        userPointsHistoryModel.add(point.mapToPointsModel(result.response.totalUsedPoints))
//    }
//    return userPointsHistoryModel
//}
//
//
//fun UsedPointHistoryItemModelApi.mapToPointsModel(totalExpiredPoints: Int = 0) =
//    PointHistoryItemModel(
//        createdAt = this.usageDate,
//        orderFinalTotal = this.value,
//        pointsCount = this.shgardiPoints,
//        totalPoints = totalExpiredPoints
//    )
//
//
//fun mapUserExpiredPointsHistoryResult(result: ExpiredPointsHistoryResponse?): List<PointHistoryItemModel> {
//    val userPointsHistoryModel: MutableList<PointHistoryItemModel> = mutableListOf()
//    result?.response?.pagedPoints?.items?.map { point ->
//        userPointsHistoryModel.add(point.mapToPointsModel(result.response.totalExpiredPoints))
//    }
//    return userPointsHistoryModel
//}
//
//fun ExpiredPointHistoryItemModelApi.mapToPointsModel(totalExpiredPoints: Int = 0) =
//    PointHistoryItemModel(
//        createdAt = this.expiredDate,
//        pointsCount = this.pointsCount,
//        totalPoints = totalExpiredPoints
//    )

fun GetLoyaltySegmentResponse.mapToSegmentsModel(balance: String): LoyaltySegmentsModel =
    LoyaltySegmentsModel(
        activeSegments = this.response.filter { it.shgardiPoints.toInt() <= balance.toInt() }
            .takeIf { it.isNotEmpty() }?.map {
                LoyaltySegmentModel(
                    value = it.value,
                    id = it.id,
                    shgardiPoints = it.shgardiPoints
                )
            },
        notActiveSegments = this.response.filter { it.shgardiPoints.toInt() > balance.toInt() }
            .takeIf { it.isNotEmpty() }?.map {
                LoyaltySegmentModel(
                    value = it.value,
                    id = it.id,
                    shgardiPoints = it.shgardiPoints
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
                description = badge.description,
                badge.badgeImage
            )
        )
    }
    return badges
}

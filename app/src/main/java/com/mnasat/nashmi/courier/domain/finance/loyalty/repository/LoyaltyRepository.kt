package com.mnasat.nashmi.courier.domain.finance.loyalty.repository

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemPointModel

interface LoyaltyRepository {
    suspend fun getMyPoints(): NetworkResource<LoyaltyPointsModel>
    suspend fun getAvailablePoints(pageIndex: Int): NetworkResource<List<PointHistoryItemModel>>
    suspend fun getUsedPoints(pageIndex: Int): NetworkResource<List<PointHistoryItemModel>>
    suspend fun getExpiredPoints(pageIndex: Int): NetworkResource<List<PointHistoryItemModel>>
    suspend fun getBadges(): NetworkResource<List<BadgeItemModel>>
    suspend fun redeemPoint(request: RedeemPointRequest) : Resource<RedeemPointModel>
    suspend fun getLoyaltySegments(balance : String) : Resource<List<RedeemOptionsModel>>
}
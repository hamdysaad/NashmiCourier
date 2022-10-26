package com.mnasat.nashmi.courier.domain.finance.loyalty.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.points_history.PointHistoryItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemPointModel

interface LoyaltyRepository {
    suspend fun getMyPoints(): Resource<LoyaltyPointsModel>
    suspend fun getAvailablePoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
    suspend fun getUsedPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
    suspend fun getExpiredPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
    suspend fun getBadges(): Resource<List<BadgeItemModel>>
    suspend fun redeemPoint(request: RedeemPointRequest) : Resource<RedeemPointModel>
    suspend fun getLoyaltySegments(balance : String) : Resource<List<RedeemOptionsModel>>
}
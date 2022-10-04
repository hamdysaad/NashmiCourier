package com.mnasat.nashmi.courier.domain.finance.loyalty.repository

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel

interface LoyaltyRepository {
    suspend fun getMyPoints(): Resource<LoyaltyPointsModel>
//    suspend fun getAvailablePoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
//    suspend fun getUsedPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
//    suspend fun getExpiredPoints(pageIndex: Int): Resource<List<PointHistoryItemModel>>
//    suspend fun getFaq(): Resource<List<FAQModel>?>
//    suspend fun redeemPoint(request: RedeemPointRequest) : Resource<RedeemPointModel>
//    suspend fun getLoyaltySegments(balance : String) : Resource<LoyaltySegmentsModel?>
}
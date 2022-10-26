package com.mnasat.nashmi.courier.data.finance.loyalty.data_source

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgesResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.AvailablePointsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.ExpiredPointsHistoryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.UsedPointsHistoryResponse
import javax.inject.Inject

class LoyaltyRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {
    suspend fun getMyPoints(): Resource<LoyaltyPointsResponseDto?> =
        remoteDataLayerOf {
            apiServices.getMyPoints()
        }.run()

    suspend fun getBadges(): Resource<BadgesResponse?> =
        remoteDataLayerOf {
            apiServices.getBadges()
        }.run()

    suspend fun redeemLoyaltyPoint(request: RedeemPointRequest): Resource<RedeemPointResponse?> =
        remoteDataLayerOf { apiServices.redeemLoyaltyPoint(request) }.run()


    suspend fun getLoyaltySegments(): Resource<RedeemOptionsResponse?> =
        remoteDataLayerOf { apiServices.getLoyaltyPointsSegments() }.run()

    suspend fun getAvailablePoints(pageIndex: Int): Resource<AvailablePointsResponse?> =
        remoteDataLayerOf { apiServices.getAvailablePoints(pageIndex) }.run()

    suspend fun getUsedPoints(pageIndex: Int): Resource<UsedPointsHistoryResponse?> =
        remoteDataLayerOf { apiServices.getUsedPoints(pageIndex) }.run()

    suspend fun getExpiredPoints(pageIndex: Int): Resource<ExpiredPointsHistoryResponse?> =
        remoteDataLayerOf { apiServices.getExpiredPoints(pageIndex) }.run()

}
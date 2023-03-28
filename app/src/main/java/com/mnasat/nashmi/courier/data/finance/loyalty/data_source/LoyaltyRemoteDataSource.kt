package com.mnasat.nashmi.courier.data.finance.loyalty.data_source

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgesResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.AvailablePointsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.ExpiredPointsHistoryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.LoyaltyFaqResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.UsedPointsHistoryResponse
import javax.inject.Inject

class LoyaltyRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {
    suspend fun getMyPoints(): NetworkResource<LoyaltyPointsResponseDto?> =
        remoteDataLayerOf {
            apiServices.getMyPoints()
        }.run()

    suspend fun getBadges(): NetworkResource<BadgesResponse?> =
        remoteDataLayerOf {
            apiServices.getBadges()
        }.run()

    suspend fun redeemLoyaltyPoint(request: RedeemPointRequest): NetworkResource<RedeemPointResponse?> =
        remoteDataLayerOf { apiServices.redeemLoyaltyPoint(request) }.run()


    suspend fun getLoyaltySegments(): NetworkResource<RedeemOptionsResponse?> =
        remoteDataLayerOf { apiServices.getLoyaltyPointsSegments() }.run()

    suspend fun getAvailablePoints(pageIndex: Int): NetworkResource<AvailablePointsResponse?> =
        remoteDataLayerOf { apiServices.getAvailablePoints(pageIndex) }.run()

    suspend fun getUsedPoints(pageIndex: Int): NetworkResource<UsedPointsHistoryResponse?> =
        remoteDataLayerOf { apiServices.getUsedPoints(pageIndex) }.run()

    suspend fun getExpiredPoints(pageIndex: Int): NetworkResource<ExpiredPointsHistoryResponse?> =
        remoteDataLayerOf { apiServices.getExpiredPoints(pageIndex) }.run()

    suspend fun getLoyaltyFaq(): NetworkResource<LoyaltyFaqResponse?> =
        remoteDataLayerOf { apiServices.getFAQ() }.run()

}
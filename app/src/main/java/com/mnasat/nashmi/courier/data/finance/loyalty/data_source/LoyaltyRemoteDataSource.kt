package com.mnasat.nashmi.courier.data.finance.loyalty.data_source

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgesResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.GetLoyaltySegmentResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointResponse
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


    suspend fun getLoyaltySegments(): Resource<GetLoyaltySegmentResponse?> =
        remoteDataLayerOf { apiServices.getLoyaltyPointsSegments() }.run()
}
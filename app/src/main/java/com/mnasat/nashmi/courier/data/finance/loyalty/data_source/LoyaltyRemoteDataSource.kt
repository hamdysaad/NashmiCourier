package com.mnasat.nashmi.courier.data.finance.loyalty.data_source

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import javax.inject.Inject

class LoyaltyRemoteDataSource @Inject constructor(
    private val apiServices: FinanceApiServices
) {
    suspend fun getMyPoints(): Resource<LoyaltyPointsResponseDto?> =
        remoteDataLayerOf {
            apiServices.getMyPoints()
        }.run()

}
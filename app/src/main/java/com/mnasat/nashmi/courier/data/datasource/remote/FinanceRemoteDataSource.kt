package com.mnasat.nashmi.courier.data.datasource.remote

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto

class FinanceRemoteDataSource(val apiServices: FinanceApiServices) {

    suspend fun getRewardsList(): Resource<GetRewardsListDto?> =
        remoteDataLayerOf { apiServices.getCourierRewardsList() }.run()


    suspend fun getRewardsProgress(): Resource<GetRewardProgressDto?> =
        remoteDataLayerOf { apiServices.getCourierRewardProgress() }.run()


}
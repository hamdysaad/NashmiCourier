package com.mnasat.nashmi.courier.data.datasource.remote

import com.shgardi.network.NetworkResource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto

class FinanceRemoteDataSource(val apiServices: FinanceApiServices) {

    suspend fun getRewardsList(): NetworkResource<GetRewardsListDto?> =
        remoteDataLayerOf { apiServices.getCourierRewardsList() }.run()


    suspend fun getRewardsProgress(): NetworkResource<GetRewardProgressDto?> =
        remoteDataLayerOf { apiServices.getCourierRewardProgress() }.run()


}
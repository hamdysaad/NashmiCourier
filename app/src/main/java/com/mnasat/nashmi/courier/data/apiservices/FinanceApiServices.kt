package com.mnasat.nashmi.courier.data.apiservices

import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.models.responses.GetWalletConfigurationResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.GET

interface FinanceApiServices {


    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_LIST))
    suspend fun getCourierRewardsList(): GetRewardsListDto

    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_PROGRESS))
    suspend fun getCourierRewardProgress(): GetRewardProgressDto

    /// get available wallet range
    @GET(ApiUrlsConstants.NPAY_SERVICE.plus(ApiUrlsConstants.WALLET_CONFIGURATIONS))
    fun getWalletChargingConfigurationsAsync(): Deferred<Response<GetWalletConfigurationResponse>>


}

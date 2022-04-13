package com.mnasat.nashmi.courier.data.apiservices

import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.models.responses.GetWalletConfigurationResponse
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface FinanceApiServices {


    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_LIST))
    suspend fun getCourierRewardsList(): GetRewardsListDto

    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_PROGRESS))
    suspend fun getCourierRewardProgress(): GetRewardProgressDto

    /// get available wallet range
    @GET(ApiUrlsConstants.NPAY_SERVICE.plus(ApiUrlsConstants.WALLET_CONFIGURATIONS))
    fun getWalletChargingConfigurationsAsync(): Deferred<Response<GetWalletConfigurationResponse>>

    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    suspend fun getWalletTransaction(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): TransactionHistoryResponse


}

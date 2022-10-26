package com.mnasat.nashmi.courier.data.finance.apiservices

import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.BankAccountsResponse
import com.mnasat.nashmi.courier.data.finance.bank_accounts.dto.primaryAccount.MakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgesResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.AvailablePointsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointResponse
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.primaryAccount.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.*
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.*
import com.mnasat.nashmi.courier.domain.models.responses.TransactionHistoryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.ExpiredPointsHistoryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.UsedPointsHistoryResponse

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

    @GET(ApiUrlsConstants.GET_BANK_ACCOUNT)
    suspend fun getBankAccount(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): BankAccountsResponse

    @POST(ApiUrlsConstants.SET_BANK_ACCOUNT_PRIMARY)
    suspend fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @HTTP(method = "DELETE", path = ApiUrlsConstants.DELETE_BANK_ACCOUNT, hasBody = true)
    suspend fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): MakeBankAsPrimaryResponse

    @GET("loyalty/api/1/CourierPointProgramPolicy/Balance")
    suspend fun getMyPoints(): LoyaltyPointsResponseDto

    @POST("loyalty/api/1/CourierPointProgramPolicy/RedeemRequest")
    suspend fun redeemLoyaltyPoint(@Body request: RedeemPointRequest): RedeemPointResponse

    @GET("loyalty/api/1/CourierRedeemOption/RedeemOptions")
    suspend fun getLoyaltyPointsSegments(): RedeemOptionsResponse

    @POST("loyalty/api/1/CourierPointProgramPolicy/CourierCategoryCurrent")
    suspend fun getBadges(): BadgesResponse

    @GET("loyalty/api/1/CourierPointProgramPolicy/CourierPointsSource")
    suspend fun getAvailablePoints(@Query("PageIndex") pageIndex: Int): AvailablePointsResponse

    @GET("loyalty/api/1/CourierPointProgramPolicy/ExchangeRequests")
    suspend fun getUsedPoints(@Query("PageIndex") pageIndex: Int): UsedPointsHistoryResponse

    @GET("loyalty/api/1/CourierPointProgramPolicy/CourierPointsExpired")
    suspend fun getExpiredPoints(@Query("PageIndex") pageIndex: Int): ExpiredPointsHistoryResponse

}

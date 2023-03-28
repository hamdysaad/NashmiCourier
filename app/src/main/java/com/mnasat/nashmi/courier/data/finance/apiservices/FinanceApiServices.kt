package com.mnasat.nashmi.courier.data.finance.apiservices

import com.mnasat.nashmi.courier.data.remote.ApiUrlsConstants
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.badges.BadgesResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.my_points.LoyaltyPointsResponseDto
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.AvailablePointsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemOptionsResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointResponse
import com.mnasat.nashmi.courier.domain.models.responses.*
import retrofit2.http.*
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.ExpiredPointsHistoryResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.LoyaltyFaqResponse
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.points_history.UsedPointsHistoryResponse

interface FinanceApiServices {


    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_LIST))
    suspend fun getCourierRewardsList(): GetRewardsListDto

    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_PROGRESS))
    suspend fun getCourierRewardProgress(): GetRewardProgressDto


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

    @GET("loyalty/api/1/PointsQuestions/Courier")
    suspend fun getFAQ(): LoyaltyFaqResponse

}

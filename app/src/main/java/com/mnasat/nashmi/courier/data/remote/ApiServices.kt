package com.mnasat.nashmi.courier.data.remote

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data.service.response.BaseApiResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.polygons.PolygonsResponse
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryDTO
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.OrderHistoryDetailsDTO
import com.mnasat.nashmi.courier.domain.models.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.domain.models.compensation.create.response.CreateCompensationResponse
import com.mnasat.nashmi.courier.domain.models.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.domain.models.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.domain.models.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.domain.models.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.domain.models.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.domain.models.requests.*
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.models.FinalOrderDet
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.*
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GuaranteeConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GetGovernmentResponse
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiServices {

    @Headers("Accept: multipart/form-data")
    @PUT("/identity/api/2.1/Account/Driver/Profile")
    fun updateProfileDriver(
        @Body files: RequestBody?
    ): LiveData<ApiResponse<String?>>

    @GET(ApiUrlsConstants.FAQ)
    fun faqAsync(): Deferred<BaseResponse<List<FaqResponse>>>


    @GET(ApiUrlsConstants.DRIVER_STATUS)
    fun getDriverStatusAsync(): Deferred<Response<GetDriverStatusResponse>>

    @GET(ApiUrlsConstants.IS_DRIVER_ACTIVE)
    fun isDriverActiveAsync(): Deferred<Response<GetIsActiveResponse>>


    @POST(ApiUrlsConstants.DRIVER_STATUS)
    fun postDriverStatusAsync(@Body driverStatusModel: ChangeDriverStatusModel): Deferred<Response<GetDriverStatusResponse>>


    @POST(ApiUrlsConstants.CHANGE_LANGUAGE)
    fun changeLanguageAsync(@Body request: LanguageRequest): Deferred<BaseResponse<LoginResponse>>


    @POST(ApiUrlsConstants.LOGOUT)
    fun logoutAsync(): Deferred<BaseResponse<Void>>

    @GET(ApiUrlsConstants.USER_ACTIVATION_STATUS)
    fun getDriverActivationStateAsync(): Deferred<BaseResponse<LoginResponse>>


    @POST(ApiUrlsConstants.COMPLAINS)
    fun complainsAsync(@Body complainsRequest: ComplainsRequest): Deferred<Response<GetComplainsResponse>>

    @POST(ApiUrlsConstants.SUGGEST)
    fun suggestAsync(@Body complainsRequest: ComplainsRequest): Deferred<Response<GetComplainsResponse>>

    @GET(ApiUrlsConstants.ORDERS_IDS)
    fun getOrdersIdAsync(): Deferred<Response<GetOrdersIdResponse>>

    @GET(ApiUrlsConstants.MY_ORDERS)
    fun getMyOrdersAsync(
        @Query("PageIndex") pageIndex: Int,
        @Query("PageSize") pageSize: Int
    ): Deferred<BaseResponse<MyOrdersResponse>>

    @GET(ApiUrlsConstants.MY_ORDERS)
    fun getMyOrdersPagined(
        @Query("PageIndex") pageIndex: Int,
        @Query("PageSize") pageSize: Int,
        @Query("IsHistory") IsHistory: Boolean,
    ): Deferred<Response<OrderHistoryDTO?>>


    @GET(ApiUrlsConstants.PROFILE)
    fun getProfileAsync(): Deferred<Response<GetProfileResponse?>>

    @GET(ApiUrlsConstants.CANCELLATION_REASONS)
    fun getCancellationReasonAsync(
        @Query("orderType") orderType: Int = 1,
        @Query("orderStatus") orderStatus: Int
    ): Deferred<Response<CancellationReasonResponse>>

    @POST(ApiUrlsConstants.RATE)
    fun rateUserAsync(@Body rateUserRequest: RateBody): Deferred<Response<RateUserResponse>>

    @GET(ApiUrlsConstants.LAST_UNRATED_ORDER)
    fun getLastUnratedOrderAsync(): Deferred<Response<LastUnratedResponse>>


    @GET(ApiUrlsConstants.CHAT)
    fun getChatsAsync(@Query("orderId") orderId: String): Deferred<Response<GetChatResponse>>


    @GET(ApiUrlsConstants.DRIVER_STATE)
    fun getDriverStateAsync(@Query("orderId") orderId: String): Deferred<Response<GetDriverOrderStatesResponse>>


    @GET("/notifications/api/1/Notification/Driver/Notifications")
    fun getNotificationsAsync(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): Deferred<Response<NotificationsResponse>>


    @GET("/location/api/1.1/SupportedLocation/AllPolygonsGeometry")
    fun getPolygonsGeometryAsync(): Deferred<Response<PolygonsResponse>>


    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    fun getTransactionHistoryAsync(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 100000
    ): Deferred<Response<TransactionHistoryResponse>>

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    fun claimMoneyAsync(@Body request: UserClaimRequest): Deferred<Response<GetUserClaimResponse>>

    @POST(ApiUrlsConstants.BANK_ACCOUNT)
    fun createBankAccountAsync(@Body request: CreateBankAccountRequest): Deferred<Response<CreateBankAccountResponse>>

    @GET(ApiUrlsConstants.GET_BANK_ACCOUNT)
    fun getBankAccountAsync(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 10
    ): Deferred<BaseResponse<BankAccountsResponse>>


    @POST(ApiUrlsConstants.SET_BANK_ACCOUNT_PRIMARY)
    fun setPrimaryBankAccountAsync(@Body request: SetBankAccAsPrimaryModel): Deferred<BaseResponse<MakeBankAsPrimaryResponse>>

    @HTTP(method = "DELETE", path = ApiUrlsConstants.DELETE_BANK_ACCOUNT, hasBody = true)
    fun deleteBankAccountAsync(@Body request: SetBankAccAsPrimaryModel): Deferred<BaseResponse<List<BanksList>?>>


    @GET(ApiUrlsConstants.GET_BANKS_LIST)
    fun getBanksListAsync(@QueryMap map: HashMap<String, Any>): Deferred<BaseResponse<List<BanksList>?>>


    @GET(ApiUrlsConstants.GET_COMPLAIN_REASONS)
    fun getComplainReasonsListAsync(@Query("orderType") orderType: Int): Deferred<Response<ComplainResponse?>>


    @GET("/complaint/api/1/ChatSupport/sessionMessages")
    fun getSupportChatAsync(@Query("ChatSessionId") ChatSessionId: String): Deferred<Response<SupportChatResponse>>


    @GET("/complaint/api/1/ChatSupport/newsessions")
    fun getChatSessionsAsync(): Deferred<BaseResponse<List<ChatSessionsResponse>?>>

    @POST("/complaint/api/1/ChatSupport/markasreaded")
    fun markAsReadAsync(@Body requestMessage: MarkMessageAsReadRequest): Deferred<Response<MarkMessageAsReadResponse>>


    @GET(ApiUrlsConstants.ORDERS_HIT_MAP)
    fun getOrdersHitMapAsync(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): Deferred<Response<GetOrdersHitMapResponse>>

    @GET(ApiUrlsConstants.GET_COMPENSATION_QUESTIONS)
    fun getCompensationQuestionsAsync(@Query("compensationType") type: Int = 1): Deferred<Response<GetCompensationQuestionsResponse>>

    @GET(ApiUrlsConstants.GET_MY_ORDERS_TODAY)
    fun getMyOrdersTodayAsync(): Deferred<Response<MyOrdersTodayResponse>>

    @GET(ApiUrlsConstants.GET_AVAILABLE_CURRENCIES)
    fun getAvailableCurrenciesAsync():
            Deferred<BaseResponse<List<CurrenciesResponse>?>>

    @GET(ApiUrlsConstants.CLAIM_REQUEST_TYPE)
    fun getAvailableClaimsAsync():
            Deferred<Response<AvailableClaimsResponse>>

    @GET(ApiUrlsConstants.GET_COMPENSATION_POLICIES)
    fun getCompensationsPoliciesAsync(): Deferred<Response<CompensationPoliciesResponse>>

    @GET(ApiUrlsConstants.GET_COMPENSATION_LIST)
    fun getCompensationsListAsync(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 10
    ): Deferred<Response<CompensationListResponse>>

    @GET(ApiUrlsConstants.GET_COMPENSATION_DETAILS)
    fun getCompensationDetailsAsync(@Path("id") id: String)
            : Deferred<Response<CompensationDetailsResponse>>


    @POST(ApiUrlsConstants.CREATE_COMPENSATION)
    fun createCompensationAsync(@Body request: CreateCompensationRequest)
            : Deferred<Response<CreateCompensationResponse>>

    @GET(ApiUrlsConstants.GENERAL_CONFIGURATION)
    fun getGeneralConfigurationAsync()
            : Deferred<Response<GetGeneralConfigurationResponse>>


    @GET(ApiUrlsConstants.GENERAL_CONFIGURATION)
    fun getGeneralConfigLD()
            : LiveData<ApiResponse<GetGeneralConfigurationResponse>>


    @GET(ApiUrlsConstants.NEW_RUNNING_ORDERS)
    fun getNewRunningOrdersAsync(): Deferred<Response<GetRunningOrdersResponse>>

    @GET(ApiUrlsConstants.DRIVER_AREA_CITY)
    suspend fun getDriverAreaCity(): DriverAreaCityResponse

    @GET(base.shgardi.basestructure.app_base.data.ApiUrls.REGIONS)
    fun getFinalRegions(): LiveData<ApiResponse<FinalRegionsResponse?>>

    @GET(base.shgardi.basestructure.app_base.data.ApiUrls.VALIDATE_NATIONAL_ID)
    fun validateNationalID(
        @Query("NationalId") NationalId: String? = null,
        @Query("UserTypeId") UserTypeId: Int = UserType.DRIVER
    ): LiveData<ApiResponse<NationalIdResponse?>>

    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetailsCall(@QueryMap map: HashMap<String, Any>): Call<OrderDetailsRes?>


    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetailsCallAsync(@QueryMap map: HashMap<String, Any>): Deferred<Response<OrderDetailsResponse?>>


    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsyncCall(@QueryMap map: LinkedHashMap<String, Any>): Call<OrderQueueResponse?>

    @GET(ApiUrlsConstants.OLD_ORDER_DETAILS)
    fun getOldOrdersDetails(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<GetOldOrderDetailsResponse?>>


    @GET(ApiUrlsConstants.DRIVER_STATE)
    fun getRunningOrderDetailsAsync(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<FinalOrderDet?>>

    @GET(ApiUrlsConstants.OLD_ORDER_DETAILS)
    suspend fun getOrderHistoryDetails(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): OrderHistoryDetailsDTO?

    @Headers("Accept: multipart/form-data")
    @PUT(ApiUrlsConstants.COURIER_DOCUMENTS)
    fun updateCourierDocumentsAsync(
        @Body documents: MultipartBody
    ): Deferred<Response<UpdateDocumentResponse?>>


    @GET(ApiUrlsConstants.COURIER_DOCUMENTS)
    fun getCourierDocumentsAsync(): Deferred<Response<UpdateDocumentResponse?>>

    @GET(ApiUrlsConstants.ORDER_RATE)
    fun getUserReviewsAsync(
        @Query("PageIndex") pageIndex: Int,
        @Query("PageSize") pageSize: Int,
        @Query("RatedUserId") RatedUserId: String,
        @Query("HasCommentsOnly") HasCommentsOnly: Boolean = true
    ): Deferred<Response<GetUserReviewsResponse?>>


    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_LIST))
    fun getCourierRewardsAsync(): Deferred<Response<GetRewardsListResponse?>>

    @GET(ApiUrlsConstants.LOYALITY_URL.plus(ApiUrlsConstants.GET_REWARD_PROGRESS))
    fun getCourierRewardProgressAsync(): Deferred<Response<GetRewardProgressResponse?>>

    /// get available wallet range
    @GET(ApiUrlsConstants.NPAY_SERVICE.plus(ApiUrlsConstants.WALLET_CONFIGURATIONS))
    fun getWalletChargingConfigurationsAsync(): Deferred<Response<GetWalletConfigurationResponse>>


    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getGovernments))
    fun getGovernmentsAsync(@Query("countryId") countryId: Int = 1): Deferred<Response<GetGovernmentResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getCites))
    fun getCitiesAsync(@Query("governorateId") governorateId: Int): Deferred<Response<GetCityResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getZones))
    fun getZonesAsync(@Query("cityId") cityId: Int): Deferred<Response<GetZonesResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getGuaranteeShifts))
    fun getGuaranteeShiftsAsync(@Query("zoneId") zoneId: Int): Deferred<Response<GetGuaranteeShiftResponse>>

    @POST(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.calculateShiftPrice))
    fun calculateShiftPriceAsync(@Body body: CalculateShiftBody): Deferred<Response<CalculateShiftResponse>>

    @POST(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.applyShift))
    fun applyGuaranteeShiftsAsync(@Body body: ApplyShiftBody): Deferred<Response<ApplyShiftResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getGuaranteeConfiguration))
    fun getGuaranteeConfiguration(): Deferred<Response<GuaranteeConfigurationResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getShifts))
    fun getPremiumShiftsAsync(): Deferred<Response<GetPremiumShiftsResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getZoneDetails))
    fun getZoneDetailsAsync(): Deferred<Response<GetZoneDetailsResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getRunningShift))
    fun getRunningShiftAsync(): Deferred<Response<GetRunningShiftResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.activeShifts))
    fun getActiveShiftsAsync(): Deferred<Response<GetActiveShiftResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.DriverShiftDetails))
    fun getShiftDetails(@Path("id") id: Int?): Deferred<Response<ShiftDetailsResponse>>

    @GET(ApiUrlsConstants.LOGISTICS_SERVICE.plus(ApiUrlsConstants.getShiftDetailsForDate))
    fun getShiftDetailsForDateAsync(@QueryMap map: HashMap<String, Any>): Deferred<Response<GetShiftDetailsForDateResponse>>


}

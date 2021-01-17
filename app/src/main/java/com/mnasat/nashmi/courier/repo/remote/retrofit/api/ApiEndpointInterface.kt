package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.base.authentication.completeProfile.model.regions.RegionsBaseResponse
import base.shgardi.basestructure.base.authentication.login.model.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import base.shgardi.basestructure.base.authentication.login.model.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import base.shgardi.basestructure.data_layer.ApiResponse
import com.mnasat.nashmi.courier.model.IntegrationSettings
import com.mnasat.nashmi.courier.model.appVersion.AppVersionResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel

import com.mnasat.nashmi.courier.model.auth.login_with_password.LoginWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordResponse
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberResponse
import com.mnasat.nashmi.courier.model.availableClaimResponse.AvailableClaimsResponse
import com.mnasat.nashmi.courier.model.balance.BalanceResponse
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.GetBankAccountsResponse
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryResponse
import com.mnasat.nashmi.courier.model.banks_list.BanksListResponse
import com.mnasat.nashmi.courier.model.cancellation_reason.CancellationReasonResponse
import com.mnasat.nashmi.courier.model.changePhone.ChangePhoneRequest
import com.mnasat.nashmi.courier.model.changePhone.ChangePhoneResponse
import com.mnasat.nashmi.courier.model.chat.GetChatResponse
import com.mnasat.nashmi.courier.model.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.model.compensation.create.response.CreateCompensationResponse
import com.mnasat.nashmi.courier.model.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.model.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.model.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.model.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.model.complain_reasons.ComplainReasonsResponse
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.model.complains.ComplainsResponse
import com.mnasat.nashmi.courier.model.complete_profile.CompleteProfileResponse
import com.mnasat.nashmi.courier.model.currency.AvailableCurrenciesResponse
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.model.faq.FaqResponse
import com.mnasat.nashmi.courier.model.fcm.FcmResponse
import com.mnasat.nashmi.courier.model.fcm_token_update.FcmModel
import com.mnasat.nashmi.courier.model.generalConfiguration.GeneralConfigurationResponse
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.isActiveResponse.IsActiveResponse
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.model.markAsRead.MarkAsReadRequest
import com.mnasat.nashmi.courier.model.markAsRead.MarkAsReadResponse
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import com.mnasat.nashmi.courier.model.newRunningOrders.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails
import com.mnasat.nashmi.courier.model.order_details.OrderDetailsResponse
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.model.orders_id.GetOrdersIdResponse
import com.mnasat.nashmi.courier.model.orders_per_day.OrdersPerDayResponse
import com.mnasat.nashmi.courier.model.orders_per_year.OrdersPerYearResponse
import com.mnasat.nashmi.courier.model.queue.OrderQueueResponse
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.refresh_token.RefreshTokenModel
import com.mnasat.nashmi.courier.model.runningOrders.RunningOrdersResponse
import com.mnasat.nashmi.courier.model.settingsResponse.SettingsResponse
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.model.userClaimResponse.UserClaimResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.ProfileResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.transaction.TransactionHistoryResponse
import com.mnasat.nashmi.model.chat_support.chat_sessions.ChatSessionsResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.Notifications.NotificationsResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.polygons.PolygonsResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken.RefreshTokenRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.refreshToken.RefreshTokenResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.supportChat.SupportChatResponse
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.Deferred
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiEndpointInterface {

    @POST(ApiUrls.COMPLETE_PROFILE)
    fun completeProfile(@Body completeProfileRequest: CompleteProfileRequest/*, @Header("Authorization") authHeader: String*/)
            : Call<CompleteProfileResponse>


    @GET(ApiUrls.FAQ)
    fun faq(): Call<FaqResponse>

    @GET(ApiUrls.DRIVER_STATUS)
    fun getDriverStatus(): Observable<Response<DriverStatusResponse>>

    @GET(ApiUrls.DRIVER_STATUS)
    fun getDriverStatusAsync(): Deferred<Response<DriverStatusResponse>>

    @GET(ApiUrls.IS_DRIVER_ACTIVE)
    fun isDriverActive(): Deferred<Response<IsActiveResponse>>

    @POST(ApiUrls.DRIVER_STATUS)
    fun postDriverStatus(@Body driverStatusModel: ChangeDriverStatusModel): Observable<Response<DriverStatusResponse>>

    @POST(ApiUrls.DRIVER_STATUS)
    fun postDriverStatusAsync(@Body driverStatusModel: ChangeDriverStatusModel): Deferred<Response<DriverStatusResponse>>

    @POST(ApiUrls.UPDATE_FCM_TOKEN)
    fun updateFcmToken(@Body fcmModel: FcmModel): Call<FcmResponse>

    @POST(ApiUrls.REFRESH_TOKEN)
    fun refreshToken(@Body refreshToken: RefreshTokenModel): Call<LoginResponse>

    @POST(ApiUrls.REFRESH_TOKEN)
    fun getRefreshTokenAsync(@Body refreshToken: RefreshTokenRequest): Deferred<Response<RefreshTokenResponse>>

    @POST(ApiUrls.REFRESH_TOKEN)
    fun refreshUserToken(@Body refreshToken: RefreshTokenModel): Observable<LoginResponse>


    @POST(ApiUrls.CHANGE_LANGUAGE)
    fun changeLanguage(@Body request: LanguageRequest): Single<Response<LoginResponse>>


    @GET(ApiUrls.ORDER_STATUS)
    fun getOrderStatus(): Observable<Response<GetOrderStatusResponse>>

    @GET("/common/api/1/Settings")
    fun getSettings(@Query("storeId") storeId: String = "",
                    @Query("type") type: Int = IntegrationSettings.CourierFixedDeliveryFees
    ): Deferred<Response<SettingsResponse>>
    /* @GET(ApiUrls.DRIVER_STATE)
     fun getDriverState(): Single<Response<GetDriverOrderStatesResponse>>*/

    @POST(ApiUrls.LOGOUT)
    fun logout(): Single<Response<Void>>

    @POST(ApiUrls.LOGIN)
    fun login(@Body loginRequest: LoginRequest): Call<LoginResponse>

    @GET(ApiUrls.USER_ACTIVATION_STATUS)
    fun getDriverActivationState(): Observable<Response<LoginResponse>>

    @GET(ApiUrls.REGIONS)
    fun getRegions(): Observable<Response<RegionsBaseResponse>>

    @GET("directions/json")
    fun getDirectionTo(
            @Url url: String
            , @Query("origin") origin: String
            , @Query("destination") destination: String
            , @Query("key") key: String)
            : Call<Direction>

    @GET("directions/json")
    fun getDirectionToAsync(
            @Url url: String
            , @Query("origin") origin: String
            , @Query("destination") destination: String
            , @Query("key") key: String)
            : Deferred<Response<Direction>>


    @POST(ApiUrls.COMPLAINS)
    fun complains(@Body complainsModel: ComplainsModel): Deferred<Response<ComplainsResponse>>

    @POST(ApiUrls.SUGGEST)
    fun suggest(@Body complainsModel: ComplainsModel): Deferred<Response<ComplainsResponse>>

    @GET(ApiUrls.ORDERS_IDS)
    fun getOrdersId(): Deferred<Response<GetOrdersIdResponse>>

    @GET(ApiUrls.MY_ORDERS)
    fun getMyOrders(@Query("PageIndex") pageIndex: Int, @Query("PageSize") pageSize: Int): Deferred<Response<MyOrdersResponse>>


    @GET(ApiUrls.PROFILE)
    fun getProfile(): Call<ProfileResponse>

    @GET(ApiUrls.CANCELLATION_REASONS)
    fun getCancellationReason(@Query("orderType") orderType: Int = 1,
                              @Query("orderStatus") orderStatus: Int): Deferred<Response<CancellationReasonResponse>>

    @POST(ApiUrls.RATE)
    fun rateUser(@Body rateUserModel: RateUserModel): Deferred<Response<RateUserResponse>>


    @GET(ApiUrls.CHAT)
    fun getChats(@Query("orderId") orderId: String): Deferred<Response<GetChatResponse>>

    @GET(ApiUrls.ORDERS_PER_YEAR)
    fun getOrdersPerYear(@Query("date") currentYear: String): Deferred<Response<OrdersPerYearResponse>>

    @GET(ApiUrls.ORDERS_PER_WEEK)
    fun getOrdersPerWeek(@Query("datefrom") dateFrom: String, @Query("dateto") dateTo: String): Deferred<Response<OrdersPerYearResponse>>

    @GET(ApiUrls.ORDERS_PER_DAY)
    fun getOrdersPerDay(@Query("CreatedDate") createdAt: String): Deferred<Response<OrdersPerDayResponse>>

    @GET(ApiUrls.ORDER_DETAILS)
    fun getOrdersDetails(@Query(ApiUrls.ORDER_ID) orderId: String): Deferred<Response<OrderDetailsResponse>>

    @GET(ApiUrls.OLD_ORDER_DETAILS)
    fun getOldOrdersDetails(@Query(ApiUrls.ORDER_ID) orderId: String): Deferred<Response<OldOrderDetails>>

    @GET(ApiUrls.DRIVER_STATE)
    fun getDriverStateAsync(@Query("orderId") orderId: String): Deferred<Response<GetDriverOrderStatesResponse>>


    @GET("/notifications/api/1/Notification/Driver/Notifications")
    fun getNotifications(@Query("PageIndex") PageIndex: Int,
                         @Query("PageSize") PageSize: Int
    ): Deferred<Response<NotificationsResponse>>


    @GET("/location/api/1.1/SupportedLocation/AllPolygonsGeometry")
    fun getPloygonsGeometry(): Deferred<Response<PolygonsResponse>>

    @GET("/location/api/1.1/SupportedLocation/AllPolygonsGeometry")
    fun getPolygonsGeometryAsync(): Deferred<Response<PolygonsResponse>>

    @GET(ApiUrls.BALANCE)
    fun getBalance(): Deferred<Response<BalanceResponse>>


    @POST("/identity/api/2.0/Account/CheckSession")
    fun checkSession(@Body request: CheckSessionRequest): Deferred<Response<CheckSessionResponse>>

    @GET("/common/api/1.0/MobileSupport/driver/androidversion")
    fun getAppVersion(): Deferred<Response<AppVersionResponse>>

    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    fun getTransactionHistory(
            @Query("PageIndex") PageIndex: Int = 1,
            @Query("PageSize") PageSize: Int = 100000
    ): Deferred<Response<TransactionHistoryResponse>>

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    fun claimMoney(@Body request: UserClaimRequest): Deferred<Response<UserClaimResponse>>

    @POST(ApiUrls.BANK_ACCOUNT)
    fun createBankAccount(@Body request: BankAccountModel): Observable<Response<CreateBankAccountResponse>>

    @GET(ApiUrls.GET_BANK_ACCOUNT)
    fun getBankAccount(@Query("PageIndex") PageIndex: Int = 1,
                       @Query("PageSize") PageSize: Int = 10): Observable<Response<GetBankAccountsResponse>>


    @PUT(ApiUrls.UPDATE_PERSONAL_PROFILE)
    fun updateProfile(@Body profileInfo: ProfileResponse.ProfileInfo)
            : Call<CompleteProfileResponse>

    @POST(ApiUrls.SET_BANK_ACCOUNT_PRIMARY)
    fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<SetBankAccAsPrimaryResponse>>

    @HTTP(method = "DELETE", path = ApiUrls.DELETE_BANK_ACCOUNT, hasBody = true)
    fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<BanksListResponse>>


    @GET(ApiUrls.GET_BANKS_LIST)
    fun getBanksList(@QueryMap map: HashMap<String, Any>): Observable<Response<BanksListResponse>>


    @GET(ApiUrls.GET_COMPLAIN_REASONS)
    fun getComplainReasonsList(@Query("orderType") orderType: Int): Observable<Response<ComplainReasonsResponse>>


    @GET("/complaint/api/1/ChatSupport/sessionMessages")
    fun getSupportChatAsync(@Query("ChatSessionId") ChatSessionId: String): Deferred<Response<SupportChatResponse>>


    @GET("/complaint/api/1/ChatSupport/newsessions")
    fun getChatSessions(): Observable<Response<ChatSessionsResponse>>

    @POST("/complaint/api/1/ChatSupport/markasreaded")
    fun markAsReadAsync(@Body request: MarkAsReadRequest): Deferred<Response<MarkAsReadResponse>>


    @POST(ApiUrls.SET_USER_PASSWORD)
    fun setUserPassword(@Body request: SetUserPasswordModel): Observable<Response<SetUserPasswordResponse>>


    @POST(ApiUrls.VALIDATE_PHONE_NUMBER)
    fun validatePhoneNumber(@Body request: ValidatePhoneNumberModel): Observable<Response<ValidatePhoneNumberResponse>>


    @POST(ApiUrls.CHANGE_PASSWORD)
    fun changePassword(@Body request: ChangeUserPasswordModel): Observable<Response<ChangePasswordResponse>>

    @POST(ApiUrls.LOGIN_WITH_PASSWORD)
    fun loginWithPassword(@Body request: LoginWithPasswordModel): Observable<Response<ChangePasswordResponse>>

    @POST(ApiUrls.CHECK_PHONE_NUMBER_WITH_PASSWORD)
    fun checkPhoneNumberWithPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<CheckPhoneNumberWithPasswordResponse>>

    @POST(ApiUrls.CHANGE_PHONE_NUMBER)
    fun changePhoneNumber(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<SetUserPasswordResponse>>


    @POST(ApiUrls.CHANGE_PHONE_NUMBER)
    fun newChangePhoneNumber(@Body request: ChangePhoneRequest): Observable<Response<ChangePhoneResponse>>

    @POST(ApiUrls.FORGET_PASSWORD)
    fun forgetPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<SetUserPasswordResponse>>

    @GET(ApiUrls.HAS_PASSWORD)
    fun checkHasPassword(): Observable<Response<CheckPhoneNumberWithPasswordResponse>>

    @GET(ApiUrls.ORDERS_HIT_MAP)
    fun getOrdersHitMapAsync(
            @Query("latitude") latitude: Double,
            @Query("longitude") longitude: Double): Deferred<Response<OrdersHitMapResponse>>

    @GET(ApiUrls.GET_COMPENSATION_QUESTIONS)
    fun getCompensationQuestionsAsync(@Query("compensationType") type: Int = 1): Deferred<Response<GetCompensationQuestionsResponse>>

    @GET(ApiUrls.GET_MY_ORDERS_TODAY)
    fun getMyOrdersTodayAsync(): Deferred<Response<MyOrdersTodayResponse>>

    @GET(ApiUrls.GET_AVAILABLE_CURRENCIES)
    fun getAvailableCurrenciesAsync():
            Deferred<Response<AvailableCurrenciesResponse>>

    @GET(ApiUrls.CLAIM_REQUEST_TYPE)
    fun getAvailableClaimsAsync():
            Deferred<Response<AvailableClaimsResponse>>

    @GET(ApiUrls.GET_COMPENSATION_POLICIES)
    fun getCompensationsPoliciesAsync(): Deferred<Response<CompensationPoliciesResponse>>

    @GET(ApiUrls.GET_COMPENSATION_LIST)
    fun getCompensationsListAsync(
            @Query("PageIndex") PageIndex: Int = 1,
            @Query("PageSize") PageSize: Int = 10
    ): Deferred<Response<CompensationListResponse>>

    @GET(ApiUrls.GET_COMPENSATION_DETAILS)
    fun getCompensationDetailsAsync(@Path("id") id: String)
            : Deferred<Response<CompensationDetailsResponse>>


    @POST(ApiUrls.CREATE_COMPENSATION)
    fun createCompensationAsync(@Body request: CreateCompensationRequest)
            : Deferred<Response<CreateCompensationResponse>>

    @GET(ApiUrls.GENERAL_CONFIGURATION)
    fun getGeneralConfigurationAsync()
            : Deferred<Response<GeneralConfigurationResponse>>

    @GET(ApiUrls.RUNNING_ORDERS)
    fun getRunningOrdersAsync()
            : Deferred<Response<RunningOrdersResponse>>


    @GET(ApiUrls.NEW_RUNNING_ORDERS)
    fun getNewRunningOrders()
            : Deferred<Response<NewRunningOrdersResponse>>

    @GET(ApiUrls.ORDER_QUEUE)
    fun getOrderQueueAsync(
            @Query("Location.Latitude") latitude: Double?,
            @Query("Location.Longitude") longitude: Double?,
            @Query("highestPrice") highestPrice: Boolean?)
            : Deferred<Response<OrderQueueResponse>>

    @POST("/identity/api/2.0/Account/CheckSession")
    fun checkSessionAsyncNew(@Body request: CheckSessionRequest): LiveData<ApiResponse<CheckSessionResponse>>

    @GET("/common/api/1.0/MobileSupport/user/androidversion")
    fun getAppVersionAsyncNew(): LiveData<ApiResponse<AppVersionResponse>>

    @GET("identity/api/2.0/Account/profile/HasPassword")
    fun checkHasPasswordAsyncNew(): LiveData<ApiResponse<CheckPhoneNumberWithPasswordResponse>>
}

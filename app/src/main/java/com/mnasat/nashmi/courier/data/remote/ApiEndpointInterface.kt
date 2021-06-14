package com.mnasat.nashmi.courier.data.remote

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.polygons.PolygonsResponse
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.model.auth.change_password.ChangePasswordResponse
import com.mnasat.nashmi.courier.model.auth.change_password.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.check_phone_with_password.CheckPhoneNumberWithPasswordResponse
import com.mnasat.nashmi.courier.model.auth.login_with_password.LoginWithPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordModel
import com.mnasat.nashmi.courier.model.auth.set_user_password.SetUserPasswordResponse
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.model.auth.validate_phone_number.ValidatePhoneNumberResponse
import com.mnasat.nashmi.courier.domain.models.responses.AvailableClaimsResponse
import com.mnasat.nashmi.courier.domain.models.responses.BalanceResponse
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.BankAccountModel
import com.mnasat.nashmi.courier.model.bank_account.create_bank_account.CreateBankAccountResponse
import com.mnasat.nashmi.courier.model.bank_account.get_bank_account.GetBankAccountsResponse
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.model.bank_account.set_bank_acc_primary.SetBankAccAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.models.responses.BanksListResponse
import com.mnasat.nashmi.courier.domain.models.responses.CancellationReasonResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangePhoneRequest
import com.mnasat.nashmi.courier.domain.models.responses.ChangePhoneResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetChatResponse
import com.mnasat.nashmi.courier.model.chat_support.chat_sessions.ChatSessionsResponse
import com.mnasat.nashmi.courier.model.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.model.compensation.create.response.CreateCompensationResponse
import com.mnasat.nashmi.courier.model.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.model.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.model.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.model.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.model.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.model.complain_reasons.ComplainReasonsResponse
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainsResponse
import com.mnasat.nashmi.courier.model.driver_has_order_or_not_response.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetFaqResponse
import com.mnasat.nashmi.courier.model.generalConfiguration.GeneralConfigurationResponse
import com.mnasat.nashmi.courier.model.get_order_status.GetOrderStatusResponse
import com.mnasat.nashmi.courier.model.isActiveResponse.IsActiveResponse
import com.mnasat.nashmi.courier.model.langauge.LanguageRequest
import com.mnasat.nashmi.courier.model.markAsRead.MarkAsReadRequest
import com.mnasat.nashmi.courier.model.markAsRead.MarkAsReadResponse
import com.mnasat.nashmi.courier.model.my_orders.MyOrdersResponse
import com.mnasat.nashmi.courier.model.newRunningOrders.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.model.ordersHitMap.OrdersHitMapResponse
import com.mnasat.nashmi.courier.model.orders_id.GetOrdersIdResponse
import com.mnasat.nashmi.courier.model.orders_per_day.OrdersPerDayResponse
import com.mnasat.nashmi.courier.model.orders_per_year.OrdersPerYearResponse
import com.mnasat.nashmi.courier.model.queue.OrderQueueResponse
import com.mnasat.nashmi.courier.model.rate.RateUserModel
import com.mnasat.nashmi.courier.model.rate.RateUserResponse
import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.model.userClaimResponse.UserClaimResponse
import com.mnasat.nashmi.courier.domain.models.responses.NotificationsResponse
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionRequest
import com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession.CheckSessionResponse
import com.mnasat.nashmi.courier.domain.models.responses.SupportChatResponse
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.Deferred
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface ApiEndpointInterface {


    @GET(ApiUrlsConstants.FAQ)
    fun faq(): Call<GetFaqResponse>


    @GET(ApiUrlsConstants.DRIVER_STATUS)
    fun getDriverStatusAsync(): Deferred<Response<DriverStatusResponse>>

    @GET(ApiUrlsConstants.IS_DRIVER_ACTIVE)
    fun isDriverActive(): Deferred<Response<IsActiveResponse>>


    @POST(ApiUrlsConstants.DRIVER_STATUS)
    fun postDriverStatusAsync(@Body driverStatusModel: ChangeDriverStatusModel): Deferred<Response<DriverStatusResponse>>


    @POST(ApiUrlsConstants.CHANGE_LANGUAGE)
    fun changeLanguage(@Body request: LanguageRequest): Single<Response<LoginResponse>>


    @GET(ApiUrlsConstants.ORDER_STATUS)
    fun getOrderStatus(): Observable<Response<GetOrderStatusResponse>>


    @POST(ApiUrlsConstants.LOGOUT)
    fun logout(): Single<Response<Void>>

    @GET(ApiUrlsConstants.USER_ACTIVATION_STATUS)
    fun getDriverActivationState(): Observable<Response<LoginResponse>>



    @POST(ApiUrlsConstants.COMPLAINS)
    fun complains(@Body complainsRequest: ComplainsRequest): Deferred<Response<GetComplainsResponse>>

    @POST(ApiUrlsConstants.SUGGEST)
    fun suggest(@Body complainsRequest: ComplainsRequest): Deferred<Response<GetComplainsResponse>>

    @GET(ApiUrlsConstants.ORDERS_IDS)
    fun getOrdersId(): Deferred<Response<GetOrdersIdResponse>>

    @GET(ApiUrlsConstants.MY_ORDERS)
    fun getMyOrders(
        @Query("PageIndex") pageIndex: Int,
        @Query("PageSize") pageSize: Int
    ): Deferred<Response<MyOrdersResponse>>


    @GET(ApiUrlsConstants.PROFILE)
    fun getProfile(): Call<ProfileResponse>

    @GET(ApiUrlsConstants.CANCELLATION_REASONS)
    fun getCancellationReason(
        @Query("orderType") orderType: Int = 1,
        @Query("orderStatus") orderStatus: Int
    ): Deferred<Response<CancellationReasonResponse>>

    @POST(ApiUrlsConstants.RATE)
    fun rateUser(@Body rateUserModel: RateUserModel): Deferred<Response<RateUserResponse>>


    @GET(ApiUrlsConstants.CHAT)
    fun getChats(@Query("orderId") orderId: String): Deferred<Response<GetChatResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_YEAR)
    fun getOrdersPerYear(@Query("date") currentYear: String): Deferred<Response<OrdersPerYearResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_WEEK)
    fun getOrdersPerWeek(
        @Query("datefrom") dateFrom: String,
        @Query("dateto") dateTo: String
    ): Deferred<Response<OrdersPerYearResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_DAY)
    fun getOrdersPerDay(@Query("CreatedDate") createdAt: String): Deferred<Response<OrdersPerDayResponse>>


    @GET(ApiUrlsConstants.DRIVER_STATE)
    fun getDriverStateAsync(@Query("orderId") orderId: String): Deferred<Response<GetDriverOrderStatesResponse>>


    @GET("/notifications/api/1/Notification/Driver/Notifications")
    fun getNotifications(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): Deferred<Response<NotificationsResponse>>


    @GET("/location/api/1.1/SupportedLocation/AllPolygonsGeometry")
    fun getPolygonsGeometryAsync(): Deferred<Response<PolygonsResponse>>

    @GET(ApiUrlsConstants.BALANCE)
    fun getBalance(): Deferred<Response<BalanceResponse>>


    @POST("/identity/api/2.0/Account/CheckSession")
    fun checkSession(@Body request: CheckSessionRequest): Deferred<Response<CheckSessionResponse>>


    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    fun getTransactionHistory(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 100000
    ): Deferred<Response<TransactionHistoryResponse>>

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    fun claimMoney(@Body request: UserClaimRequest): Deferred<Response<UserClaimResponse>>

    @POST(ApiUrlsConstants.BANK_ACCOUNT)
    fun createBankAccount(@Body request: BankAccountModel): Observable<Response<CreateBankAccountResponse>>

    @GET(ApiUrlsConstants.GET_BANK_ACCOUNT)
    fun getBankAccount(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 10
    ): Observable<Response<GetBankAccountsResponse>>



    @POST(ApiUrlsConstants.SET_BANK_ACCOUNT_PRIMARY)
    fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<SetBankAccAsPrimaryResponse>>

    @HTTP(method = "DELETE", path = ApiUrlsConstants.DELETE_BANK_ACCOUNT, hasBody = true)
    fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<BanksListResponse>>


    @GET(ApiUrlsConstants.GET_BANKS_LIST)
    fun getBanksList(@QueryMap map: HashMap<String, Any>): Observable<Response<BanksListResponse>>


    @GET(ApiUrlsConstants.GET_COMPLAIN_REASONS)
    fun getComplainReasonsList(@Query("orderType") orderType: Int): Observable<Response<ComplainReasonsResponse>>


    @GET("/complaint/api/1/ChatSupport/sessionMessages")
    fun getSupportChatAsync(@Query("ChatSessionId") ChatSessionId: String): Deferred<Response<SupportChatResponse>>


    @GET("/complaint/api/1/ChatSupport/newsessions")
    fun getChatSessions(): Observable<Response<ChatSessionsResponse>>

    @POST("/complaint/api/1/ChatSupport/markasreaded")
    fun markAsReadAsync(@Body request: MarkAsReadRequest): Deferred<Response<MarkAsReadResponse>>


    @POST(ApiUrlsConstants.SET_USER_PASSWORD)
    fun setUserPassword(@Body request: SetUserPasswordModel): Observable<Response<SetUserPasswordResponse>>


    @POST(ApiUrlsConstants.VALIDATE_PHONE_NUMBER)
    fun validatePhoneNumber(@Body request: ValidatePhoneNumberModel): Observable<Response<ValidatePhoneNumberResponse>>


    @POST(ApiUrlsConstants.CHANGE_PASSWORD)
    fun changePassword(@Body request: ChangeUserPasswordModel): Observable<Response<ChangePasswordResponse>>

    @POST(ApiUrlsConstants.LOGIN_WITH_PASSWORD)
    fun loginWithPassword(@Body request: LoginWithPasswordModel): Observable<Response<ChangePasswordResponse>>

    @POST(ApiUrlsConstants.CHECK_PHONE_NUMBER_WITH_PASSWORD)
    fun checkPhoneNumberWithPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<CheckPhoneNumberWithPasswordResponse>>

    @POST(ApiUrlsConstants.CHANGE_PHONE_NUMBER)
    fun changePhoneNumber(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<SetUserPasswordResponse>>


    @POST(ApiUrlsConstants.CHANGE_PHONE_NUMBER)
    fun newChangePhoneNumber(@Body request: ChangePhoneRequest): Observable<Response<ChangePhoneResponse>>

    @POST(ApiUrlsConstants.FORGET_PASSWORD)
    fun forgetPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<SetUserPasswordResponse>>

    @GET(ApiUrlsConstants.HAS_PASSWORD)
    fun checkHasPassword(): Observable<Response<CheckPhoneNumberWithPasswordResponse>>

    @GET(ApiUrlsConstants.ORDERS_HIT_MAP)
    fun getOrdersHitMapAsync(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double
    ): Deferred<Response<OrdersHitMapResponse>>

    @GET(ApiUrlsConstants.GET_COMPENSATION_QUESTIONS)
    fun getCompensationQuestionsAsync(@Query("compensationType") type: Int = 1): Deferred<Response<GetCompensationQuestionsResponse>>

    @GET(ApiUrlsConstants.GET_MY_ORDERS_TODAY)
    fun getMyOrdersTodayAsync(): Deferred<Response<MyOrdersTodayResponse>>

    @GET(ApiUrlsConstants.GET_AVAILABLE_CURRENCIES)
    fun getAvailableCurrenciesAsync():
            Deferred<Response<AvailableCurrenciesResponse>>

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
            : Deferred<Response<GeneralConfigurationResponse>>


    @GET(ApiUrlsConstants.NEW_RUNNING_ORDERS)
    fun getNewRunningOrders()
            : Deferred<Response<NewRunningOrdersResponse>>

    @GET(ApiUrlsConstants.ORDER_QUEUE)
    fun getOrderQueueAsync(
        @Query("Location.Latitude") latitude: Double?,
        @Query("Location.Longitude") longitude: Double?,
        @Query("highestPrice") highestPrice: Boolean?
    )
            : Deferred<Response<OrderQueueResponse>>

    @GET(ApiUrlsConstants.NEW_RUNNING_ORDERS)
    fun getNewRunningOrdersLD(): LiveData<ApiResponse<NewRunningOrdersResponse?>>

    @GET(ApiUrlsConstants.DRIVER_AREA_CITY)
    fun getDriverAreaCity(): LiveData<ApiResponse<DriverAreaCityResponse?>>

}

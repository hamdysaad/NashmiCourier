package com.mnasat.nashmi.courier.data.remote

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.polygons.PolygonsResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangePhoneRequest
import com.mnasat.nashmi.courier.domain.models.requests.ComplainsRequest
import com.mnasat.nashmi.courier.domain.models.requests.RateUserRequest
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.domain.models.responses.GetChangePasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeUserPasswordModel
import com.mnasat.nashmi.courier.domain.models.requests.CheckPhoneNumberWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.responses.GetCheckPhoneNumberWithPasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.LoginWithPasswordModel
import com.mnasat.nashmi.courier.domain.models.requests.SetUserPasswordModel
import com.mnasat.nashmi.courier.domain.models.responses.GetSetUserPasswordResponse
import com.mnasat.nashmi.courier.domain.models.requests.ValidatePhoneNumberModel
import com.mnasat.nashmi.courier.domain.models.responses.GetValidatePhoneNumberResponse
import com.mnasat.nashmi.courier.domain.models.requests.CreateBankAccountRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetCreateBankAccountResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetBankAccountsResponse
import com.mnasat.nashmi.courier.domain.models.requests.SetBankAccAsPrimaryModel
import com.mnasat.nashmi.courier.domain.models.responses.GetMakeBankAsPrimaryResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetChatSessionsResponse
import com.mnasat.nashmi.courier.domain.models.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.domain.models.compensation.create.response.CreateCompensationResponse
import com.mnasat.nashmi.courier.domain.models.compensation.details.CompensationDetailsResponse
import com.mnasat.nashmi.courier.domain.models.compensation.list.CompensationListResponse
import com.mnasat.nashmi.courier.domain.models.compensation.myOrdersToday.MyOrdersTodayResponse
import com.mnasat.nashmi.courier.domain.models.compensation.policy.CompensationPoliciesResponse
import com.mnasat.nashmi.courier.domain.models.compensation.questions.GetCompensationQuestionsResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetComplainReasonsResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverOrderStatesResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetIsActiveResponse
import com.mnasat.nashmi.courier.domain.models.requests.LanguageRequest
import com.mnasat.nashmi.courier.domain.models.requests.MarkMessageAsReadRequest
import com.mnasat.nashmi.courier.domain.models.responses.MarkMessageAsReadResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetMyOrdersResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetNewRunningOrdersResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersHitMapResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersIdResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersPerDayResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersPerYearResponse
import com.mnasat.nashmi.courier.domain.models.requests.CheckSessionRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetCheckSessionResponse
import com.mnasat.nashmi.courier.presentation.models.FinalOrderDet
import io.reactivex.Observable
import io.reactivex.Single
import kotlinx.coroutines.Deferred
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*
import java.util.LinkedHashMap

interface ApiEndpointInterface {


    @GET(ApiUrlsConstants.FAQ)
    fun faq(): Call<GetFaqResponse>


    @GET(ApiUrlsConstants.DRIVER_STATUS)
    fun getDriverStatusAsync(): Deferred<Response<GetDriverStatusResponse>>

    @GET(ApiUrlsConstants.IS_DRIVER_ACTIVE)
    fun isDriverActive(): Deferred<Response<GetIsActiveResponse>>


    @POST(ApiUrlsConstants.DRIVER_STATUS)
    fun postDriverStatusAsync(@Body driverStatusModel: ChangeDriverStatusModel): Deferred<Response<GetDriverStatusResponse>>


    @POST(ApiUrlsConstants.CHANGE_LANGUAGE)
    fun changeLanguage(@Body request: LanguageRequest): Single<Response<LoginResponse>>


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
    ): Deferred<Response<GetMyOrdersResponse>>


    @GET(ApiUrlsConstants.PROFILE)
    fun getProfile(): Call<ProfileResponse>

    @GET(ApiUrlsConstants.CANCELLATION_REASONS)
    fun getCancellationReason(
        @Query("orderType") orderType: Int = 1,
        @Query("orderStatus") orderStatus: Int
    ): Deferred<Response<CancellationReasonResponse>>

    @POST(ApiUrlsConstants.RATE)
    fun rateUser(@Body rateUserRequest: RateUserRequest): Deferred<Response<RateUserResponse>>


    @GET(ApiUrlsConstants.CHAT)
    fun getChats(@Query("orderId") orderId: String): Deferred<Response<GetChatResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_YEAR)
    fun getOrdersPerYear(@Query("date") currentYear: String): Deferred<Response<GetOrdersPerYearResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_WEEK)
    fun getOrdersPerWeek(
        @Query("datefrom") dateFrom: String,
        @Query("dateto") dateTo: String
    ): Deferred<Response<GetOrdersPerYearResponse>>

    @GET(ApiUrlsConstants.ORDERS_PER_DAY)
    fun getOrdersPerDay(@Query("CreatedDate") createdAt: String): Deferred<Response<GetOrdersPerDayResponse>>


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
    fun getBalance(): Deferred<BaseResponse<Balance>>


    @POST("/identity/api/2.0/Account/CheckSession")
    fun checkSession(@Body request: CheckSessionRequest): Deferred<Response<GetCheckSessionResponse>>


    @GET("/nwallet/api/1/NWallet/TransactionsByYearMonth")
    fun getTransactionHistory(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 100000
    ): Deferred<Response<TransactionHistoryResponse>>

    @POST("payments/api/1/BalanceClaim/UserClaimRequest")
    fun claimMoney(@Body request: UserClaimRequest): Deferred<Response<GetUserClaimResponse>>

    @POST(ApiUrlsConstants.BANK_ACCOUNT)
    fun createBankAccount(@Body request: CreateBankAccountRequest): Observable<Response<GetCreateBankAccountResponse>>

    @GET(ApiUrlsConstants.GET_BANK_ACCOUNT)
    fun getBankAccount(
        @Query("PageIndex") PageIndex: Int = 1,
        @Query("PageSize") PageSize: Int = 10
    ): Observable<Response<GetBankAccountsResponse>>


    @POST(ApiUrlsConstants.SET_BANK_ACCOUNT_PRIMARY)
    fun setPrimaryBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<GetMakeBankAsPrimaryResponse>>

    @HTTP(method = "DELETE", path = ApiUrlsConstants.DELETE_BANK_ACCOUNT, hasBody = true)
    fun deleteBankAccount(@Body request: SetBankAccAsPrimaryModel): Observable<Response<BanksListResponse>>


    @GET(ApiUrlsConstants.GET_BANKS_LIST)
    fun getBanksList(@QueryMap map: HashMap<String, Any>): Observable<Response<BanksListResponse>>


    @GET(ApiUrlsConstants.GET_COMPLAIN_REASONS)
    fun getComplainReasonsList(@Query("orderType") orderType: Int): Observable<Response<GetComplainReasonsResponse>>


    @GET("/complaint/api/1/ChatSupport/sessionMessages")
    fun getSupportChatAsync(@Query("ChatSessionId") ChatSessionId: String): Deferred<Response<SupportChatResponse>>


    @GET("/complaint/api/1/ChatSupport/newsessions")
    fun getChatSessions(): Observable<Response<GetChatSessionsResponse>>

    @POST("/complaint/api/1/ChatSupport/markasreaded")
    fun markAsReadAsync(@Body requestMessage: MarkMessageAsReadRequest): Deferred<Response<MarkMessageAsReadResponse>>


    @POST(ApiUrlsConstants.SET_USER_PASSWORD)
    fun setUserPassword(@Body request: SetUserPasswordModel): Observable<Response<GetSetUserPasswordResponse>>


    @POST(ApiUrlsConstants.VALIDATE_PHONE_NUMBER)
    fun validatePhoneNumber(@Body request: ValidatePhoneNumberModel): Observable<Response<GetValidatePhoneNumberResponse>>


    @POST(ApiUrlsConstants.CHANGE_PASSWORD)
    fun changePassword(@Body request: ChangeUserPasswordModel): Observable<Response<GetChangePasswordResponse>>

    @POST(ApiUrlsConstants.LOGIN_WITH_PASSWORD)
    fun loginWithPassword(@Body request: LoginWithPasswordModel): Observable<Response<GetChangePasswordResponse>>

    @POST(ApiUrlsConstants.CHECK_PHONE_NUMBER_WITH_PASSWORD)
    fun checkPhoneNumberWithPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<GetCheckPhoneNumberWithPasswordResponse>>

    @POST(ApiUrlsConstants.CHANGE_PHONE_NUMBER)
    fun changePhoneNumber(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<GetSetUserPasswordResponse>>


    @POST(ApiUrlsConstants.CHANGE_PHONE_NUMBER)
    fun newChangePhoneNumber(@Body request: ChangePhoneRequest): Observable<Response<ChangePhoneResponse>>

    @POST(ApiUrlsConstants.FORGET_PASSWORD)
    fun forgetPassword(@Body request: CheckPhoneNumberWithPasswordModel): Observable<Response<GetSetUserPasswordResponse>>

    @GET(ApiUrlsConstants.HAS_PASSWORD)
    fun checkHasPassword(): Observable<Response<GetCheckPhoneNumberWithPasswordResponse>>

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
            : Deferred<Response<GetGeneralConfigurationResponse>>


    @GET(ApiUrlsConstants.NEW_RUNNING_ORDERS)
    fun getNewRunningOrders()
            : Deferred<Response<GetNewRunningOrdersResponse>>

    @GET(ApiUrlsConstants.NEW_RUNNING_ORDERS)
    fun getNewRunningOrdersLD(): LiveData<ApiResponse<GetNewRunningOrdersResponse?>>

    @GET(ApiUrlsConstants.DRIVER_AREA_CITY)
    fun getDriverAreaCity(): LiveData<ApiResponse<DriverAreaCityResponse?>>

    @GET(base.shgardi.basestructure.App_base.data.ApiUrls.REGIONS)
    fun getFinalRegions(): LiveData<ApiResponse<FinalRegionsResponse?>>

    @GET(base.shgardi.basestructure.App_base.data.ApiUrls.VALIDATE_NATIONAL_ID)
    fun validateNationalID(@Query("NationalId") NationalId: String? = null,
                           @Query("UserTypeId") UserTypeId: Int = UserType.DRIVER): LiveData<ApiResponse<NationalIdResponse?>>

    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetailsCall(@QueryMap map: java.util.HashMap<String, Any>): retrofit2.Call<OrderDetailsRes?>


    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsyncCall(@QueryMap map: LinkedHashMap<String, Any>): retrofit2.Call<OrderQueueResponse?>

    @GET(ApiUrlsConstants.OLD_ORDER_DETAILS)
    fun getOldOrdersDetails(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<GetOldOrderDetailsResponse?>>


    @GET(ApiUrlsConstants.DRIVER_STATE)
    fun getRunningOrderDetailsAsync(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<FinalOrderDet?>>


}

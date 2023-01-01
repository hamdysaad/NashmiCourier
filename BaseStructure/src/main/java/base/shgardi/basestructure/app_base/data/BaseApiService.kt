package base.shgardi.basestructure.app_base.data

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.app_base.WalletValueRes
import base.shgardi.basestructure.data.chat.responses.ChatListResponse
import base.shgardi.basestructure.data.chat.responses.LastMessageSentResponse
import base.shgardi.basestructure.data.chat.responses.ListOfUnreadMessagesResponse
import base.shgardi.basestructure.data.general_config.GeneralConfigurationResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.DriverAreaCityResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.RegionsResponse
import base.shgardi.basestructure.data.polygons.PolygonsResponse
import base.shgardi.basestructure.data.service.api.ApiUrlsConstants
import base.shgardi.basestructure.data.service.requests.PaymentRequestDto
import base.shgardi.basestructure.data.service.response.*
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.models.request.RateOrderRequest
import base.shgardi.basestructure.data_layer.models.response.*
import base.shgardi.basestructure.data_layer.models.response.rate.*
import base.shgardi.basestructure.domain.entities.CancelPaymentRequest
import base.shgardi.basestructure.domain.entities.CancelPaymentResponse
import base.shgardi.basestructure.online_payment.CheckPaymentResultRes
import base.shgardi.basestructure.online_payment.CheckoutIdRes
import base.shgardi.basestructure.wallet.WalletValueDto
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.*


interface BaseApiService {
    //------------------------------

    @GET(ApiUrls.V1_APP_VERSION)
    suspend fun getAppVersion(
        @Path("userType") userType: String,
        @Path("deviceType") deviceType: String
    ): AppVersionResponse


    //-------- Courier related apis----------

    @GET(ApiUrls.DRIVER_AREA_CITY)
    suspend fun getDriverAreaCity(): DriverAreaCityResponse

    @GET(ApiUrls.REGIONS)
    suspend fun getRegions(): RegionsResponse

    //------------------------------


    @GET("common/api/1/GeneralConfiguration/GeneralConfigurationMobile")
    suspend fun getGeneralConfiguration(): GeneralConfigurationResponse?

    @GET("/location/api/1.1/SupportedLocation/AllPolygonsGeometry")
    suspend fun getPolygons(): PolygonsResponse?

    @POST("npay/api/1/Checkout/ProviderCheckout")
    fun fetchCheckoutId(@Body map: HashMap<String, Any>): Deferred<Response<CheckoutIdRes?>>

    @GET("npay/api/1/Checkout/PaymentNotify")
    fun checkPaymentResult(@QueryMap map: HashMap<String, Any>): Deferred<Response<CheckPaymentResultRes?>>

    @POST("npay/api/1/Checkout/PaymentCancel")
    suspend fun cancelPayment(@Body cancelPaymentRequest: CancelPaymentRequest): CancelPaymentResponse?

    @GET("/nwallet/api/1/NWallet")
    fun getWalletValue(): Deferred<Response<WalletValueRes?>>

    @GET("/nwallet/api/1/NWallet")
    suspend fun getWalletValueV2(): WalletValueDto?

    //// make all payment operations (charge wallet , payment online and payment wallet
    @POST("/npay/api/1/Checkout/Pay")
    suspend fun paymentOnLine(@Body paymentRequest: PaymentRequestDto): PaymentResponseDto?


    @GET("/common/api/1.0/MobileSupport/driver/androidversion")
    fun getAppVersion(): LiveData<ApiResponse<AppVersionResponse?>>

    @GET(ApiUrlsConstants.CHATAPI)
    fun getChatsListAsync(@Query("orderId") orderId: String): Deferred<Response<ChatListResponse>>


    @GET(ApiUrlsConstants.LASTMESAAGE)
    fun getLastChatMessageAsync(@Query("orderId") orderId: String): Deferred<Response<LastMessageSentResponse>>

    @POST(ApiUrlsConstants.GET_LIST_OF_UNREAD_MESSAGES_COUNT)
    fun getListOfOrderUnreadMessagesCount(@Body ids: List<String>): Deferred<Response<ListOfUnreadMessagesResponse>>


    //Notifications
    @GET("notifications/api/1/Notification/User/UserNotificationsCount")
    suspend fun getUnreadNotificationsCount(): Response<BaseApiResponse<UnreadNotificationsCountResponse>>

    @GET("/notifications/api/1.1/Notification/UserNotifications")
    suspend fun getUserNotifications(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): Response<BaseApiResponse<UserNotificationsResponse>>

    @PUT("notifications/api/1/Notification/SetReadedNotificationsMessage")
    suspend fun setNotificationReadAsync(): Response<BaseApiResponse<Any>>

    @PUT("notifications/api/1/Notification/SetReadedInboxMessage")
    suspend fun setInboxReadAsync(): Response<BaseApiResponse<Any>>

    @GET("/notifications/api/1/Notification/InboxMessages")
    suspend fun getInbox(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): Response<BaseApiResponse<InboxResponse>>

    @GET("/notifications/api/1/Notification/Driver/Notifications")
    suspend fun getCourierNotificationsAsync(
        @Query("PageIndex") PageIndex: Int,
        @Query("PageSize") PageSize: Int
    ): Response<BaseApiResponse<CourierNotificationsResponse>>

    @GET("rating/api/1/RatingProperty/Active")
    suspend fun getRatingTags(): RateTagsResponse

    @POST("/rating/api/1.1/OrderRating/orderrate")
    suspend fun rateOrder(@Body request: RateOrderRequest): RateOrderResponse

    @GET(LAST_UNRATED_ORDER)
    suspend fun getLastUnratedOrder(): LastUnratedOrderResponse

    @JvmSuppressWildcards
    @GET("rating/api/1/OrderRating/GetOrderRatingReviews")
    suspend fun getUserReviews(@QueryMap map: Map<String, Any>): UserReviewsResponse

    @GET("rating/api/1/OrderRating/userrating")
    suspend fun getUserRate(@Query("userId") userId: String): UserRateResponse

    /////// wallet Transfer ///
    @GET("payments/api/1/WalletMoneyTransfers/configurations")
    suspend fun getMoneyTransferConfigurations(): MoneyTransferConfigurationsListDto

    @POST("payments/api/1/WalletMoneyTransfers/Request")
    suspend fun addWalletTransferRequest(@Body request: WalletTransferRequest): AddWalletTransferRequestDto


    companion object {
        const val LAST_UNRATED_ORDER = "rating/api/1.3/OrderRating/LastUnratedOrder"
    }
}
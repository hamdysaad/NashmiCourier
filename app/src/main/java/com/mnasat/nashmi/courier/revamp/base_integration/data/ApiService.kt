package com.mnasat.nashmi.courier.revamp.base_integration.data

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import com.mnasat.nashmi.courier.model.settingsResponse.SettingsResponse
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueResponse
import com.mnasat.nashmi.courier.revamp.order.OrderDetailsRes
import kotlinx.coroutines.Deferred
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.QueryMap


interface ApiService {


    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetails(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderDetailsRes?>>


    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsync(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderQueueResponse?>>


//    @POST("npay/api/1/Checkout/ProviderCheckout")
//    fun fetchCheckoutId(@Body map: HashMap<String, Any>): LiveData<ApiResponse<CheckoutIdRes?>>
//
//    @GET("npay/api/1/Checkout/PaymentNotify")
//    fun checkPaymentResult(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<CheckPaymentResultRes?>>
//
//
//    @GET("/nwallet/api/1/NWallet")
//    fun getWalletValue(): LiveData<ApiResponse<WalletValueRes?>>
//
//    @POST("ordering/api/1/orders/order/UserPaymentMethod")
//    fun postPaymentMethod(@Body map: HashMap<String, Any?>): LiveData<ApiResponse<PaymentMethodRes?>>
//
//    @POST("ordering/api/1/orders/order/UserPaid")
//    fun userPaid(@Body map: HashMap<String, Any?>): LiveData<ApiResponse<UserPaidRes?>>
//
//    @GET("payments/api/1/PaymentSetting/PaymentType")
//    fun getAvailableMethod(): LiveData<ApiResponse<AvailableMethodRes?>>
//
//    fun createOrderRequest(@Body request: CreateOrderRequest): LiveData<ApiResponse<CreateOrderResponse?>>
//
//    @GET("/ordering/api/1/Orders/User/State")
//    fun getOrderStateAsync(@Query("orderId") orderId: String = ""):  LiveData<ApiResponse<OrderStateResponse?>>
//
//    @GET("ordering/api/1/Orders/DriverLocations")
//    fun getNearestDriversAsync(@Query("orderId") orderId: String): LiveData<ApiResponse<NearstDriversResponse?>>
}
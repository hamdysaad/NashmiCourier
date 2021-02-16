package com.mnasat.nashmi.courier.revamp.base_integration.data

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import com.mnasat.nashmi.courier.model.old_order_details.OldOrderDetails
import com.mnasat.nashmi.courier.newInvoice.model.FinalOrderDet
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueResponse
import com.mnasat.nashmi.courier.revamp.order.OrderDetailsRes
import com.squareup.okhttp.Call
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.QueryMap
import java.util.LinkedHashMap


interface ApiService {


    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetails(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderDetailsRes?>>

    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetailsCall(@QueryMap map: java.util.HashMap<String, Any>): retrofit2.Call<OrderDetailsRes?>



    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsync(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderQueueResponse?>>

    @GET(ApiUrls.OLD_ORDER_DETAILS)
    fun getOldOrdersDetails(@Query(ApiUrls.ORDER_ID) orderId: String): LiveData<ApiResponse<OldOrderDetails?>>

    @GET(ApiUrls.DRIVER_STATE)
    fun getDriverStateAsync(@Query(ApiUrls.ORDER_ID) orderId: String): LiveData<ApiResponse<FinalOrderDet?>>


    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsyncCall(@QueryMap map: LinkedHashMap<String, Any>): retrofit2.Call<OrderQueueResponse?>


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
package com.mnasat.nashmi.courier.data.remote

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App_base.LoginResponse
import base.shgardi.basestructure.base.authentication.completeProfile.model.CompleteProfileResponse
import base.shgardi.basestructure.base.authentication.login.UserType
import base.shgardi.basestructure.data_layer.ApiResponse
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.domain.models.responses.GetOldOrderDetailsResponse
import com.mnasat.nashmi.courier.presentation.models.FinalOrderDet
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*
import java.util.*


interface ApiService {

    @GET(base.shgardi.basestructure.App_base.data.ApiUrls.REGIONS)
    fun getFinalRegions(): LiveData<ApiResponse<FinalRegionsResponse?>>
    @GET(ApiUrlsConstants.DRIVER_AREA_CITY)
    fun getDriverAreaCity(): LiveData<ApiResponse<DriverAreaCityResponse?>>

    @GET(base.shgardi.basestructure.App_base.data.ApiUrls.VALIDATE_NATIONAL_ID)
    fun validateNationalID(@Query("NationalId") NationalId: String? = null,
                           @Query("UserTypeId") UserTypeId: Int = UserType.DRIVER): LiveData<ApiResponse<NationalIdResponse?>>

    @Headers("Accept: multipart/form-data")
    @POST("/identity/api/2.1/Account/Driver/Profile")
    fun completeProfileDriver(
            @Body files: RequestBody?
    ): LiveData<ApiResponse<CompleteProfileResponse?>>

    @GET(base.shgardi.basestructure.App_base.data.ApiUrls.USER_ACTIVATION_STATUS)
    fun getDriverActivationState(): LiveData<Response<LoginResponse>>

    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetails(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderDetailsRes?>>

    @GET("ordering/api/1/Orders/Driver/State")
    fun getOrderDetailsCall(@QueryMap map: java.util.HashMap<String, Any>): retrofit2.Call<OrderDetailsRes?>



    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsync(@QueryMap map: HashMap<String, Any>): LiveData<ApiResponse<OrderQueueResponse?>>

    @GET(ApiUrlsConstants.OLD_ORDER_DETAILS)
    fun getOldOrdersDetails(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<GetOldOrderDetailsResponse?>>

    @GET(ApiUrlsConstants.DRIVER_STATE)
    fun getDriverStateAsync(@Query(ApiUrlsConstants.ORDER_ID) orderId: String): LiveData<ApiResponse<FinalOrderDet?>>


    @GET("ordering/api/1/Orders/OrderQueue")
    fun getOrderQueueAsyncCall(@QueryMap map: LinkedHashMap<String, Any>): retrofit2.Call<OrderQueueResponse?>
}
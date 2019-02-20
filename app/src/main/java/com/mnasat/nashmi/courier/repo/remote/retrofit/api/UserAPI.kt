package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST


interface UserAPI {

    @POST("identity/api/2.0/Account/login")
    fun login(@Body loginRequest: LoginRequest): Call<LoginResponse>

    @POST(ApiUrls.COMPLETE_PROFILE)
        fun completeProfile(@Body completeProfileRequest: CompleteProfileRequest, @Header("Authorization") authHeader: String)
            : Call<BaseResponse>


    @GET("/identity/api/2.0/Account/profile")
    fun getProfile(@Header("Authorization") authHeader: String)
            : Call<ProfileResponse>

    @POST("/identity/api/2.0/Account/profile")
    fun updateProfile(@Body profileInfo: ProfileResponse.ProfileInfo, @Header("Authorization") authHeader: String)
            : Call<BaseResponse>
}
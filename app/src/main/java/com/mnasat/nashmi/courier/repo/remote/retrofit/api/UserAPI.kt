package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.BaseResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.CompleteProfileRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.LoginResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST


interface UserAPI {

    @POST("api/2.0/Account/login")
    fun login(@Body loginRequest: LoginRequest): Call<LoginResponse>

    @POST(ApiUrls.COMPLETE_PROFILE)
        fun completeProfile(@Body completeProfileRequest: CompleteProfileRequest, @Header("Authorization") authHeader: String)
            : Call<BaseResponse>

}
package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.repo.remote.retrofit.dto.HomeResponse
import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface StoreAPI {

    @GET("/catalog/api/1.0/store/stores")
    fun loadStores(
            @Query("pageIndex") pageIndex: Int,
            @Query("pageSize") pageSize: Int,
            @Query("latitude") latitude: Double,
            @Query("longitude") longitude: Double,
            @Header("Accept-Language") langHeader: String)
            : Call<HomeResponse>
}
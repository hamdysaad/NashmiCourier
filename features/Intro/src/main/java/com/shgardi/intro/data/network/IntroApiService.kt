package com.shgardi.intro.data.network

import com.shgardi.intro.data.models.IntroResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface IntroApiService {
    @GET("complaint/api/1/IntroPage/GetIntroPages")
    suspend fun getIntroPages(): IntroResponse
}
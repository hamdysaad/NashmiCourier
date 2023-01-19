package com.shgardi.intro.data.network

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.network.AppBaseResponse
import retrofit2.http.GET
import retrofit2.http.POST

interface IntroApiService {
    @GET("complaint/api/1/IntroPage/GetIntroPages")
    suspend fun getIntroPages(): IntroResponse

    @POST("identity/api/2/Account/ChangeIsWatchedIntro")
    suspend fun setIsWatchedIntro(
        userId: String,
        isWatchedIntro: Boolean
    ): AppBaseResponse
}
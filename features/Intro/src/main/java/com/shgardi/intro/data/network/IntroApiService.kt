package com.shgardi.intro.data.network

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.data.models.SetIsWatchedRequest
import com.shgardi.network.AppBaseResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface IntroApiService {
    @GET("complaint/api/1/IntroPage/GetIntroPages")
    suspend fun getIntroPages(): IntroResponse

    @PUT("identity/api/2/Account/ChangeIsWatchedIntro")
    suspend fun setIsWatchedIntro(
        @Body setIsWatchedRequest: SetIsWatchedRequest
    ): AppBaseResponse
}
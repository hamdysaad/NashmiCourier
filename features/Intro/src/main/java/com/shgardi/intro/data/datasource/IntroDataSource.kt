package com.shgardi.intro.data.datasource

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.data.models.SetIsWatchedRequest
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource

interface IntroDataSource {
    suspend fun getIntroPages(): NetworkResource<IntroResponse?>
    suspend fun setIsWatchedIntro(
        setIsWatchedRequest: SetIsWatchedRequest
    ): NetworkResource<AppBaseResponse?>
}
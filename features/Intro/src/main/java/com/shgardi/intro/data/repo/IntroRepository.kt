package com.shgardi.intro.data.repo

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource

interface IntroRepository {
    suspend fun getIntroPages(): NetworkResource<List<IntroResponse.IntroListResponse?>>
    suspend fun setIsWatchedIntro(
        userId: String,
        isWatchedIntro: Boolean
    ): NetworkResource<AppBaseResponse?>
}
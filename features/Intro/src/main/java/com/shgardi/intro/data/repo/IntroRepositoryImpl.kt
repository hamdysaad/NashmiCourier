package com.shgardi.intro.data.repo

import com.shgardi.intro.data.datasource.IntroDataSource
import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.data.models.SetIsWatchedRequest
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class IntroRepositoryImpl @Inject constructor(
    private val introDataSource: IntroDataSource,
    private val dispatcher: CoroutineDispatcher
) : IntroRepository {
    override suspend fun getIntroPages(): NetworkResource<List<IntroResponse.IntroListResponse?>> {
        return withContext(dispatcher){
            introDataSource.getIntroPages().map { it!!.response }
        }
    }

    override suspend fun setIsWatchedIntro(
        userId: String,
        isWatchedIntro: Boolean
    ): NetworkResource<AppBaseResponse?> {
        return withContext(dispatcher){
            introDataSource.setIsWatchedIntro(SetIsWatchedRequest(userId , isWatchedIntro))
        }
    }
}
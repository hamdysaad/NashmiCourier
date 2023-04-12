package com.shgardi.intro.data.datasource

import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.data.models.SetIsWatchedRequest
import com.shgardi.intro.data.network.IntroApiService
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class IntroDataSourceImpl @Inject constructor(
    private val api: IntroApiService,
    private val dispatcher: CoroutineDispatcher
): IntroDataSource {
    override suspend fun getIntroPages(): NetworkResource<IntroResponse?> {
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.getIntroPages()
            }.run()
        }
    }

    override suspend fun setIsWatchedIntro(
        setIsWatchedRequest: SetIsWatchedRequest
    ): NetworkResource<AppBaseResponse?> {
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.setIsWatchedIntro(setIsWatchedRequest)
            }.run()
        }
    }
}
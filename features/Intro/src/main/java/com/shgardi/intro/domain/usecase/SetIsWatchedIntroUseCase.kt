package com.shgardi.intro.domain.usecase

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.intro.data.repo.IntroRepository
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SetIsWatchedIntroUseCase @Inject constructor(
    private val repository: IntroRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
){
    suspend fun invoke(
        userId: String,
        isWatchedIntro: Boolean
    ): Flow<NetworkResource<AppBaseResponse?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.setIsWatchedIntro(userId , isWatchedIntro))
        }.flowOn(dispatcher)
    }
}
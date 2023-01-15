package com.shgardi.intro.domain.usecase

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.intro.data.models.IntroResponse
import com.shgardi.intro.data.repo.IntroRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetIntroUseCase @Inject constructor(
    private val repository: IntroRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
){
    suspend fun invoke(): Flow<NetworkResource<List<IntroResponse.IntroListResponse?>>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.getIntroPages())
        }.flowOn(dispatcher)
    }
}
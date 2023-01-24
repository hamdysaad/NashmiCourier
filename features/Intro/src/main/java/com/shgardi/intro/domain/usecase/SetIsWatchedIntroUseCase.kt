package com.shgardi.intro.domain.usecase

import android.util.Log
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.pref.ProfilePref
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
    private val profilePref: ProfilePref,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend fun invoke(): Flow<NetworkResource<AppBaseResponse?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.setIsWatchedIntro(profilePref.getUserInfo().id!!, true))
        }.flowOn(dispatcher)
    }
}
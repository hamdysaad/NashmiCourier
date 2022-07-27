package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GetLocaleUserUseCase(
    private val authenticationRepository: AuthenticationRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke() : User {
        return withContext(dispatcher){
            authenticationRepository.getLocaleUserProfileAsync()
        }
    }
}
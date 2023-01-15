package com.mnasat.nashmi.courier.presentation.authentication.loginandsignup

import com.shgardi.auth.data.repositories.AuthenticationRepository
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.basecore.pref.User
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetLocaleUserUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(): User {
        return withContext(dispatcher) {
            authenticationRepository.getLocaleUserProfileAsync()
        }
    }
}
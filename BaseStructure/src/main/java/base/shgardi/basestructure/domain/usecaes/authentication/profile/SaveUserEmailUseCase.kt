package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SaveUserEmailUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(newEmail: String) {
        return withContext(dispatcher) {
            authenticationRepository.updateLocaleUserProfile(
                authenticationRepository.getLocaleUserProfileAsync().apply {
                    email = newEmail
                    verified = true
                }
            )
        }
    }
}
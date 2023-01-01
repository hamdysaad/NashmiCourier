package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.base.authentication.completeProfile.User
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(refresh: Boolean = true): Flow<User> {
        return authenticationRepository.getUserProfile(refresh).flowOn(dispatcher)
    }
}
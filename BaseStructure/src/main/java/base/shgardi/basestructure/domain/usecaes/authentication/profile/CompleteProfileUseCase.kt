package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.CompleteProfileResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.presentation.authentication.completeprofile.user.UserCompleteProfileModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CompleteProfileUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher,
) {
    suspend operator fun invoke(
        completeProfileRequest: UserCompleteProfileModel
    ): Flow<Resource<CompleteProfileResponse?>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.createProfile(completeProfileRequest))
        }.flowOn(dispatcher)
    }
}
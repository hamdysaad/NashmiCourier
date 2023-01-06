package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.models.responses.UserStatusResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetUserStatusUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Flow<Resource<UserStatusResponse.Response>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.getUserStatus())
        }.flowOn(dispatcher)
    }

}
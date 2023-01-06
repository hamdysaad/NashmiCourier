package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.CreateUserPasswordResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CreatePasswordUseCase@Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher  private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(
        pass: String
    ): Flow<Resource<CreateUserPasswordResponse>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.createPassword(pass).map {
                it!!
            })
        }.flowOn(dispatcher)

    }
}
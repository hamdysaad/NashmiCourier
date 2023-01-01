package base.shgardi.basestructure.domain.usecaes.authentication.login

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LoginWithPasswordUseCase @Inject constructor(
    private val repository: AuthenticationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(
        phoneNumber: String,
        password: String,
        userType: Int
    ): Flow<Resource<Unit>> {
        return flow {
            emit(Resource.loading())
            emit(
                repository.loginWithPassword(
                    phoneNumber,
                    password,
                    userType
                )
            )
        }.flowOn(dispatcher)
    }
}
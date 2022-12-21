package base.shgardi.basestructure.domain.usecaes.authentication.login

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.LoginResult
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.VerificationInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    suspend operator fun invoke(info: VerificationInfo): Flow<Resource<LoginResult>> =
        flow {
            emit(Resource.loading())
            emit(authenticationRepository.login(info))
        }.flowOn(dispatcher)
}
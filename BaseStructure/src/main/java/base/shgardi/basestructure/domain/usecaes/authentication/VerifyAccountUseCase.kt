package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.VerifyAccountResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class VerifyAccountUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(
        phoneNumber: String,
        userType: Int
    ): Flow<Resource<VerifyAccountResponse>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.verifyAccount(phoneNumber, userType))
        }.flowOn(dispatcher)
    }

}
package base.shgardi.basestructure.domain.usecaes.authentication.profile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.models.responses.VerifyPhoneNumberResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class VerifyPhoneNumberUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend fun invoke(phoneNumber: String): Flow<Resource<VerifyPhoneNumberResponse.Response>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.verifyPhoneNumber(phoneNumber))
        }.flowOn(dispatcher)
    }
}
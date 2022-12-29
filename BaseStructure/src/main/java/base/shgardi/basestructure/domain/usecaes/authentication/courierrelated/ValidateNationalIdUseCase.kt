package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.ValidateNationIdResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class ValidateNationalIdUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(
        nationalId: String,
        userType: Int
    ): Flow<Resource<ValidateNationIdResponse.Response>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.validationNationalId(nationalId, userType))
        }.flowOn(dispatcher)
    }
}
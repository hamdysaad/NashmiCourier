package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated.completeprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.requests.CourierCompleteProfileRequest
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.CourierCompleteProfileResponse
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CourierCompleteProfileUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val clearUseCase: ClearCourierCompleteProfileRequestUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(request: CourierCompleteProfileRequest): Flow<Resource<CourierCompleteProfileResponse.Response>> {
        return flow {
            emit(Resource.loading())

            emit(
                authenticationRepository.createCourierProfile(request)
                    .map {
                        clearUseCase.invoke()
                        it.response
                    }
            )

        }.flowOn(dispatcher)
    }
}
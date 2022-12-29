package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CheckSessionUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    private val shgardiAuthenticate: ShgardiAuthenticate,
    private val refreshTokenUseCase : RefreshTokenUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Flow<Resource<Boolean>> {
        return flow {
            emit(Resource.loading())
            while (refreshTokenUseCase.isRefreshingToken()) delay(200L)
            if (shgardiAuthenticate.isLoggedIn().not()
                || shgardiAuthenticate.getAccessToken().isNullOrEmpty()
                || shgardiAuthenticate.getRefreshToken().isNullOrEmpty()
            ) {
                emit(Resource.success(false))
                return@flow
            }

            val sessionResult = authenticationRepository.checkUserSession()
            when (sessionResult.status) {
                Status.SUCCESS -> {
                    if (sessionResult.data != null && sessionResult.data.refreshTokenIsValid) {
                        emit(Resource.success(true))
                    } else {
                        emit(Resource.success(false))
                    }
                }
                else -> {
                    emit(Resource.error(sessionResult.message))
                }
            }
        }.flowOn(dispatcher)
    }

}
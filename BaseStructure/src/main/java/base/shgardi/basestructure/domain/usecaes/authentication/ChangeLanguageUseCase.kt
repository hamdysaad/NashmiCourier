package base.shgardi.basestructure.domain.usecaes.authentication

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject


class ChangeLanguageUseCase @Inject constructor(
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend fun invoke(lang: String): Flow<Resource<Unit>> {
        return flow {
            emit(Resource.loading())
            emit(authenticationRepository.changeServerLanguage(lang))
        }.flowOn(dispatcher)
    }

}
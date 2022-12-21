package base.shgardi.basestructure.domain.usecaes.common

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse
import base.shgardi.basestructure.data.common.repositories.CommonRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class CheckForUpdatesUseCase @Inject constructor(
    private val commonDataSource: CommonRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(userType: Int): Flow<Resource<AppVersionResponse.Response?>> {
        return flow {
            emit(Resource.loading())
            emit(commonDataSource.getAppVersion(userType))
        }
    }
}
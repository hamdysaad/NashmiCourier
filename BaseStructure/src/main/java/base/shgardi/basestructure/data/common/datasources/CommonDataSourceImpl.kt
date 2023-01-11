package base.shgardi.basestructure.data.common.datasources

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CommonDataSourceImpl constructor(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher
) : CommonDataSource {
    override suspend fun getAppVersion(
        userType: String,
        deviceType: String
    ): Resource<AppVersionResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getAppVersion(userType, deviceType)
            }.run()
        }
    }
}
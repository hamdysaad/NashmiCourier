package base.shgardi.basestructure.data.common.repositories

import android.content.Context
import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.common.datasources.CommonDataSource
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse
import base.shgardi.basestructure.data.common.repositories.CommonRepository.Companion.GOOGLE_PLAY_STORE_VERSION
import base.shgardi.basestructure.data.common.repositories.CommonRepository.Companion.HUAWEI_APP_GALLERY_VERSION
import base.shgardi.basestructure.utils.HmsGmsUtil
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CommonRepositoryImpl(
    private val dataSource: CommonDataSource,
    context: Context,
    private val dispatcher: CoroutineDispatcher
) : CommonRepository {

    private val isGMSAvailable = HmsGmsUtil.isGmsAvailable(context)

    private fun getDeviceType(): String {
        return if (isGMSAvailable) GOOGLE_PLAY_STORE_VERSION
        else HUAWEI_APP_GALLERY_VERSION
    }


    override suspend fun getAppVersion(
        userType: Int
    ): Resource<AppVersionResponse.Response?> {
        return withContext(dispatcher) {
            dataSource.getAppVersion(
                UserType.getTypeName(userType),
                getDeviceType()
            ).map {
                it!!.response
            }
        }
    }
}
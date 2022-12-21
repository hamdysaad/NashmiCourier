package base.shgardi.basestructure.data.common.datasources

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse

interface CommonDataSource {

    suspend fun getAppVersion(userType: String,deviceType: String): Resource<AppVersionResponse?>
}
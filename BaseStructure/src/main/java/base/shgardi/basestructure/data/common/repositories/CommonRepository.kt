package base.shgardi.basestructure.data.common.repositories

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.models.response.AppVersionResponse

interface CommonRepository {

    suspend fun getAppVersion(userType: Int): Resource<AppVersionResponse.Response?>

    companion object{
        const val GOOGLE_PLAY_STORE_VERSION = "androidversion"
        const val HUAWEI_APP_GALLERY_VERSION = "huwaeiversion"
    }
}
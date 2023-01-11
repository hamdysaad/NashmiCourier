package base.shgardi.basestructure.data.general_config

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneralConfigSingle @Inject constructor(
    val apiService: BaseApiService
) {

    val instanceLD = MutableLiveData<GeneralConfig>()
    private val RECALL_TIME = 60L * 60L * 1000L

    init {
        CoroutineScope(Dispatchers.IO).launch {
            getGeneralConfig()
        }
    }

    private suspend fun getGeneralConfig() {
        val res = getGeneralConfigResponse()
        res.data?.response?.let { instanceLD.postValue(it) }
        delay(RECALL_TIME)
        getGeneralConfig()
    }

    suspend fun getGeneralConfigResponse() = remoteDataLayerOf {
        apiService.getGeneralConfiguration()
    }.run()


}
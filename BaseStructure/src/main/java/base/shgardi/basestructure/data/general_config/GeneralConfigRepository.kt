package base.shgardi.basestructure.data.general_config

import base.shgardi.basestructure.data_layer.Resource

interface GeneralConfigRepository {
    suspend fun getGeneralConfig() : Resource<GeneralConfig?>
}
package base.shgardi.basestructure.data.general_config

import base.shgardi.basestructure.data_layer.Resource

class GeneralConfigRepositoryImpl(
    private val generalConfigSingle: GeneralConfigSingle
) : GeneralConfigRepository {

    override suspend fun getGeneralConfig(): Resource<GeneralConfig?> {
        return generalConfigSingle.getGeneralConfigResponse().map { it?.response }
    }

}
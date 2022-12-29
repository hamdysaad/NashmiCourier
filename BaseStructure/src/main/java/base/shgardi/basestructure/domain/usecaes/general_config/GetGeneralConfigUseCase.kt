package base.shgardi.basestructure.domain.usecaes.general_config

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data.general_config.GeneralConfig
import base.shgardi.basestructure.data.general_config.GeneralConfigRepository
import base.shgardi.basestructure.data.general_config.GeneralConfigSingle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
class GetGeneralConfigUseCase @Inject constructor(
    private val repository : GeneralConfigRepository,
    private val generalConfigSingle: GeneralConfigSingle
    ) {


    private var generalConfig: Resource<GeneralConfig?>? = null

    init {
        generalConfigSingle.instanceLD.observeForever{
            generalConfig = Resource(if(it == null) Status.SUCCESS else Status.ERROR , it)
        }
    }

    suspend fun getGeneralConfig(coroutineContext: CoroutineContext = Dispatchers.IO) = withContext(coroutineContext){
        if(generalConfig?.status == Status.SUCCESS)
            return@withContext generalConfig
        val generalConfig = repository.getGeneralConfig()
        this@GetGeneralConfigUseCase.generalConfig = generalConfig
        return@withContext generalConfig
    }

    fun getGeneralConfigFlow(coroutineContext: CoroutineContext = Dispatchers.IO) = flow {
        emit(Resource.loading())
        val generalConfig = getGeneralConfig()
        this@GetGeneralConfigUseCase.generalConfig = generalConfig
        emit(getGeneralConfig())
    }.flowOn(coroutineContext)
}
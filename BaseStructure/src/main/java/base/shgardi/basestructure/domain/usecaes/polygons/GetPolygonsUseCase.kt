package base.shgardi.basestructure.domain.usecaes.polygons

import android.content.Context
import base.shgardi.basestructure.data.polygons.PolygonsRepository
import base.shgardi.basestructure.data.polygons.PolygonsResponse
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.utils.PolygonUtils
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetPolygonsUseCase @Inject constructor(
    private val repo: PolygonsRepository
) {


    private val _polygonsFlowState =
        MutableStateFlow<Resource<List<PolygonsResponse.Geometries>?>?>(null)
    val polygonsFlowState: StateFlow<Resource<List<PolygonsResponse.Geometries>?>?> =
        _polygonsFlowState

    suspend fun getPolygons(coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO) =
        withContext(coroutineDispatcher) {
            _polygonsFlowState.value = Resource.loading()
            val polygons = polygonsFlowState.value?.data ?: emptyList()
            val localPolygons = repo.getLocalPolygons()
            val result = if (polygons.isNullOrEmpty().not()) {
                Resource.success(polygons)
            } else if (localPolygons.isNotEmpty()) {
                Resource.success(localPolygons)
            } else
                repo.getAllPolygonsGeometry()
            _polygonsFlowState.value = result
            repo.savePolygons(result.data)
            return@withContext _polygonsFlowState.value
        }

    fun getPolygonIdByLocationFlow(
        context: Context?,
        location: ShgardiLatLng,
        coroutineDispatcher: CoroutineDispatcher = Dispatchers.IO
    ) = flow {
        emit(Resource.loading(null))
        val polygonsResource = _polygonsFlowState.value
        val result =
            if (polygonsResource == null || polygonsResource.status == Status.LOADING || polygonsResource.status == Status.ERROR) {
                getPolygons(coroutineDispatcher)
            } else
                polygonsResource
        val polygonId = PolygonUtils.getPolygonID(context, location, PolygonUtils.areas)
        emit(Resource(result?.status ?: Status.ERROR, polygonId))
    }

}
package base.shgardi.basestructure.data.polygons

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import javax.inject.Inject

class PolygonsRemoteDataSource @Inject constructor(
    private val asyncApiService: BaseApiService
) {

    suspend fun getPolygons(): Resource<PolygonsResponse?> {
        return remoteDataLayerOf { asyncApiService.getPolygons() }
            .run()
    }
}
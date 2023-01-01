package base.shgardi.basestructure.data.polygons

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.utils.PolygonUtils

class PolygonsRepositoryImpl(private val dataSource : PolygonsRemoteDataSource) :
    PolygonsRepository {

    override suspend fun getAllPolygonsGeometry(): Resource<List<PolygonsResponse.Geometries>> {
        return dataSource.getPolygons().map {
            it?.response?.geometries ?: emptyList()
        }
    }

    override fun savePolygons(data: List<PolygonsResponse.Geometries>?) {
        data?.let { PolygonUtils.saveGeometries(it) }
    }

    override fun getLocalPolygons(): List<PolygonsResponse.Geometries> {
        return emptyList()
    }
}
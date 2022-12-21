package base.shgardi.basestructure.data.polygons


import base.shgardi.basestructure.data_layer.Resource

interface PolygonsRepository {

    suspend fun getAllPolygonsGeometry( ) : Resource<List<PolygonsResponse.Geometries>>
    fun savePolygons(data: List<PolygonsResponse.Geometries>?)
    fun getLocalPolygons(): List<PolygonsResponse.Geometries>
}
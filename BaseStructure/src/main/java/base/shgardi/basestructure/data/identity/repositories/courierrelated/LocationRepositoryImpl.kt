package base.shgardi.basestructure.data.identity.repositories.courierrelated

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.datasources.courierrelated.location.LocationDataSource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.DriverAreaCity
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class LocationRepositoryImpl(
    private val locationDataSource: LocationDataSource,
    private val dispatcher: CoroutineDispatcher
) : LocationRepository {

    override suspend fun getCourierCityArea(): Resource<DriverAreaCity> {
        return withContext(dispatcher) {
            locationDataSource.getCourierCityArea().map { it!!.response ?: DriverAreaCity() }
        }
    }


    override suspend fun getRegions(): Resource<List<Region>> {
        return withContext(dispatcher) {
            locationDataSource.getRegions().map {
                it!!.response ?: emptyList()
            }
        }
    }
}
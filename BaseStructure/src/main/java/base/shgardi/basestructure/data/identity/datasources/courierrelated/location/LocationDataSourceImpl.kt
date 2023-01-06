package base.shgardi.basestructure.data.identity.datasources.courierrelated.location

import base.shgardi.basestructure.app_base.data.BaseApiService
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.DriverAreaCityResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.RegionsResponse
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class LocationDataSourceImpl(
    private val api: BaseApiService,
    private val dispatcher: CoroutineDispatcher
) : LocationDataSource {

    override suspend fun getCourierCityArea(): Resource<DriverAreaCityResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { api.getDriverAreaCity() }.run()
        }
    }


    override suspend fun getRegions(): Resource<RegionsResponse?> {
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.getRegions()
            }.run()
        }
    }
}
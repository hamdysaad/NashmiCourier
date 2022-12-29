package base.shgardi.basestructure.data.identity.repositories.courierrelated

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.DriverAreaCity
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region

interface LocationRepository {

    suspend fun getCourierCityArea(): Resource<DriverAreaCity>

    suspend fun getRegions(): Resource<List<Region>>
}
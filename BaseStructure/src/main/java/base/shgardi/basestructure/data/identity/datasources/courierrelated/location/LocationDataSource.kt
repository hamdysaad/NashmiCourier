package base.shgardi.basestructure.data.identity.datasources.courierrelated.location

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.DriverAreaCityResponse
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.RegionsResponse

interface LocationDataSource {

    suspend fun getCourierCityArea(): Resource<DriverAreaCityResponse?>

    suspend fun getRegions(): Resource<RegionsResponse?>
}
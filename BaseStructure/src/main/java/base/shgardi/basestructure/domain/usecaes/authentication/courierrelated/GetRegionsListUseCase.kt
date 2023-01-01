package base.shgardi.basestructure.domain.usecaes.authentication.courierrelated

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data.identity.models.responses.courierrelated.Region
import base.shgardi.basestructure.data.identity.repositories.courierrelated.LocationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetRegionsListUseCase @Inject constructor(
    private val locationRepository: LocationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private var regions: List<Region>? = null

    suspend operator fun invoke(): Resource<List<Region>> {
       return withContext(dispatcher) {
            if (!regions.isNullOrEmpty())
                return@withContext Resource.success(regions)

            locationRepository.getRegions().map {
                regions = it
                it
            }
        }
    }
}
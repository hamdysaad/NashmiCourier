package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetDriverCityAreaUseCase  @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private var areaCity: DriverAreaCity? = null

    //Get driver city are or empty object, we don't need to trigger any error state here
    suspend operator fun invoke(): DriverAreaCity {
        return withContext(dispatcher) {
            if (areaCity == null) {
                val result = profileRelatedRepository.getCourierCityArea().data
                if (result != null)
                    areaCity = result
            }
            areaCity ?: DriverAreaCity()
        }
    }
}
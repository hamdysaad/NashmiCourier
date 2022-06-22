package com.mnasat.nashmi.courier.domain.usecases.citc

import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GetMCITCDriverStatus(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(driverId: String) =
        withContext(dispatcher) {
            profileRelatedRepository.getMCITCDriverStatus(driverId)
        }
}
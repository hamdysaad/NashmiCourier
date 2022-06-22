package com.mnasat.nashmi.courier.domain.usecases.citc

import com.mnasat.nashmi.courier.domain.repositries.CitcDriverRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CitcDriverUseCase(
    private val citcDriverRepository: CitcDriverRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke(driverId: String) =
        withContext(dispatcher) {
            citcDriverRepository.getCitcDriverStatus(driverId)
        }
}
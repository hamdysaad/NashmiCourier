package com.mnasat.nashmi.courier.domain.usecases.citc


import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.shgardi.basecore.data.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetMCITCDriverStatus  @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend operator fun invoke() =
        withContext(dispatcher) {
            profileRelatedRepository.getMCITCDriverStatus()
        }
}
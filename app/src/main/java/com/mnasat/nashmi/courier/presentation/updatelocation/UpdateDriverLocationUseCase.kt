package com.mnasat.nashmi.courier.presentation.updatelocation

import com.mnasat.nashmi.courier.data.updatelocation.models.SendDriverLocationModel
import com.mnasat.nashmi.courier.data.updatelocation.repository.UpdateLocationRepository
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_DRIVER_LOCATION
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.Status
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class UpdateDriverLocationUseCase @Inject constructor(
    private val socketService: SocketService,
    private val updateLocationRepository: UpdateLocationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private val mutex = Mutex()
    private var lastTriggerWithSaveDriverTime = 0L
    private val saveDriverLocationInterval = 5 * 60 * 1000

    suspend fun invoke(request: SendDriverLocationModel) {
        mutex.withLock {
            withContext(dispatcher) {
                var saveDriverLocation = false
                val currentTime = System.currentTimeMillis()
                log("currentTime = $currentTime")
                log("lastTriggerWithSaveDriverTime = $lastTriggerWithSaveDriverTime")
                if (currentTime - lastTriggerWithSaveDriverTime >= saveDriverLocationInterval) {
                    saveDriverLocation = true
                    log("Set saveDriverLocation by true")
                }
                socketService.invoke(
                    UPDATE_DRIVER_LOCATION,
                    request.toSocketModel()
                )
                val result =
                    updateLocationRepository.updateLocation(request.toApiModel(saveDriverLocation))
                if (result.status == Status.SUCCESS) {
                    log("API sent")
                    if (saveDriverLocation) {
                        lastTriggerWithSaveDriverTime = currentTime
                        log("Set lastTriggerWithSaveDriverTime by $lastTriggerWithSaveDriverTime")
                    }
                }
            }
        }
    }

    private fun log(message: String) {
        Timber.i("saveUpdateLocation:-> $message")
    }

}
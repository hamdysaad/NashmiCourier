package com.mnasat.nashmi.courier.presentation.updatelocation

import com.mnasat.nashmi.courier.data.updatelocation.models.SendDriverLocationModel
import com.mnasat.nashmi.courier.data.updatelocation.models.UpdateLocationAPIModel
import com.mnasat.nashmi.courier.data.updatelocation.repository.UpdateLocationRepository
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_DRIVER_LOCATION
import com.shgardi.auth.domain.profile.GetUserProfileUseCase
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.Status
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class UpdateDriverLocationUseCase @Inject constructor(
    private val socketService: SocketService,
    private val updateLocationRepository: UpdateLocationRepository,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    private val mutex = Mutex()

    private var lastUpdateLocationTrigger = 0L
    private val updateDriverLocationInterval = TimeUnit.SECONDS.toMillis(30)

    private var lastTriggerWithSaveDriverTime = 0L
    private val saveDriverLocationInterval = TimeUnit.MINUTES.toMillis(5)

    suspend fun invoke(request: SendDriverLocationModel, forceInvoke: Boolean = false) {
        mutex.withLock {
            withContext(dispatcher) {
                if (mustInvoke(forceInvoke)) {
                    var saveDriverLocation = false
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - lastTriggerWithSaveDriverTime >= saveDriverLocationInterval) {
                        saveDriverLocation = true
                    }

                    request.isShippingService = getUserProfileUseCase.getLocaleUserProfileAsync().vehicleIsHeavy
                    request.vehicle = UpdateLocationAPIModel.Vehicle(getUserProfileUseCase.getLocaleUserProfileAsync().vehicleTypeId)
                    if (request.orderLocationData.isNullOrEmpty().not())
                        socketService.invoke(
                            UPDATE_DRIVER_LOCATION,
                            request.toSocketModel()
                        )

                    val result =
                        updateLocationRepository.updateLocation(
                            request.toApiModel(
                                saveDriverLocation
                            )
                        )
                    UpdateLocationLogger.log("invoke updateLocation Api with saveDriverLocation = $saveDriverLocation")
                    if (result.status == Status.SUCCESS) {
                        lastUpdateLocationTrigger = currentTime
                        if (saveDriverLocation) {
                            lastTriggerWithSaveDriverTime = currentTime
                        }
                    }
                }
            }
        }
    }

    private fun mustInvoke(forceInvoke: Boolean): Boolean {
        return forceInvoke || mustInvokeByTime()
    }

    private fun mustInvokeByTime(): Boolean {
        val currentTime = System.currentTimeMillis()
        return currentTime - lastUpdateLocationTrigger >= updateDriverLocationInterval
    }

}
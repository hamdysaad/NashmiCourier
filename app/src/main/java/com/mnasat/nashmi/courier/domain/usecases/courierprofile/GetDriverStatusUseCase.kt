package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

class GetDriverStatusUseCase  @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Resource<DriverStatusUiState.DriverStatus> {
        return withContext(dispatcher) {
            val userStatusJob = async { authenticationRepository.getUserStatus() }
            val driverStatusJob = async { profileRelatedRepository.getDriverStatus() }

            val userStatus = userStatusJob.await()
            val driverStatus = driverStatusJob.await()

            if (userStatus.status != Status.SUCCESS)
                return@withContext Resource.error(userStatus.message)

            if (driverStatus.status != Status.SUCCESS)
                return@withContext Resource.error(driverStatus.message)

            Resource.success(
                DriverStatusUiState.DriverStatus(
                    isOn = driverStatus.data?.isOnline ?: false,
                    isActive = userStatus.data?.isActivated ?: false,
                    isSuspended = userStatus.data?.isSuspended ?: false,
                    isTempSuspended = userStatus.data?.suspend?.isTempSuspenden ?: false,
                    suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0L,
                    reason = userStatus.data?.suspend?.reason?: ""
                )
            )
        }
    }
}


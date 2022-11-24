package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.shgardi.basecore.data.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetDriverStatusUseCase  @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
   @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): NetworkResource<DriverStatusUiState.DriverStatus> {
        return withContext(dispatcher) {
            val userStatusJob = async { authenticationRepository.getUserStatus() }
            val driverStatusJob = async { profileRelatedRepository.getDriverStatus() }

            val userStatus = userStatusJob.await()
            val driverStatus = driverStatusJob.await()

            if (userStatus.status != Status.SUCCESS)
                return@withContext NetworkResource.error(userStatus.message)

            if (driverStatus.status != Status.SUCCESS)
                return@withContext NetworkResource.error(driverStatus.message)

            NetworkResource.success(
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


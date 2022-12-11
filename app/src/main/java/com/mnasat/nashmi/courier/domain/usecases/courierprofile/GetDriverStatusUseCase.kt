package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.shgardi.basecore.data.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

class GetDriverStatusUseCase @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    val mutex = Mutex()


    private val _driverStatusState = MutableStateFlow<NetworkResource<DriverStatusUiState.DriverStatus>>(NetworkResource.loading())
    val driverStatusState = _driverStatusState.asStateFlow()

    suspend operator fun invoke(): NetworkResource<DriverStatusUiState.DriverStatus> =
        mutex.withLock {
            withContext(dispatcher) {
                if (_driverStatusState.value.data != null)
                    return@withContext _driverStatusState.value
                return@withContext loadDriverStatus()
            }
        }

    suspend fun loadDriverStatus() = mutex.withLock {
            withContext(Dispatchers.Default) {
                _driverStatusState.value = NetworkResource.loading()
                val userStatusJob = async { authenticationRepository.getUserStatus() }
                val driverStatusJob = async { profileRelatedRepository.getDriverStatus() }

                val userStatus = userStatusJob.await()
                val driverStatus = driverStatusJob.await()

                if (userStatus.status != Status.SUCCESS)
                    return@withContext NetworkResource.error(userStatus.message)

                if (driverStatus.status != Status.SUCCESS)
                    return@withContext NetworkResource.error(driverStatus.message)

                _driverStatusState.value = NetworkResource.success(
                    DriverStatusUiState.DriverStatus(
                        isOn = driverStatus.data?.isOnline ?: false,
                        isActive = userStatus.data?.isActivated ?: false,
                        isSuspended = userStatus.data?.isSuspended ?: false,
                        isTempSuspended = userStatus.data?.suspend?.isTempSuspenden ?: false,
                        suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0L,
                        reason = userStatus.data?.suspend?.reason ?: ""
                    )
                )

                _driverStatusState.value
            }
        }
}


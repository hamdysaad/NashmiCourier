package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import com.shgardi.auth.data.repositories.AuthenticationRepository
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SetDriverConnectionStatusUseCase @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(status: ChangeDriverStatusModel): NetworkResource<DriverStatusUiState.DriverStatus> {
        val mutex = Mutex()
        mutex.withLock {
            return withContext(dispatcher) {
                val userStatus = authenticationRepository.getUserStatus()
                if (status.isOnline == false) {
                    //If we setting it offline, no need t check the current status
                    profileRelatedRepository.setDriverStatus(status).map {
                        DriverStatusUiState.DriverStatus(
                            isOn = it.isOnline ?: false,
                            isActive = userStatus.data?.isActivated ?: false,
                            isSuspended = userStatus.data?.isSuspended ?: false,
                            isTempSuspended = userStatus.data?.suspend?.isTempSuspenden
                                ?: false,
                            suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0,
                            reason = userStatus.data?.suspend?.reason ?: "",
                            isDedicatedCourier = userStatus.data?.isDedicatedCourier ?: false
                        )
                    }
                } else {
                    //else, check the user status first
                    //If the user is InActive or Suspended don't change the user status, else change it
                    if (userStatus.status == Status.SUCCESS) {
                        if (userStatus.data?.isActivated == false) {
                            NetworkResource.success(
                                DriverStatusUiState.DriverStatus(
                                    isActive = false,
                                    isDedicatedCourier = userStatus.data?.isDedicatedCourier
                                        ?: false
                                )
                            )
                        } else if (userStatus.data?.isSuspended == true) {
                            NetworkResource.success(
                                DriverStatusUiState.DriverStatus(
                                    isActive = true,
                                    isSuspended = true,
                                    isTempSuspended = userStatus.data?.suspend?.isTempSuspenden
                                        ?: false,
                                    suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0,
                                    reason = userStatus.data?.suspend?.reason ?: "",
                                    isDedicatedCourier = userStatus.data?.isDedicatedCourier
                                        ?: false
                                )
                            )
                        } else {
                            profileRelatedRepository.setDriverStatus(status).map {
                                DriverStatusUiState.DriverStatus(
                                    isOn = it.isOnline ?: false,
                                    isActive = userStatus.data?.isActivated ?: false,
                                    isSuspended = userStatus.data?.isSuspended ?: false,
                                    isTempSuspended = userStatus.data?.suspend?.isTempSuspenden
                                        ?: false,
                                    suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0,
                                    reason = userStatus.data?.suspend?.reason ?: "",
                                    isDedicatedCourier = userStatus.data?.isDedicatedCourier
                                        ?: false
                                )
                            }
                        }
                    } else {
                        NetworkResource.error(userStatus.message)
                    }
                }
            }
        }
    }

}


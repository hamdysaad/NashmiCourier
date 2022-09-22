package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import base.shgardi.basestructure.base_di.IoDispatcher
import base.shgardi.basestructure.data.identity.repositories.AuthenticationRepository
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SetDriverConnectionStatusUseCase  @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    @Synchronized
    suspend operator fun invoke(status: ChangeDriverStatusModel): Resource<DriverStatusUiState.DriverStatus> {
        return withContext(dispatcher) {

            val userStatus = authenticationRepository.getUserStatus()

            if (status.isOnline == false) {
                //If we setting it offline, no need t check the current status
                profileRelatedRepository.setDriverStatus(status).map {
                    DriverStatusUiState.DriverStatus(
                        isOn = it.isOnline ?: false,
                        isActive = userStatus.data?.isActivated ?: false,
                        isSuspended = userStatus.data?.isSuspended ?: false,
                        isTempSuspended = userStatus.data?.suspend?.isTempSuspenden ?: false,
                        suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0,
                        reason = userStatus.data?.suspend?.reason ?: ""
                    )
                }
            } else {
                //else, check the user status first
                //If the user is InActive or Suspended don't change the user status, else change it
                if (userStatus.status == Status.SUCCESS) {
                    if (userStatus.data?.isActivated == false) {
                        Resource.success(DriverStatusUiState.DriverStatus(isActive = false))
                    } else if (userStatus.data?.isSuspended == true) {
                        Resource.success(
                            DriverStatusUiState.DriverStatus(
                                isActive = true,
                                isSuspended = true,
                                isTempSuspended = userStatus.data?.suspend?.isTempSuspenden
                                    ?: false,
                                suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0,
                                reason = userStatus.data?.suspend?.reason?:""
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
                                reason = userStatus.data?.suspend?.reason ?: ""
                            )
                        }
                    }
                } else {
                    Resource.error(userStatus.message)
                }
            }
        }
    }

}


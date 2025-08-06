package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import android.content.Context
import androidx.lifecycle.asLiveData
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.home.orderpanel.DriverStatusUiState
import com.mnasat.nashmi.courier.presentation.utiles.launchActivityByPackage
import com.shgardi.auth.data.repositories.AuthenticationRepository
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetDriverStatusUseCase @Inject constructor(
    private val profileRelatedRepository: CourierProfileRelatedRepository,
    private val authenticationRepository: AuthenticationRepository,
    private val runningOrders: RunningOrders,
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase,
    private val profilePref: ProfilePref,
) {


    private val mutex = Mutex()
    private val _driverStatusState =
        MutableStateFlow<NetworkResource<DriverStatusUiState.DriverStatus>>(NetworkResource.loading())
    val driverStatusState = _driverStatusState.asStateFlow()

    val unTempSuspendDialogShowing = MutableStateFlow<Boolean?>(null)

    init {
        initRunningOrders()
    }

    private fun initRunningOrders() {
        runningOrders.currentOrdersState.asLiveData().observeForever {
            val currentStateResource = getCurrentDriverState()
            val currentState = currentStateResource.data
            currentState?.enabled = isEnabled(it.data, currentState?.isOn)
            Timber.e("driverStatusStatus $it , isEnabled = ${ currentState?.enabled}")
            Timber.e("driverStatusStatus , isEnabled = ${ currentState?.enabled}")
            _driverStatusState.value = if(it.status == Status.LOADING)
                NetworkResource.loading(currentState)
            else
                NetworkResource.success(currentState)

            Timber.e("driverStatusStatus , _driverStatusState = ${_driverStatusState.value}")
        }
    }

    private fun getCurrentDriverState() = _driverStatusState.value

    suspend operator fun invoke(): NetworkResource<DriverStatusUiState.DriverStatus> =
        mutex.withLock {
            Timber.e("invoke _driverStatusState ${_driverStatusState.value} ")
            if (_driverStatusState.value.data != null)
                return@withLock _driverStatusState.value
            return@withLock loadDriverStatus()
        }

    private suspend fun loadDriverStatus() =
        withContext(Dispatchers.Default) {
            Timber.e("loadDriverStatus _driverStatusState ${_driverStatusState.value} ")
            _driverStatusState.value = NetworkResource.loading()
            val userStatusJob = async { authenticationRepository.getCourierAccountStatus() }
            val driverStatusJob = async { profileRelatedRepository.getDriverStatus() }
            val runningOrdersJob = async { runningOrders.getRunningOrders() }

            val userStatus = userStatusJob.await()
            val driverStatus = driverStatusJob.await()
            val runningOrders = runningOrdersJob.await()

            if (userStatus.status != Status.SUCCESS)
                return@withContext NetworkResource.error(userStatus.message)

            if (driverStatus.status != Status.SUCCESS)
                return@withContext NetworkResource.error(driverStatus.message)


            val  isDedicatedCourier = userStatus.data?.isDedicatedCourier ?: false
            profilePref.setUserInfo(
                profilePref.getUserInfo().copy(
                    isDedicatedCourier = isDedicatedCourier
                )
            )

            _driverStatusState.value = NetworkResource.success(
                DriverStatusUiState.DriverStatus(
                    isOn = driverStatus.data?.isOnline ?: false,
                    isActive = userStatus.data?.isActivated ?: false,
                    isSuspended = userStatus.data?.isSuspended ?: false,
                    isTempSuspended = userStatus.data?.suspend?.isTempSuspenden ?: false,
                    isWatchedIntro = userStatus.data?.isWatchedIntro ?: false,
                    suspensionTime = userStatus.data?.suspend?.suspendedTill ?: 0L,
                    reason = userStatus.data?.suspend?.reason ?: "",
                    enabled = isEnabled(runningOrders.data, driverStatus.data?.isOnline),
                    hasVehicleInfo = userStatus.data?.hasVehicleInfo ?: true,
                    isDedicatedCourier = isDedicatedCourier
                )
            )

            _driverStatusState.value
        }

    private fun isEnabled(
        runningOrders: List<RunningOrdersResponse>?,
        isOn: Boolean?
    ): Boolean {
        return (runningOrders ?: emptyList()).isEmpty() || (isOn?.not() ?: true)
    }

    fun refresh() {
        CoroutineScope(Dispatchers.Default).launch {
            _driverStatusState.value = NetworkResource.loading()
            invoke()
        }
    }

    fun onTempSuspendFromNotificationListener(context: Context) {
        val mCurrentActivity =
            (context.applicationContext as NashmiApplication).mCurrentActivity
        if ((mCurrentActivity is MainActivity).not()) {
            if (NashmiApplication.isAppInForeground)
                MainActivity.start(context)
            else launchActivityByPackage(context)
        }
        changeStatus(false)
    }

    fun onUnTempSuspendNotificationListener(context: Context) {
        val newDriverStatus = _driverStatusState.value.data?.copy(isTempSuspended = false)
        _driverStatusState.value = NetworkResource.success(newDriverStatus)
        val mCurrentActivity =
            (context.applicationContext as NashmiApplication).mCurrentActivity
        if ((mCurrentActivity is MainActivity).not()) {
            if (NashmiApplication.isAppInForeground)
                MainActivity.start(context)
            else launchActivityByPackage(context)
        }
        unTempSuspendDialogShowing.value = true
        changeStatus(true)
    }

    private fun changeStatus(isOn: Boolean) {
        CoroutineScope(Dispatchers.Default).launch {
            val result = setDriverConnectionStatus.invoke(ChangeDriverStatusModel(isOn))
            _driverStatusState.value = result
        }
    }

    fun onLogout() {
        //Set isOne false to notify update location
        _driverStatusState.value = NetworkResource.success(null)
    }
}


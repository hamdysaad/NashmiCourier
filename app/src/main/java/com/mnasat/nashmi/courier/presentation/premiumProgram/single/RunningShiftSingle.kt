package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.DriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.ForceDriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.assigning.AssigningSound
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.shgardi.basecore.data.StackHolderFeature
import com.shgardi.basecore.pref.AuthData
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.courier.talqa.domain.StackHolderUseCase
import com.shgardi.socket.SocketMethodObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RunningShiftSingle @Inject constructor(
    private val preferenceData: RunningShiftDataSource,
    val repo: PremiumProgramRepo,
    private val shgardiAuthenticate: ShgardiAuthenticate,
    private val stackHolderUseCase: StackHolderUseCase,
    private val driverAcceptedOrderSocketListener: DriverAcceptedOrderSocketListener,
    private val forceDriverAcceptedOrderSocketListener: ForceDriverAcceptedOrderSocketListener
) {

    private val premiumProgramVM = PremiumProgramVM(repo, this)
    var runningShiftLD = MutableLiveData<RunningShift?>()
    val polygonLD = MutableLiveData<Polygon?>()
    private val BEFORE_START_SHIFT_MINUTES = 10
    private var allActiveShifts: List<RunningShift> = emptyList()


    private val authObserver = Observer<AuthData?> {
        val isAuth = it?.isLoggedIn ?: false
        if(isAuth.not()) {
            allActiveShifts = emptyList()
            runningShiftLD.value = null
        }
    }

    private val driverAcceptedOrderSocketObserver = SocketMethodObserver<String?> {
        refreshActiveShifts()
    }

    private val forceDriverAcceptedOrderObserver = SocketMethodObserver<String?> {
        refreshActiveShifts()
    }


    suspend fun init() {
        withContext(Dispatchers.Main) {
            addSocketObservers()
            initForceDriverAcceptedOrder()
            initAuthObserver()
            withContext(Dispatchers.IO) {
                loadActiveShifts()
            }
        }
    }

    private fun addSocketObservers() {
        driverAcceptedOrderSocketListener.unsubscribe(driverAcceptedOrderSocketObserver)
        driverAcceptedOrderSocketListener.subscribe(driverAcceptedOrderSocketObserver)
    }


    private fun initForceDriverAcceptedOrder() {
        forceDriverAcceptedOrderSocketListener.unsubscribe(forceDriverAcceptedOrderObserver)
        forceDriverAcceptedOrderSocketListener.subscribe(forceDriverAcceptedOrderObserver)
    }


    private fun initAuthObserver() {
        shgardiAuthenticate.getOnAuthenticatedAbservable().removeObserver(authObserver)
        shgardiAuthenticate.getOnAuthenticatedAbservable().observeForever(authObserver)
    }

    fun loadActiveShifts() {
        getActiveShifts {
            scheduleNextShift()
            getZoneDetails()
        }
    }

    private fun getActiveShifts(delay: Long? = 0, onSuccess: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            if (stackHolderUseCase.getStackHolder() == StackHolderFeature.TALQA) return@launch
            delay(delay?.times(1000) ?: 0)
            premiumProgramVM.getActiveShift { activeShifts ->
                CoroutineScope(Dispatchers.IO).launch {
                    allActiveShifts = activeShifts
                    withContext(Dispatchers.Main){
                        notifyRunningShift()
                        saveNextShift()
                        onSuccess?.invoke()
                    }
                }
            }
        }
    }

    private fun getZoneDetails() {
        if (runningShiftLD.value == null) {
            polygonLD.value = null
            return
        }

        premiumProgramVM.getZoneDetails()
    }

    private fun saveNextShift() {
        AssigningLog.e("getNextShift=", getNextShift())
        preferenceData.save(getNextShift())
    }

    private fun notifyRunningShift() {
        allActiveShifts.firstOrNull { it.isRunning() }
            .let { runningShift ->
                Timber.e("notifyRunningShift runningShift $runningShift")
                runningShiftLD.value = runningShift
            }
    }


    fun refreshActiveShifts() {
        getActiveShifts(1)
    }

    private fun scheduleNextShift() {
        getNextShift()?.let {
            ShiftNotificationWorker.schedule((it.getRemainingMinutesToShiftStart() - BEFORE_START_SHIFT_MINUTES) * 60 * 1000)
            ShiftStartWorker.schedule(it.getRemainingMinutesToShiftStart() * 60 * 1000)
        }
    }

    private fun getNextShift(): RunningShift? {
        return getUpcomingShifts().minByOrNull { it.getStartTime() }
    }

    private fun getUpcomingShifts(): List<RunningShift> {
        return allActiveShifts.filter { it.isUpcoming() }
    }

    fun refreshGetZoneDetails() {
        premiumProgramVM.refreshGetZoneDetails()
    }

    fun onShiftFinished() {
        runningShiftLD.value = null
    }
}



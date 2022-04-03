package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Polygon
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import org.koin.core.KoinComponent
import org.koin.core.inject

object RunningShiftSingle : KoinComponent {
    private const val BEFORE_START_SHIFT_MINUTES = 10
    val runningShiftLD = MutableLiveData<RunningShift?>()
    val polygonLD = MutableLiveData<Polygon>()
    var allActiveShifts: List<RunningShift> = emptyList()
    private val preferenceData by inject<RunningShiftDataSource>()
    private val premiumProgramVM by inject<PremiumProgramVM>()
    private val courierSignalRService by inject<CourierSignalRService>()

    init {
        addSocketObservers()
    }

    fun getActiveShifts(delay: Long? = 0, onSuccess: (() -> Unit)? = null) {
        CoroutineScope(Dispatchers.IO).launch {
            delay(delay?.times(1000) ?: 0)
            premiumProgramVM.getActiveShift { activeShifts ->
                allActiveShifts = activeShifts
                notifyRunningShift()
                saveNextShift()
                onSuccess?.invoke()
            }
        }
    }

    fun getZoneDetails() {
        premiumProgramVM.getZoneDetails()
    }

    private fun saveNextShift() {
        AssigningLog.e("getNextShift=", getNextShift())
        preferenceData.save(getNextShift())
    }

    private fun notifyRunningShift() {
        allActiveShifts.firstOrNull { it.isRunning == true }
            .let { runningShift ->
                runningShiftLD.value = runningShift
            }
    }

    private fun addSocketObservers() {
        CoroutineScope(Dispatchers.IO).launch {
            courierSignalRService.driverAcceptedOrder.collectLatest {
                refreshActiveShifts()
            }
        }
    }

    fun refreshActiveShifts() {
        getActiveShifts(1)
    }

    fun scheduleNextShift() {
        getNextShift()?.let {
            ShiftNotificationWorker.schedule((it.getRemainingMinutesToShiftStarting() - BEFORE_START_SHIFT_MINUTES) * 60 * 1000)
            ShiftStartWorker.schedule(it.getRemainingMinutesToShiftStarting() * 60 * 1000)
        }
    }

    private fun getNextShift(): RunningShift? {
        return getUpcomingShifts().minByOrNull { it.getStartTimeAsInt() }
    }

    private fun getUpcomingShifts(): List<RunningShift> {
        return allActiveShifts.filter { it.isUpcoming() }

    }


}
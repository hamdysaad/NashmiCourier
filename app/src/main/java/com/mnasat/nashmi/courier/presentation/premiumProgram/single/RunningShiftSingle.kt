package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.SingleLiveEvent
import org.koin.core.KoinComponent
import org.koin.core.inject

object RunningShiftSingle : KoinComponent {
    private const val BEFORE_START_SHIFT_MINUTES = 10
    val runningShiftLD = MutableLiveData<RunningShift?>()
    val polygonLD = MutableLiveData<List<ShgardiLatLng>>()
    var allActiveShifts: List<RunningShift> = emptyList()
    private val preferenceData by inject<RunningShiftDataSource>()
    private val premiumProgramVM by inject<PremiumProgramVM>()

    fun getActiveShifts() {
        premiumProgramVM.getActiveShift { activeShifts ->
            allActiveShifts = activeShifts
            notifyRunningShift()
            scheduleNextShift()
            saveNextShift()
        }
    }

    private fun saveNextShift() {
        AssigningLog.e(getNextShift())
        preferenceData.save(getNextShift())
    }

    private fun notifyRunningShift() {
        allActiveShifts.firstOrNull { it.isRunning == true }
            ?.let { runningShift ->
                runningShiftLD.value = runningShift
            }
    }

    private fun scheduleNextShift() {
        getNextShift()?.let {
            val time =
                (it.getRemainingMinutesToShiftStarting() - BEFORE_START_SHIFT_MINUTES) * 60 * 1000
            ShiftScheduleWorker.schedule(time)
        }
    }

    private fun getNextShift(): RunningShift? {
        return getUpcomingShifts().minByOrNull { it.getStartTimeAsInt() }
    }

    private fun getUpcomingShifts(): List<RunningShift> {
        return allActiveShifts.filter { it.isUpcoming() }

    }


}
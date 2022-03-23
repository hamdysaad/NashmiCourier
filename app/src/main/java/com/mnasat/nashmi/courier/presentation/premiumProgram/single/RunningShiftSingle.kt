package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

object RunningShiftSingle {

    val runningShiftLD = MutableLiveData<RunningShift?>()
    val polygonLD = MutableLiveData<List<ShgardiLatLng>>()
    var allActiveShifts: List<RunningShift> = emptyList()

    fun getActiveShifts(premiumProgramVM: PremiumProgramVM) {
        premiumProgramVM.getActiveShift { activeShifts ->
            allActiveShifts = activeShifts
            notifyRunningShift()
            scheduleNextShifts()
        }
    }

    private fun notifyRunningShift() {
        allActiveShifts.firstOrNull { it.isRunning == true }?.let { runningShift ->
            runningShiftLD.value = runningShift
        }
    }

    private fun scheduleNextShifts() {
        allActiveShifts.forEach {
            ShiftScheduleWorker.schedule(getTimeToShiftStart(it))
        }
    }

    private fun getTimeToShiftStart(shift: RunningShift): Long {
        val currentTime = DateUtils.getCurrentTime24()
        val startShift = DateUtils.convertTo24Format(shift.timeFrom)
        val time = DateUtils.getDiffTowTimes(startShift, currentTime)
        AssigningLog.str(currentTime)
        AssigningLog.str(startShift)
        AssigningLog.str(time.toString())
        return time
    }

}
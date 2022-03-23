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
            scheduleUpcomingShifts()
            AssigningLog.e(getNextShift())
        }
    }

    private fun notifyRunningShift() {
        allActiveShifts.firstOrNull { it.isRunning == true }?.let { runningShift ->
            runningShiftLD.value = runningShift
        }
    }

    private fun scheduleUpcomingShifts() {
        getUpcomingShifts().forEach {
            ShiftScheduleWorker.schedule(it.getTimeToStart())
        }
    }

    fun getNextShift(): RunningShift? {
        return getUpcomingShifts().minByOrNull { it.getTimeToStart() }
    }

    private fun getUpcomingShifts(): List<RunningShift> {
        return allActiveShifts.filter { it.isUpcoming() }

    }


}
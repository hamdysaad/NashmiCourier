package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import java.text.SimpleDateFormat
import java.util.*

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
            val time = it.getTimeToStart()
            AssigningLog.str(time.toString())
            ShiftScheduleWorker.schedule(time)
        }
    }

    fun getNextShift(): RunningShift? {
        return getUpcomingShifts().minByOrNull { it.getStartTimeAsInt() }
    }

    private fun getUpcomingShifts(): List<RunningShift> {
        return allActiveShifts.filter { it.isUpcoming() }

    }




}
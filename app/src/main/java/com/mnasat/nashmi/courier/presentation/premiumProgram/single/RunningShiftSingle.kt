package com.mnasat.nashmi.courier.presentation.premiumProgram.single

import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.polygons.Geometries
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.RunningShift
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM

object RunningShiftSingle {

    val runningShiftLD = MutableLiveData<RunningShift?>()
    val polygonLD = MutableLiveData<List<ShgardiLatLng>>()

    fun getActiveShifts(premiumProgramVM: PremiumProgramVM) {
        premiumProgramVM.getActiveShift {
            runningShiftLD.postValue(it.firstOrNull { it.isRunning == true })
        }
    }

}
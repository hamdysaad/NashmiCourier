package com.mnasat.nashmi.courier.presentation.odrd.custom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.clean.domain.useCases.CancelOrderUseCase
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Government
import com.mnasat.nashmi.courier.presentation.premiumProgram.repo.PremiumProgramRepo
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject


class OdrdViewModel @Inject constructor(
    private val getVehicleUseCase: GetVehicleUseCase,

    ) : ViewModel() {

    fun getVehicle(vehicleId: String, callback: (VehicleResponse?) -> Unit) {
        viewModelScope.launch {
            val res = getVehicleUseCase.getVehicle(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data)
                }
                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }


}
package com.mnasat.nashmi.courier.presentation.odrd.custom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.TokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import kotlinx.coroutines.launch
import javax.inject.Inject


class OdrdViewModel @Inject constructor(
    private val useCase: OdrdUseCase,

    ) : ViewModel() {

    fun getVehicle(vehicleId: String, callback: (VehicleResponse?) -> Unit) {
        viewModelScope.launch {
            val res = useCase.getVehicle(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data)
                }
                Status.ERROR -> {
                    createVehicle(vehicleId){
                        callback.invoke(res.data)
                    }
                }
                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    private fun createVehicle(vehicleId: String, callback: (VehicleResponse?) -> Unit) {
        viewModelScope.launch {
            val res = useCase.createVehicle(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data)
                }
                Status.ERROR -> {
                    callback.invoke(null)
                }
                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getToken(vehicleId: String, callback: (TokenResponse?) -> Unit) {
        viewModelScope.launch {
            val res = useCase.getToken(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    callback.invoke(res.data)
                }
                Status.ERROR, Status.LOADING, Status.EMPTY -> {
                    callback.invoke(null)
                }
            }
        }
    }


}
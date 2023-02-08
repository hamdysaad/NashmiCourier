package com.mnasat.nashmi.courier.presentation.odrd.custom

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.FleetTokenResponse
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.TokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import kotlinx.coroutines.launch
import javax.inject.Inject


class OdrdViewModel @Inject constructor(
    private val useCase: OdrdUseCase,

    ) : ViewModel() {

    fun getVehicle(vehicleId: String, callback: (VehicleResponse?) -> Unit) {
        OdrdLog.i("fetching vehicle : ", vehicleId)
        viewModelScope.launch {
            val res = useCase.getVehicle(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    OdrdLog.d("vehicle fetched success : ", res.data)
                    callback.invoke(res.data)
                }
                Status.ERROR -> {
                    OdrdLog.e("vehicle fetching  failed : ", res.data)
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
        OdrdLog.i("creating vehicle : ", vehicleId)
        viewModelScope.launch {
            val res = useCase.createVehicle(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    OdrdLog.d("vehicle created success : ", res.data)
                    callback.invoke(res.data)
                }
                Status.ERROR -> {
                    OdrdLog.e("vehicle creating  failed : ", res.data)
                    callback.invoke(null)
                }
                Status.LOADING, Status.EMPTY -> {
                }
            }
        }
    }

    fun getToken(vehicleId: String, callback: (FleetTokenResponse?) -> Unit) {
        OdrdLog.i("fetching Token : ", vehicleId)
        viewModelScope.launch {
            val res = useCase.getToken(vehicleId)
            when (res.status) {
                Status.SUCCESS -> {
                    OdrdLog.d("token fetched success : ", res.data)
                    callback.invoke(res.data)
                }
                Status.ERROR -> {
                    OdrdLog.e("fetching token  failed : ", res.data)
                    callback.invoke(res.data)
                }
                 Status.LOADING, Status.EMPTY -> {
                    callback.invoke(null)
                }
            }
        }
    }


}
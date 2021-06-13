package com.mnasat.nashmi.courier.presentation

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.polygons.Geometries
import base.shgardi.basestructure.polygons.PolygonsResponse
import com.mnasat.nashmi.courier.data.source.repositries.HomeRepo
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.generalConfiguration.GeneralConfigurationResponse
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private var repo = HomeRepo()

    //api observers

    val getPolygonsLiveData = MutableLiveData<List<Geometries>>()
    val getDirectionLiveData = MutableLiveData<Direction>()
    val getGeneralConfigLiveData = MutableLiveData<GeneralConfigurationResponse>()
    val errorMessage = MutableLiveData<String>()


    fun getPolygonsGeometry() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getPolygonsGeometryAsync()) {
                is APICallResult.Success<*> -> {
                    val polygonsResponse = response.data as PolygonsResponse
                    polygonsResponse.response ?: return@launch
                    getPolygonsLiveData.postValue(polygonsResponse.response.geometries)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }

    fun getGeneralConfiguration() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getGeneralConfiguration()) {
                is APICallResult.Success<*> -> {
                    val generalConfigurationResponse = response.data as GeneralConfigurationResponse
                    if (generalConfigurationResponse.response == null)
                        return@launch
                    getGeneralConfigLiveData.postValue(generalConfigurationResponse)
                }

                is APICallResult.Error<*> -> {
                    errorMessage.postValue(response.toErrorMessage().toString())
                }
            }

        }
    }


}
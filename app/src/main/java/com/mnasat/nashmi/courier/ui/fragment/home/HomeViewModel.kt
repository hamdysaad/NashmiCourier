package com.mnasat.nashmi.courier.ui.fragment.home

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.model.direction.Direction
import com.mnasat.nashmi.courier.model.generalConfiguration.GeneralConfigurationResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.repo.remote.retrofit.dto.polygons.PolygonsResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private var repo = HomeRepo()

    //api observers

    val getPolygonsLiveData = MutableLiveData<PolygonsResponse>()
    val getDirectionLiveData = MutableLiveData<Direction>()
    val getGeneralConfigLiveData = MutableLiveData<GeneralConfigurationResponse>()
    val errorMessage = MutableLiveData<String>()



    fun getPolygonsGeometry() {
        viewModelScope.launch(Dispatchers.Main) {

            when (val response = repo.getPolygonsGeometryAsync()) {
                is APICallResult.Success<*> -> {
                    val polygonsResponse = response.data as PolygonsResponse
                    if (polygonsResponse.response == null)
                        return@launch
                    getPolygonsLiveData.postValue(polygonsResponse)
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
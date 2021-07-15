package com.mnasat.nashmi.courier.presentation.courierprofile

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import com.mnasat.nashmi.courier.data.source.repositries.NewPersonalProfileRepo

class NewPersonalProfileViewModel(var repo: NewPersonalProfileRepo) : ViewModel() {
    fun getDriverCityArea(): LiveData<Resource<DriverAreaCityResponse?>> {
        return repo.getDriverAreaCity()
    }
}
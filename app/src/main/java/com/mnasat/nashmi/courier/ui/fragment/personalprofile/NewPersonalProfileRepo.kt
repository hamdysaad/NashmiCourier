package com.mnasat.nashmi.courier.ui.fragment.personalprofile

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.ui.fragment.personalprofile.model.DriverAreaCityResponse
import org.koin.core.KoinComponent
import org.koin.core.inject

class NewPersonalProfileRepo : BaseRepository(), KoinComponent {
    val contextProviders: ContextProviders by inject()

    fun getDriverAreaCity(): LiveData<Resource<DriverAreaCityResponse?>> {
        return object : NetworkBoundResource<DriverAreaCityResponse?, DriverAreaCityResponse?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<DriverAreaCityResponse?>> {
                return ApiManager().networkInterface.getDriverAreaCity()
            }

            override fun getResult(): DriverAreaCityResponse? {
                return itemsData
            }

            override fun saveCallResult(item: DriverAreaCityResponse?) {
                itemsData = item
            }

        }.asLiveData()


    }
}
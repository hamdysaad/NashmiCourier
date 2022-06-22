package com.mnasat.nashmi.courier.data.datasource.remote.citc

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse

interface CitcDriverDataSource {

    suspend fun getCitcDriverStatus(id: String) : Resource<CitcDriverResponse?>
}
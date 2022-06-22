package com.mnasat.nashmi.courier.domain.repositries

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse

interface CitcDriverRepository {

    suspend fun getCitcDriverStatus(id: String) : Resource<CitcDriverResponse>
}
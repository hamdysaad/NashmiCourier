package com.mnasat.nashmi.courier.data.remote

import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import retrofit2.http.POST

interface PermitService {

    @POST("mcitc/api/1/Driver/Status")
    suspend fun getMCITCDriverStatus() : CitcDriverResponse

}
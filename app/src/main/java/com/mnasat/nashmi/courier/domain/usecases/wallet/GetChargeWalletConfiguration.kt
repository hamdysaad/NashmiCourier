package com.mnasat.nashmi.courier.domain.usecases.wallet

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetWalletConfigurationResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response

class GetChargeWalletConfiguration(val apiServices: ApiServices) {

    fun invoke(): Deferred<Response<GetWalletConfigurationResponse>> {
       return apiServices.getWalletChargingConfigurationsAsync()
    }
}
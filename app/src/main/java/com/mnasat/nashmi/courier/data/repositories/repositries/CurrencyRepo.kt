package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import kotlinx.coroutines.Deferred

class CurrencyRepo : BaseRepository() {

    fun getAvailableCurrenciesAsync(): Deferred<BaseResponse<List<CurrenciesResponse>?>> {
        return ApiManager().networkInterface.getAvailableCurrenciesAsync()
    }

}
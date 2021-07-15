package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.domain.models.responses.AvailableCurrenciesResponse
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import kotlinx.coroutines.Deferred

class CurrencyRepo : BaseRepository() {

    fun getAvailableCurrenciesAsync(): Deferred<BaseResponse<List<CurrenciesResponse>?>> {
        return ApiManager().networkInterface.getAvailableCurrenciesAsync()
    }

}
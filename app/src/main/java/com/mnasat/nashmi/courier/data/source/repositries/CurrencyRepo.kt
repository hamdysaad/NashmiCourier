package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class CurrencyRepo : BaseRepository() {


    suspend fun getAvailableCurrencies(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableCurrenciesAsync().await()
        })
    }

}
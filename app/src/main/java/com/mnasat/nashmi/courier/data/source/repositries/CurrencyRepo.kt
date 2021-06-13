package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository

class CurrencyRepo : BaseRepository() {


    suspend fun getAvailableCurrencies(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableCurrenciesAsync().await()
        })
    }

}
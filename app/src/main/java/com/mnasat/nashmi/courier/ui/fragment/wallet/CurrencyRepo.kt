package com.mnasat.nashmi.courier.ui.fragment.wallet

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

// todo wrong naming repo class is named ClaimRepo while File is named CurrencyRepo
class ClaimRepo : BaseRepository() {


    suspend fun getAvailableClaims(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableCurrenciesAsync().await()
        })
    }

}
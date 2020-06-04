package com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory

import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class WalletRepo: BaseRepository(){
    suspend fun claimMoney(request: UserClaimRequest): Any {
        return callApi(call = {
            ApiManager().networkInterface.claimMoney(request).await()
        })
    }
    suspend fun getAvailableClaims(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableClaimsAsync().await()
        })
    }

}
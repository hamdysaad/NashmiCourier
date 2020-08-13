package com.mnasat.nashmi.courier.ui.fragment.wallet.walletHistory

import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.model.userClaimResponse.UserClaimResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response

class WalletRepo: BaseRepository(){
    suspend fun claimMoney(request: UserClaimRequest): Response<UserClaimResponse> {
        return ApiManager().networkInterface.claimMoney(request).await()

    }
    suspend fun getAvailableClaims(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableClaimsAsync().await()
        })
    }

}
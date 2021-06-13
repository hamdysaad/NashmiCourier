package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.model.userClaimRequest.UserClaimRequest
import com.mnasat.nashmi.courier.model.userClaimResponse.UserClaimResponse
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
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
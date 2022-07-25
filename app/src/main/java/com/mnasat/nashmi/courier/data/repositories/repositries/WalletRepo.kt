package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetUserClaimResponse
import com.mnasat.nashmi.courier.data.remote.ApiManager
import retrofit2.Response
import base.shgardi.basestructure.data_layer.BaseRepository

class WalletRepo: BaseRepository(){

    suspend fun claimMoney(request: UserClaimRequest): Response<GetUserClaimResponse> {
        return ApiManager().networkInterface.claimMoneyAsync(request).await()

    }

    suspend fun getAvailableClaims(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getAvailableClaimsAsync().await()
        })
    }



}
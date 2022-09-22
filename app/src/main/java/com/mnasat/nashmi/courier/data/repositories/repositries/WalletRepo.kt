package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.UserClaimRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetUserClaimResponse
import retrofit2.Response
import javax.inject.Inject

class WalletRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    private val apiService: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app) {

    suspend fun claimMoney(request: UserClaimRequest): Response<GetUserClaimResponse> {
        return apiService.claimMoneyAsync(request).await()

    }

    suspend fun getAvailableClaims(): Any {
        return callApi(call = {
            apiService.getAvailableClaimsAsync().await()
        })
    }


}
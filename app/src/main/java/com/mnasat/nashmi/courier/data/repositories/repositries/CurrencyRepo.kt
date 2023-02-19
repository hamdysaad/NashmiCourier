package com.mnasat.nashmi.courier.data.repositories.repositries

import com.shgardi.basecore.App
import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import com.shgardi.auth.domain.RefreshTokenUseCase
import com.shgardi.basecore.pref.ShgardiAuthenticate
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyRepo @Inject constructor(
    authenticate: ShgardiAuthenticate,
    app: App,
    refreshTokenUseCase: RefreshTokenUseCase,
    val apiServices: ApiServices
) : BaseRepository(authenticate, app, refreshTokenUseCase) {

    fun getAvailableCurrenciesAsync(): Deferred<BaseResponse<List<CurrenciesResponse>?>> {
        return apiServices.getAvailableCurrenciesAsync()
    }

}
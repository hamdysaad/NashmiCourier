package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.CurrenciesResponse
import dagger.Reusable
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app) {

    fun getAvailableCurrenciesAsync(): Deferred<BaseResponse<List<CurrenciesResponse>?>> {
        return apiServices.getAvailableCurrenciesAsync()
    }

}
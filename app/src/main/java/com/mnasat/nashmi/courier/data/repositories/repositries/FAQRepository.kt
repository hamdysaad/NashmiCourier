package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.FaqResponse
import com.shgardi.auth.domain.RefreshTokenUseCase
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ShgardiAuthenticate
import kotlinx.coroutines.Deferred
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FAQRepository @Inject constructor(
    authenticate: ShgardiAuthenticate,
    app: App,
    refreshTokenUseCase: RefreshTokenUseCase,
    val apiServices: ApiServices
) : BaseRepository(authenticate, app , refreshTokenUseCase) {

    fun getFAQAsync(): Deferred<BaseResponse<List<FaqResponse>>> {
        return apiServices.faqAsync()
    }

}
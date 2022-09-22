package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.compensation.create.request.CreateCompensationRequest
import javax.inject.Inject

class CompensationRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app) {

    suspend fun getQuestions(type: Int): Any {
        return callApi(call = {
            apiServices.getCompensationQuestionsAsync(type).await()
        })
    }

    suspend fun getMyOrdersToday(): Any {
        return callApi(call = {
            apiServices.getMyOrdersTodayAsync().await()
        })
    }

    suspend fun getCompensationList(pageIndex: Int, pageSize: Int): Any {
        return callApi(call = {
            apiServices.getCompensationsListAsync(pageIndex, pageSize).await()
        })
    }

    suspend fun getCompensationPolicies(): Any {
        return callApi(call = {
            apiServices.getCompensationsPoliciesAsync().await()
        })
    }

    suspend fun getCompensationDetails(id: String): Any {
        return callApi(call = {
            apiServices.getCompensationDetailsAsync(id).await()
        })
    }

    suspend fun createCompensation(request: CreateCompensationRequest): Any {
        return callApi(call = {
            apiServices.createCompensationAsync(request).await()
        })
    }


}
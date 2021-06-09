package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.model.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class CompensationRepo : BaseRepository() {

    suspend fun getQuestions(type: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCompensationQuestionsAsync(type).await()
        })
    }

    suspend fun getMyOrdersToday(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getMyOrdersTodayAsync().await()
        })
    }

    suspend fun getCompensationList(pageIndex: Int, pageSize: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCompensationsListAsync(pageIndex, pageSize).await()
        })
    }

    suspend fun getCompensationPolicies(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCompensationsPoliciesAsync().await()
        })
    }

    suspend fun getCompensationDetails(id: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCompensationDetailsAsync(id).await()
        })
    }

    suspend fun createCompensation(request: CreateCompensationRequest): Any {
        return callApi(call = {
            ApiManager().networkInterface.createCompensationAsync(request).await()
        })
    }


}
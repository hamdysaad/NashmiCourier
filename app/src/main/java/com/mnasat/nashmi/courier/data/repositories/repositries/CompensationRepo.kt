package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.domain.models.compensation.create.request.CreateCompensationRequest
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository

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
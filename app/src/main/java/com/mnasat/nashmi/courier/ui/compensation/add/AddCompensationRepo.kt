package com.mnasat.nashmi.courier.ui.compensation.add

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class AddCompensationRepo: BaseRepository() {

    suspend fun getQuestions(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCompensationQuestionsAsync().await()
        })
    }

    suspend fun getMyOrdersToday(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getMyOrdersTodayAsync().await()
        })
    }
}
package com.mnasat.nashmi.courier.ui.fragment.help

import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager


class HelpRepo {

    private var repository: HelpRepo? = null

    val instance: HelpRepo?
        get() {
            if (repository == null) {
                repository = HelpRepo()
            }
            return repository
        }

    suspend fun sendComplain(complainsModel: ComplainsModel, responseListener: ResponseListener) {
        val result = ApiManager().networkInterface.complains(complainsModel).await()
        when {
            result.code() == 200 -> responseListener.onSuccess(result)
            result.code() == 500 -> responseListener.onFailure()
            else -> responseListener.onFailure(result)
        }
    }


    suspend fun sendSuggest(complainsModel: ComplainsModel, responseListener: ResponseListener) {
        val result = ApiManager().networkInterface.suggest(complainsModel).await()
        when {
            result.code() == 200 -> responseListener.onSuccess(result)
            result.code() == 500 -> responseListener.onFailure()
            else -> responseListener.onFailure(result)
        }
    }

}
package com.mnasat.nashmi.courier.ui.activity.suggest_complain

import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import kotlinx.coroutines.withTimeout
import java.lang.RuntimeException


class SuggestAndComplainRepo {

    private var repository: SuggestAndComplainRepo? = null

    val instance: SuggestAndComplainRepo?
        get() {
            if (repository == null) {
                repository = SuggestAndComplainRepo()
            }
            return repository
        }

    suspend fun sendComplain(complainsModel: ComplainsModel, responseListener: ResponseListener) {
        try {

            val result = ApiManager().networkInterface.complains(complainsModel).await()
            when {
                result.code() == 200 -> responseListener.onSuccess(result)
                result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                else -> responseListener.onFailure(result)
            }

        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }


    suspend fun sendSuggest(complainsModel: ComplainsModel, responseListener: ResponseListener) {
        try {
            val result = ApiManager().networkInterface.suggest(complainsModel).await()
            when {
                result.code() == 200 -> responseListener.onSuccess(result)
                result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                else -> responseListener.onFailure(result)
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        }

    }

    suspend fun getOrdersIds(responseListener: ResponseListener) {
        try {
            val result = ApiManager().networkInterface.getOrdersId().await()
            when {
                result.code() == 200 -> responseListener.onSuccess(result)
                result.code() == 500 || result.code() == 400 -> responseListener.onFailure()
                else -> responseListener.onFailure(result)
            }
        } catch (e: RuntimeException) {
            e.printStackTrace()
        } catch (e: Throwable) {
            e.printStackTrace()
        }

    }

}
package com.mnasat.nashmi.courier.ui.dialogs.cancel_order

import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.activity.suggest_complain.SuggestAndComplainRepo
import com.mnasat.nashmi.courier.utilis.NetworkingUtils
import java.lang.RuntimeException


class CancellationReasonsRepo {

    private var repository: CancellationReasonsRepo? = null

    val instance: CancellationReasonsRepo?
        get() {
            if (repository == null) {
                repository = CancellationReasonsRepo()
            }
            return repository
        }



    suspend fun cancellationReasons(responseListener: ResponseListener) {
        try {
            val result = ApiManager().networkInterface.getCancellationReason().await()
            when {
                result.code() == 200 -> responseListener.onSuccess(result)
                else -> responseListener.onFailure()
            }
        }catch (e: RuntimeException){
            e.printStackTrace()
        }catch (e: Throwable){
            e.printStackTrace()
        }
    }

}
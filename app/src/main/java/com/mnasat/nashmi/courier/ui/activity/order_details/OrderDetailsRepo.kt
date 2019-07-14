package com.mnasat.nashmi.courier.ui.activity.order_details

import com.mnasat.nashmi.courier.ResponseListener
import com.mnasat.nashmi.courier.model.complains.ComplainsModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.ui.activity.suggest_complain.SuggestAndComplainRepo


class OrderDetailsRepo {

    private var repository: OrderDetailsRepo? = null

    val instance: OrderDetailsRepo?
        get() {
            if (repository == null) {
                repository = OrderDetailsRepo()
            }
            return repository
        }



    suspend fun getOrdersDetails(orderId: String,responseListener: ResponseListener) {
        val result = ApiManager().networkInterface.getOrdersDetails(orderId).await()
        when {
            result.code() == 200 -> responseListener.onSuccess(result)
            result.code() == 500 || result.code() == 400  -> responseListener.onFailure()
            else -> responseListener.onFailure(result)
        }
    }


}
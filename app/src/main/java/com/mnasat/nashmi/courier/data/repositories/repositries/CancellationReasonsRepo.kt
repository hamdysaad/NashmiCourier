package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiManager


class CancellationReasonsRepo : BaseRepository() {

    private var repository: CancellationReasonsRepo? = null

    val instance: CancellationReasonsRepo?
        get() {
            if (repository == null) {
                repository = CancellationReasonsRepo()
            }
            return repository
        }

    suspend fun getCancellationReason(orderType: Int, orderStatus: Int): Any {
        return callApi(call = {
            ApiManager().networkInterface.getCancellationReasonAsync(orderType,orderStatus).await()
        })
    }


}
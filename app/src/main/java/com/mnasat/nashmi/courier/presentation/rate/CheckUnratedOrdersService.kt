package com.mnasat.nashmi.courier.presentation.rate

import android.content.Context
import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.data_layer.DataLayerFactory
import com.google.gson.Gson
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder
import org.koin.core.KoinComponent

class CheckUnratedOrdersService(val context: Context) :
    KoinComponent {


    init {
        DataLayerFactory.withDeferred {
            ApiManager().networkInterface.getLastUnratedOrderAsync()
        }.addOnSuccess {
            it?.response?.let { order -> openLastRateOrderActivity(order) }
        }.addOnError {

        }.addOnFetchErrorFromBody {
            try {
                Gson().fromJson(it, AppErrorBaseResponse::class.java).getError()
            } catch (ex: Exception) {
                "An error occurred"
            }
        }.run()


    }


    private fun openLastRateOrderActivity(order: LastUnratedOrder) {
        LastUnratedOrderActivity.start(context, order)
    }


}
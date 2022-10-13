package com.mnasat.nashmi.courier.presentation.rate

import androidx.appcompat.app.AppCompatActivity
import base.shgardi.basestructure.app_base.data.AppErrorBaseResponse
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.presentation.rate.RateOrderBottomSheetFragment
import com.google.gson.Gson
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.LastUnratedOrder

class CheckUnratedOrdersService(
    private val context: AppCompatActivity,
    private val apiServices: ApiServices
) {


    init {
        DataLayerFactory.withDeferred {
            apiServices.getLastUnratedOrderAsync()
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

        OrderMapper.mapLastUnratedOrderToUnratedOrderModel(order)?.let {
            RateOrderBottomSheetFragment.show(
                context.supportFragmentManager,
                false,
                it,
                null
            )
        }

    }


}
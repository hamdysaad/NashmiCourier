package com.mnasat.nashmi.courier.clean.data.repositories

import base.shgardi.basestructure.data_layer.DataLayerFactory
import com.mnasat.nashmi.courier.clean.data.mapper.OrderModelMapper
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class OrderProcessRepoImpl(val apiServices: ApiServices, private val orderModelMapper: OrderModelMapper): OrderProcessRepo {
    override fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)?) {
        DataLayerFactory.withCall {
            val map = HashMap<String, Any>()

            map["orderId"] = orderId.orEmpty()
            apiServices.getOrderDetailsCall(map)
        }.addOnSuccess {
            callback?.invoke(orderModelMapper.transform(it))
        }.addOnError {
            callback?.invoke(null)
        }.run()
    }

}
package com.mnasat.nashmi.courier.clean.domain.repositories

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel

interface OrderProcessRepo {

    fun getOrderDetails(orderId: String?, callback:((OrderModel?)-> Unit)? = null)

    fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>>
}
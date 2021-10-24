package com.mnasat.nashmi.courier.clean.domain.repositories

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel

interface OrderProcessRepo {

    fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)? = null)

    fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>>

    fun showPartnerConfirmedMode(it: ShowPartnerConfirmedModel): LiveData<Resource<Boolean?>>

    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<Resource<OrderModel?>>

    fun showUserConfirmedMode(it: ShowUserConfirmedModel): LiveData<Resource<Boolean?>>
}
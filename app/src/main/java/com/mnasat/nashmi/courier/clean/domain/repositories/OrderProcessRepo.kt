package com.mnasat.nashmi.courier.clean.domain.repositories

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel

interface OrderProcessRepo {

    fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)? = null)

    fun cancelOrderBySocket(it: CancelOrderModel, callback: ((Resource<Boolean?>) -> Unit)? = null)

    fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)? = null
    )

    fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((Resource<OrderModel?>) -> Unit)? = null
    )

    fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)? = null
    )
}
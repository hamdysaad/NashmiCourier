package com.mnasat.nashmi.courier.clean.domain.repositories

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.models.responses.CourierWaitingTimeResponse
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.CreateOrderCourierWaitingTimeRequestBody
import com.mnasat.nashmi.courier.presentation.models.*

interface OrderProcessRepo {

    fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)? = null)

    fun cancelOrderBySocket(it: CancelOrderModel, callback: ((Resource<Boolean?>) -> Unit)? = null)

    fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)? = null
    )

    fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((Resource<String?>) -> Unit)? = null
    )

    fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)? = null
    )

    fun getCancelReasons(
        orderType: Int,
        orderStatues: Int,
        callback: ((Resource<MutableList<OrderCancelReason>>) -> Unit)? = null
    )

    suspend fun createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody: CreateOrderCourierWaitingTimeRequestBody): Resource<AppBaseResponse?>

    suspend fun getCourierWaitingTime(): Resource<CourierWaitingTimeResponse?>

    suspend fun askUserToPayOrder(orderId: String): Resource<Boolean?>

}
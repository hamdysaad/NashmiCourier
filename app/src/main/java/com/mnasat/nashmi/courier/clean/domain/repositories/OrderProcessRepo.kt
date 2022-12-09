package com.mnasat.nashmi.courier.clean.domain.repositories

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.presentation.models.*
import com.shgardi.network.AppBaseResponse

interface OrderProcessRepo {

    suspend fun getOrderDetails(orderId: String?) : NetworkResource<OrderModel?>

    fun cancelOrderBySocket(it: CancelOrderModel, callback: ((NetworkResource<Boolean?>) -> Unit)? = null)

    fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)? = null
    )

    fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((NetworkResource<String?>) -> Unit)? = null
    )

    fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)? = null
    )

    fun getCancelReasons(
        orderType: Int,
        orderStatues: Int,
        callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)? = null
    )

    suspend fun setOrderIsReady(setOrderIsReady: SetOrderIsReady): NetworkResource<AppBaseResponse?>

    suspend fun askUserToPayOrder(orderId: String): NetworkResource<Boolean?>

}
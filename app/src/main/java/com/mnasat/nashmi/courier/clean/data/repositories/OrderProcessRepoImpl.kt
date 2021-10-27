package com.mnasat.nashmi.courier.clean.data.repositories

import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.clean.data.mapper.OrderModelMapper
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.presentation.utiles.DRIVER_CANCEL_ORDER
import com.mnasat.nashmi.courier.presentation.utiles.ShowStorePickupConfirmed
import com.mnasat.nashmi.courier.presentation.utiles.ShowUserConfirmed
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_ORDER_STATE
import timber.log.Timber

class OrderProcessRepoImpl(
    val apiServices: ApiServices,
    private val orderModelMapper: OrderModelMapper,
    val contextProviders: ContextProviders,
    val signalRService: SignalRService
) : OrderProcessRepo {
    override fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)?) {
        DataLayerFactory.withCall {
            val map = HashMap<String, Any>()

            map["orderId"] = orderId.orEmpty()
            apiServices.getOrderDetailsCall(map)
        }.addOnSuccess {
            callback?.invoke(it?.response?.order)
        }.addOnError {
            callback?.invoke(null)
        }.run()
    }

    override fun cancelOrderBySocket(
        it: CancelOrderModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {

        callback?.invoke(Resource.loading(null))
        signalRService.invokeMethod(
            event = DRIVER_CANCEL_ORDER,
            parameters = it,
            onSuccess = {
                callback?.invoke(Resource.success(null))
            },
            onError = {
                Resource.error(it, null)
            })
    }

    override fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {
        Timber.e("showPartnerConfirmedMode()")

        callback?.invoke(Resource.loading(null))
        signalRService.invokeMethod(
            event = ShowStorePickupConfirmed,
            parameters = it,
            onSuccess = {
                callback?.invoke(Resource.success(null))
            },
            onError = {
                Resource.error(it, null)
            })
    }

    override fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((Resource<OrderModel?>) -> Unit)?
    ) {
        callback?.invoke(Resource.loading(null))
        signalRService.invokeMethod(
            event = UPDATE_ORDER_STATE,
            parameters = updateOrderStatusModel,
            onSuccess = {
                callback?.invoke(Resource.success(null))
            },
            onError = {
                Resource.error(it, null)
            })
    }

    override fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {

        callback?.invoke(Resource.loading(null))
        signalRService.invokeMethod(
            event = ShowUserConfirmed,
            parameters = it,
            onSuccess = {
                callback?.invoke(Resource.success(null))
            },
            onError = {
                Resource.error(it, null)
            })

    }

}
package com.mnasat.nashmi.courier.clean.data.repositories

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketBoundResource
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

    override fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>> {
        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = DRIVER_CANCEL_ORDER

            override fun getSuccessData(): Boolean = true

        }.asLiveData()
    }

    override fun showPartnerConfirmedMode(it: ShowPartnerConfirmedModel): LiveData<Resource<Boolean?>> {
        Timber.e("showPartnerConfirmedMode()")


        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ShowStorePickupConfirmed

            override fun getSuccessData(): Boolean = true

        }.asLiveData()

    }

    override fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<Resource<OrderModel?>> {
        return object : SocketBoundResource<OrderModel?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: OrderModel?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = updateOrderStatusModel

            override fun getEvent(): String = UPDATE_ORDER_STATE


        }.asLiveData()
    }

    override fun showUserConfirmedMode(it: ShowUserConfirmedModel): LiveData<Resource<Boolean?>> {
        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ShowUserConfirmed

            override fun getSuccessData(): Boolean = true

        }.asLiveData()

    }

}
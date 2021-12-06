package com.mnasat.nashmi.courier.base.signalr.extenstions

import android.util.Log
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.internal.LinkedTreeMap
import com.microsoft.signalr.Action1
import com.mnasat.nashmi.courier.domain.models.responses.MessageResponse
import com.mnasat.nashmi.courier.presentation.utiles.SOCKET_TAG
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketErrorHandler
import com.mnasat.nashmi.courier.base.signalr.enums.SocketMethodListener
import com.mnasat.nashmi.courier.domain.models.responses.IsCourierSuspended
import com.mnasat.nashmi.courier.presentation.generalsocketlistener.CourierSuspendEventSingle
import timber.log.Timber

fun SignalRService.initialListener() {
    subscribeConnectionInfo()
    subscribeSocketError()
    orderReceived()
    receiveMessage()
    storePickupConfirmation()
    storeNotConfirmedPickup()
    driverAcceptedOrder()
    orderStatusUpdated()
    orderHitMap()
    orderDecline()
    orderDismissed()
    orderedCanceled()
    driverChanged()
    storeOrderCanceled()
    invoiceIssued()
    invoiceIssuedUpdated()
    closeOrderBySystem()
    orderReassignedBySupport()
    receiveListQueue()
    removeOrderFromListQueue()
    // itemAddedToListQueue()
    addToOrderQueue()
    addToHitMap()
    userOrderDeliveredConfirmation()
    userOrderPaymentTypeUpdated()
    userOrderPaidConfirmation()
    OrderRequested()
    BroadcastDriverLocationMobile()
    orderDropOffUpdated()
    isCourierSuspended()
}

private fun SignalRService.BroadcastDriverLocationMobile() {
    subscribe<JsonObject>(SocketMethodListener.BroadcastDriverLocationMobile.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.BroadcastDriverLocationMobile.method} listener=$it")

    })
}

private fun SignalRService.OrderRequested() {
    subscribe<JsonObject>(SocketMethodListener.OrderRequested.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.OrderRequested.method} listener=$it")

    })
}

private fun SignalRService.orderReceived() {
    subscribe<JsonObject>(SocketMethodListener.RECEIVED_ORDER.method, Action1 {
        Timber.e("$SOCKET_TAG RECEIVED_ORDER listener=$it")
        try {
            Gson().fromJson(it, OrderModel::class.java)?.let { orderModel ->
                receivedOrder.tryEmit(orderModel)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    })
}

private fun SignalRService.receiveMessage() {
    subscribe<JsonObject>(SocketMethodListener.RECEIVE_MESSAGE.method, Action1 {
        try {
            Timber.e("$SOCKET_TAG RECEIVE_MESSAGE listener=$it")
            val messageResponse = Gson().fromJson(it.toString(), MessageResponse::class.java)
            receiveMessage.tryEmit(messageResponse)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    })
}

private fun SignalRService.storePickupConfirmation() {
    subscribe<JsonObject>(SocketMethodListener.STORE_PICKUP_CONFIRMATION.method, Action1 {
        try {
            Timber.e("$SOCKET_TAG storePickupConfirmation=$it")
            val orderId = it.get("orderId").asString
            storePickupConfirmation.tryEmit(orderId)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    })
}

private fun SignalRService.storeNotConfirmedPickup() {
    subscribe<JsonObject>(SocketMethodListener.StoreNotConfirmedPickup.method, Action1 {
        try {
            Timber.e("$SOCKET_TAG StoreNotConfirmedPickup=$it")
            StoreNotConfirmedPickup.tryEmit(it)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    })
}

private fun SignalRService.driverAcceptedOrder() {

    subscribe<Boolean?>(SocketMethodListener.DRIVER_ACCEPTED_ORDER.method, Action1 {

        Timber.e("$SOCKET_TAG DRIVER_ACCEPTED_ORDER listener=$it")

        try {
            driverAcceptedOrder.tryEmit(Resource.success(it))
        } catch (ex: Exception) {
            ex.printStackTrace()
            driverAcceptedOrder.tryEmit(Resource.error(ex.message))
        }
    })
}

private fun SignalRService.orderStatusUpdated() {
    subscribe<JsonObject>(SocketMethodListener.ORDER_STATUS_UPDATED.method, Action1 {

        Timber.e("$SOCKET_TAG ${SocketMethodListener.ORDER_STATUS_UPDATED} listener=$it")

        try {
            Gson().fromJson<OrderModel>(it, OrderModel::class.java)?.let { orderModel ->
                orderStatusUpdated.tryEmit(Resource.success(orderModel))
            }

        } catch (ex: Exception) {
            ex.printStackTrace()
            orderStatusUpdated.tryEmit(Resource.error(ex.message))
        }
    })
}

private fun SignalRService.orderHitMap() {
    subscribe<JsonObject>(SocketMethodListener.ORDERS_HIT_MAP.method, Action1 {
        Timber.e("$SOCKET_TAG ORDERS_HIT_MAP listener = $it")
        orderHitMap.onNext(it)
    })
}

private fun SignalRService.orderDecline() {
    subscribe<JsonObject>(SocketMethodListener.ORDER_DECLINED.method, Action1 {
        Timber.e("$SOCKET_TAG ORDER_DECLINED listener = $it")
        orderDecline.onNext(it)
    })
}

private fun SignalRService.isCourierSuspended() {
    subscribe<JsonObject>(SocketMethodListener.IS_SUSPENDED.method, Action1 {
        Timber.e("$SOCKET_TAG IS_SUSPENDED listener = $it")
        try {
            Gson().fromJson<IsCourierSuspended>(it,IsCourierSuspended::class.java)?.let {
                isCourierSuspended.tryEmit(it)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    })
}


private fun SignalRService.orderDismissed() {
    subscribe<Any>(SocketMethodListener.ORDERED_DISMISSED.method, Action1 {
        Timber.e(
            "$SOCKET_TAG ${SocketMethodListener.ORDERED_DISMISSED.method} listener = ${
                Gson().toJson(
                    it
                )
            }"
        )
        if (it is String)
            orderDismissed.tryEmit(it)

    })
}

private fun SignalRService.driverChanged() {
    subscribe<JsonObject>(SocketMethodListener.DRIVER_CHANGED.method, Action1 {
        Timber.e(
            "$SOCKET_TAG ${SocketMethodListener.DRIVER_CHANGED.method} listener = ${
                Gson().toJson(
                    it
                )
            }"
        )

        it ?: return@Action1

        val x =driverChanged.tryEmit(it.get("orderId")?.asString)
        Timber.e("Socket testingDriverChanged $x")


    })
}

private fun SignalRService.orderedCanceled() {
    subscribe<Any>(SocketMethodListener.ORDERED_CANCELED.method, Action1 {
        Timber.e("$SOCKET_TAG ORDERED_CANCELED listener=$it")

        if (it is String) {
          val x =  orderedCanceled.tryEmit(it)
            Timber.e("Socket testingCanceled $x")
        }

    })
}

private fun SignalRService.storeOrderCanceled() {
    subscribe<Any>(SocketMethodListener.STORE_ORDER_CANCELED.method, Action1 {

        Timber.e("$SOCKET_TAG ${SocketMethodListener.STORE_ORDER_CANCELED.method} listener=$it")

        try {

            if (it is String) {
                storeOrderCanceled.tryEmit(it)
            }

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    })
}

private fun SignalRService.orderDropOffUpdated() {
    subscribe<Any>(SocketMethodListener.ORDER_DROP_OFF_UPDATED.method, Action1 {

        Timber.e("$SOCKET_TAG ${SocketMethodListener.ORDER_DROP_OFF_UPDATED.method} listener=$it")

        try {
            if (it is LinkedTreeMap<*, *>)
                orderDropOffUpdated.tryEmit(it["orderId"]?.toString())

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    })
}


private fun SignalRService.invoiceIssued() {
    subscribe<JsonObject>(SocketMethodListener.INVOICE_ISSUED.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.INVOICE_ISSUED.method} listener=$it")

        try {
            invoiceIssued.tryEmit(Resource.success(it))

        } catch (ex: Exception) {
            ex.printStackTrace()
            invoiceIssued.tryEmit(Resource.error(ex.message))
        }
    })
}

private fun SignalRService.invoiceIssuedUpdated() {
    subscribe<JsonObject>(SocketMethodListener.INVOICE_ISSUED_UPDATED.method, Action1 {
        Timber.e(" $SOCKET_TAG INVOICE_ISSUED_UPDATED listener = $it")
        invoiceIssuedUpdated.onNext(it)
    })
}

private fun SignalRService.closeOrderBySystem() {
    subscribe<Any>(SocketMethodListener.CLOSE_ORDER_BY_SYSTEM.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.CLOSE_ORDER_BY_SYSTEM.method} listener=$it")
        try {
            if (it is String) {
                closeOrderBySystem.tryEmit(it)
            }

        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    })
}

private fun SignalRService.orderReassignedBySupport() {
    subscribe<JsonObject>(SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT.method, Action1 {
        Timber.e("$SOCKET_TAG ORDER_REASSIGNED_BY_SUPPORT listener = $it")
        orderReassignedBySupport.onNext(it)
    })
}

private fun SignalRService.receiveListQueue() {
    subscribe<JsonObject>(SocketMethodListener.RECEIVE_LIST_QUEUE.method, Action1 {
        Timber.e("$SOCKET_TAG RECEIVE_LIST_QUEUE listener = $it")
        receiveListQueue.onNext(it)
    })
}

private fun SignalRService.removeOrderFromListQueue() {
    subscribe<Any>(SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE.method, Action1 {

        try {
            Timber.e(
                "$SOCKET_TAG ${SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE.method} listener = ${
                    Gson().toJson(
                        it
                    )
                }"
            )
            if (it is LinkedTreeMap<*, *>) {
                removeOrderFromListQueue.tryEmit(it["orderId"]?.toString())
                return@Action1
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        removeOrderFromListQueue.tryEmit("")
    })
}

/*private fun SignalRService.itemAddedToListQueue() {
    subscribe<JsonObject>(SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE.method, Action1 {
        try {
            Timber.e("$SOCKET_TAG ${SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE.method} listener = $it")
            itemAddedToListQueue.tryEmit(it)
        }catch (ex : Exception){
            ex.printStackTrace()
        }
    })
}*/

private fun SignalRService.addToOrderQueue() {
    subscribe<JsonObject>(SocketMethodListener.ADD_TO_ORDER_QUEUE.method, Action1 {

        Timber.e("$SOCKET_TAG ${SocketMethodListener.ADD_TO_ORDER_QUEUE.method} listener=$it")
        try {
            Gson().fromJson<OrderModel>(it, OrderModel::class.java)?.let { orderModel ->
                addToOrderQueue.tryEmit(orderModel)
            }

        } catch (ex: Exception) {
            Timber.e("$SOCKET_TAG ${SocketMethodListener.ADD_TO_ORDER_QUEUE.method} exception listener = ${ex.localizedMessage}")
            ex.printStackTrace()
        }
    })
}

private fun SignalRService.addToHitMap() {

    subscribe<JsonObject>(SocketMethodListener.ADD_TO_HIT_MAP.method, Action1 {

        try {
            Timber.e("$SOCKET_TAG ${SocketMethodListener.ADD_TO_HIT_MAP.method} = $it")

            val orderId = it.get("orderId").asString
            val latitude = it.get("latitude").asDouble
            val longitude = it.get("longitude").asDouble

            addToHitMap.tryEmit(mutableMapOf(orderId to LatLng(latitude, longitude)))
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    })
}

fun SignalRService.subscribeConnectionInfo() {

    subscribe(SocketMethodListener.CONNECTION_INFO.method, Action1 { infoObject: JsonObject? ->

        Timber.e(
            "$SOCKET_TAG ${SocketMethodListener.CONNECTION_INFO.method} ${
                Gson().toJson(
                    infoObject
                )
            }"
        )

        try {
            SignalRService.connectionId = infoObject?.get("connectionId")!!.asString
            Log.d("TestingConnectionId ", "signal r listeners id = " + SignalRService.connectionId)

        } catch (ex: Exception) {
            ex.printStackTrace()
//            openSocket()
        }
    })
}

private fun SignalRService.userOrderDeliveredConfirmation() {

    subscribe<JsonObject>(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION.method} listener=$it")
        userOrderDeliveredConfirmation.tryEmit(it)
    })

}

private fun SignalRService.userOrderPaymentTypeUpdated() {

    subscribe<JsonObject>(SocketMethodListener.USER_ORDER_PAYMENT_TYPE_UPDATED.method, Action1 {
        Log.e(SOCKET_TAG, "USER_ORDER_PAYMENT_TYPE_UPDATED listener=$it")
        userOrderPaymentTypeUpdated.tryEmit(it)
    })

}

private fun SignalRService.userOrderPaidConfirmation() {

    subscribe<JsonObject>(SocketMethodListener.USER_ORDER__PAID_CONFIRMATION.method, Action1 {
        Timber.e("$SOCKET_TAG ${SocketMethodListener.USER_ORDER__PAID_CONFIRMATION.method} listener=$it")
        userOrderPaidConfirmation.tryEmit(it)
    })
}

fun SignalRService.subscribeSocketError() {
    subscribe(SocketMethodListener.SOCKET_ERROR.method, Action1 { infoObject: JsonObject ->
        isSoketError = true
        soketError = infoObject
        Timber.e("${SocketMethodListener.SOCKET_ERROR.method} ${Gson().toJson(infoObject)}") // SocketError {"errorType":0,"message":"Invalid access token","connectionId":"-0ntfMOCszudSskCMoTMfA"}
        onSocketErrorHandler?.invoke(infoObject)
        val message = Gson().fromJson(infoObject, SocketErrorHandler::class.java)?.message
        socketErrorHandler.tryEmit(message)
    })
}

fun SignalRService.removeAllMethod() {

    remove(SocketMethodListener.RECEIVED_ORDER.method)
    remove(SocketMethodListener.RECEIVE_MESSAGE.method)
    remove(SocketMethodListener.STORE_PICKUP_CONFIRMATION.method)
    remove(SocketMethodListener.DRIVER_ACCEPTED_ORDER.method)
    remove(SocketMethodListener.CONNECTION_INFO.method)
    remove(SocketMethodListener.ORDER_STATUS_UPDATED.method)
    remove(SocketMethodListener.ORDERS_HIT_MAP.method)
    remove(SocketMethodListener.ORDER_DECLINED.method)
    remove(SocketMethodListener.ORDERED_DISMISSED.method)
    remove(SocketMethodListener.ORDERED_CANCELED.method)
    remove(SocketMethodListener.STORE_ORDER_CANCELED.method)
    remove(SocketMethodListener.INVOICE_ISSUED.method)
    remove(SocketMethodListener.INVOICE_ISSUED_UPDATED.method)
    remove(SocketMethodListener.CLOSE_ORDER_BY_SYSTEM.method)
    remove(SocketMethodListener.ORDER_REASSIGNED_BY_SUPPORT.method)
    remove(SocketMethodListener.RECEIVE_LIST_QUEUE.method)
    remove(SocketMethodListener.REMOVE_ORDER_FROM_LIST_QUEUE.method)
    //remove(SocketMethodListener.ITEM_ADDED_TO_LIST_QUEUE.method)
    remove(SocketMethodListener.ADD_TO_ORDER_QUEUE.method)
    remove(SocketMethodListener.ADD_TO_HIT_MAP.method)
    remove(SocketMethodListener.SOCKET_ERROR.method)
    remove(SocketMethodListener.USER_ORDER_DELIVERED_CONFIRMATION.method)
    remove(SocketMethodListener.USER_ORDER_PAYMENT_TYPE_UPDATED.method)
    remove(SocketMethodListener.USER_ORDER__PAID_CONFIRMATION.method)
    remove(SocketMethodListener.IS_SUSPENDED.method)

}